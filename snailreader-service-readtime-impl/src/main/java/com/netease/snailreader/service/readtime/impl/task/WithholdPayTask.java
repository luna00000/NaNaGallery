package com.netease.snailreader.service.readtime.impl.task;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.common.util.NetworkUtil;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.business.support.TransactionSupport;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConstants;

/**
 * @author xuqiang
 * <p>
 * 支付宝 微信自动续费任务
 */
@Component
public class WithholdPayTask {

    protected static final Logger logger = LoggerFactory.getLogger("PAY");

    protected final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    @Autowired
    private NkvService nkvService;

    @Autowired
    private TransactionSupport transactionSupport;

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    @Autowired
    private AlipayPay alipayPay;

    @Autowired
    private WeixinpayPay weixinpayPay;

    @Scheduled(cron = "0 0 */1 * * ?")
    public void execute() {
        String lockKey = keyMaker.make("withholdPayTask");
        if (!nkvService.getLock(lockKey, DateConstants.SECONDS_TEN_MINUTES)) {
            return;
        }
        logger.info("run withholdPayTask");
        long id = -1;
        long rechargeTime = new DateTime().plusDays(1).getMillis();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 500)
                    .whereEquals("status", PayContract.GoodStatus.VALID.getIntValue())
                    .andGreaterThan("nextWithholdTime", 0).andLessThan("nextWithholdTime", rechargeTime)
                    .andGreaterThan("id", id).orderAsc("id");
            // contractId - UserWithholdGood
            Map<Long, UserWithholdGood> withholds = userWithholdGoodService.getRechargeableGoodMap(sqlPageQuery);
            if (withholds.size() <= 0) {
                break;
            }
            id = getMaxId(withholds.values());

            Map<Long, UserWithholdContract> contractMap = userWithholdContractService
                    .getValidContracts(withholds.keySet());
            // userId - UserWithholdGood
            Map<Long, UserWithholdGood> validWithholds = new HashMap<>();
            Set<Long> goodIds = new HashSet<>();
            for (Long contractId : contractMap.keySet()) {
                UserWithholdGood good = withholds.get(contractId);
                validWithholds.put(good.getUserId(), good);
                goodIds.add(good.getGoodId());
            }
            // 过滤已发起但未确认状态的订单，避免重复扣费
            Map<Long, Long> unconfirmedWithholdTradeMap = readTimeTradeService
                    .getUnconfirmedWithholdTradeMap(validWithholds.keySet());
            for (Map.Entry<Long, Long> readTimeTradePair : unconfirmedWithholdTradeMap.entrySet()) {
                long userId = readTimeTradePair.getKey();
                long createTime = readTimeTradePair.getValue();
                UserWithholdGood good = validWithholds.get(userId);
                long lastWithholdTime = new DateTime(good.getNextWithholdTime()).minusDays(1).getMillis();
                if (createTime > lastWithholdTime) {
                    validWithholds.remove(userId);
                }
            }

            Map<Long, ReadTimeGood> readTimeGoodMap = readTimeGoodService.getGoodMap(goodIds);
            // 授权扣款
            for (UserWithholdGood withhold : validWithholds.values()) {
                final ReadTimeGood readTimeGood = readTimeGoodMap.get(withhold.getGoodId());
                final UserWithholdContract contract = contractMap.get(withhold.getContractId());
                transactionSupport.doWithTransaction(new Runnable() {
                    @Override
                    public void run() {
                        doWithhold(contract, readTimeGood);
                    }
                });
            }
        }

        for (int i = 0; i < 3; i++) {
            if (nkvService.unlock(lockKey)) {
                break;
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void doWithhold(UserWithholdContract contract, ReadTimeGood readTimeGood) {
        try {
            if (PayContract.Type.ALIPAY.getIntValue() == contract.getType()) {
                ReadTimeTrade trade = ReadTimeTrade
                        .newInstance(contract.getUserId(), readTimeGood, PayMethod.ALIPAY_SDK,
                                     ClientPlatform.ANDROID.getStringValue(), null, null,
                                     NetworkUtil.getLocalAddressAsString());
                trade.setWithhold(true);
                String tradeNo = trade.getPlatformTradeNo();
                int moneyInCents = trade.getTradeMoneyInCents();
                String goodsName = AlipayConstants.GOODS_NAME;
                readTimeTradeService.addReadTimeTrade(trade);
                Map<String, String> result = alipayPay
                        .withhold(AlipayConfig.APP_WITHHOLD, goodsName, goodsName, tradeNo, contract.getContractId(),
                                  moneyInCents, contract.getAlipayId(), AlipayConstants.PAY_NOTIFY_URL);
                if ("T".equals(result.get("alipay.is_success"))) {
                    String orderCode = result.get("alipay.response.alipay.result_code");
                    if ("ORDER_SUCCESS_PAY_SUCCESS".equals(orderCode)) {
                        logger.info("success withhold user: {}, contract: {} good: {} with alipay",
                                    contract.getUserId(), contract.getId(), readTimeGood.getGoodId());
                        return;
                    } else if ("ORDER_FAIL".equals(orderCode)) {
                        String detailErrorCode = result.get("alipay.response.alipay.detail_error_code");
                        // 处理用户已解约或合约过期且后台未更新的情况
                        if ("AGREEMENT_NOT_EXIST".equals(detailErrorCode)) {
                            userWithholdContractService.updateCancelContract(contract.getContractId());
                        }
                    }
                }
                logger.error("{} withhold error: {}, pay closed", contract.getId(), result.toString());
            } else if (PayContract.Type.WEIXIN.getIntValue() == contract.getType()) {
                ReadTimeTrade trade = ReadTimeTrade
                        .newInstance(contract.getUserId(), readTimeGood, PayMethod.WEIXINPAY_SDK,
                                     ClientPlatform.ANDROID.getStringValue(), null, null,
                                     NetworkUtil.getLocalAddressAsString());
                trade.setWithhold(true);
                String tradeNo = trade.getPlatformTradeNo();
                int moneyInCents = trade.getTradeMoneyInCents();
                String ip = trade.getUserIp();
                String body = WeixinpayConstants.BODY;
                readTimeTradeService.addReadTimeTrade(trade);
                Map<String, String> result = weixinpayPay
                        .withhold(WeixinpayConfig.PAP, contract.getContractId(), tradeNo, moneyInCents, body, ip,
                                  WeixinpayConstants.PAY_NOTIFY_URL, null);
                if ("SUCCESS".equals(result.get("return_code")) && "SUCCESS".equals(result.get("result_code"))) {
                    logger.info("success withhold user: {}, contract: {} good: {} with weixinpay", contract.getUserId(),
                                contract.getId(), readTimeGood.getGoodId());
                    return;
                } else if ("SUCCESS".equals(result.get("return_code")) && "FAIL".equals(result.get("result_code"))) {
                    // 处理用户已解约或合约过期且后台未更新的情况
                    if ("CONTRACT_NOT_EXIST".equals(result.get("err_code"))) {
                        userWithholdContractService.updateCancelContract(contract.getContractId());
                    }
                }
                logger.error("{} withhold error: {}, pay closed.", contract.getId(), result.toString());
            }
        } catch (Exception e) {
            logger.error("{} withhold error: {}", contract.getId(), e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private long getMaxId(Collection<UserWithholdGood> goods) {
        long maxId = Integer.MIN_VALUE;
        for (UserWithholdGood good : goods) {
            if (good.getId() > maxId) {
                maxId = good.getId();
            }
        }
        return maxId;
    }
}
