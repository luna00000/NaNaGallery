package com.netease.snailreader.service.readtime.impl.task;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.network.NetworkUtil;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConstants;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConstants;

/**
 * @author xuqiang
 * <p>
 * 支付宝 微信自动续费任务
 */
// @Component
@Service
public class WithholdPayTask {

    protected static final Logger logger = LoggerFactory.getLogger("PAY");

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

    // @Scheduled(cron = "0 0 */1 * * ?")
    @PostConstruct
    public void execute() {
        long id = -1;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 500)
                    .whereEquals("status", PayContract.Status.VALID.getIntValue()).andGreaterThan("id", id)
                    .orderAsc("id");
            Map<Long, UserWithholdContract> validContractMap = userWithholdContractService.getContractMap(sqlPageQuery);
            if (validContractMap.size() <= 0) {
                break;
            }
            id = getMaxId(validContractMap.values());

            // 获取上次成功自动扣费时间
            Map<Long, ReadTimeTrade> lastPaidWithholdTradeMap = readTimeTradeService
                    .getLastPaidWithholdTradeMap(validContractMap.keySet());
            // 获取用户的自动续费商品信息
            Map<Long, Long> userWithholdGoodMap = userWithholdGoodService
                    .getUserWithholdGoodMap(validContractMap.keySet());
            Map<Long, ReadTimeGood> readTimeGoodMap = readTimeGoodService.getGoodMap(userWithholdGoodMap.values());
            Map<Long, ReadTimeGood> userReadTimeGoodMap = new HashMap<>(readTimeGoodMap.size());
            for (Map.Entry<Long, Long> entry : userWithholdGoodMap.entrySet()) {
                userReadTimeGoodMap.put(entry.getKey(), readTimeGoodMap.get(entry.getValue()));
            }
            // 过滤未到扣费时间的签约
            for (ReadTimeTrade readTimeTrade : lastPaidWithholdTradeMap.values()) {
                long userId = readTimeTrade.getUserId();
                ReadTimeGood readTimeGood = userReadTimeGoodMap.get(userId);
                long withholdTime = new DateTime(readTimeTrade.getPayTime()).plusDays(readTimeGood.getDays() - 1)
                                                                            .getMillis();
                if (withholdTime > System.currentTimeMillis()) {
                    validContractMap.remove(userId);
                }
            }

            // 过滤已发起但未确认订单的签约，避免重复扣费
            Map<Long, ReadTimeTrade> unconfirmedWithholdTradeMap = readTimeTradeService
                    .getUnconfirmedWithholdTradeMap(validContractMap.keySet());
            for (ReadTimeTrade readTimeTrade : unconfirmedWithholdTradeMap.values()) {
                long userId = readTimeTrade.getUserId();
                ReadTimeGood readTimeGood = userReadTimeGoodMap.get(userId);
                long lastWithholdTime = new DateTime().minusDays(readTimeGood.getDays() - 1).getMillis();
                if (readTimeTrade.getCreateTime() > lastWithholdTime) {
                    validContractMap.remove(userId);
                }
            }

            // 授权扣款
            for (UserWithholdContract contract : validContractMap.values()) {
                ReadTimeGood readTimeGood = userReadTimeGoodMap.get(contract.getUserId());
                doWithhold(contract, readTimeGood);
            }
        }
    }

    private void doWithhold(UserWithholdContract contract, ReadTimeGood readTimeGood) {
        try {
            if (PayContract.Type.ALIPAY.getIntValue() == contract.getType()) {
                ReadTimeTrade trade = ReadTimeTrade
                        .newInstance(contract.getUserId(), readTimeGood, PayMethod.ALIPAY_SDK,
                                     ClientPlatform.ANDROID.getStringValue(), null, null,
                                     NetworkUtil.getLocalAddressAsString());
                String tradeNo = trade.getPlatformTradeNo();
                int moneyInCents = trade.getTradeMoneyInCents();
                String goodsName = AlipayConstants.GOODS_NAME;
                readTimeTradeService.addReadTimeTrade(trade);
                alipayPay.withhold(AlipayConfig.APP_WITHHOLD, goodsName, goodsName, tradeNo, contract.getContractId(),
                                   moneyInCents, contract.getAlipayId(), AlipayConstants.PAY_NOTIFY_URL);
                logger.info("success withhold user: {}, contract: {} good: {} with alipay", contract.getUserId(),
                            contract.getId(), readTimeGood.getGoodId());
            } else if (PayContract.Type.WEIXIN.getIntValue() == contract.getType()) {
                ReadTimeTrade trade = ReadTimeTrade
                        .newInstance(contract.getUserId(), readTimeGood, PayMethod.WEIXINPAY_SDK,
                                     ClientPlatform.ANDROID.getStringValue(), null, null,
                                     NetworkUtil.getLocalAddressAsString());
                String tradeNo = trade.getPlatformTradeNo();
                int moneyInCents = trade.getTradeMoneyInCents();
                String ip = trade.getUserIp();
                String body = WeixinpayConstants.BODY;
                readTimeTradeService.addReadTimeTrade(trade);
                Map<String, String> result = weixinpayPay
                        .withhold(WeixinpayConfig.PAP, contract.getContractId(), tradeNo, moneyInCents, body, ip,
                                  WeixinpayConstants.PAY_NOTIFY_URL, null);
                if (StringUtils.equals(result.get("return_code"), "SUCCESS") &&
                    StringUtils.equals(result.get("result_code"), "SUCCESS")) {
                    logger.info("success withhold user: {}, contract: {} good: {} with weixinpay", contract.getUserId(),
                                contract.getId(), readTimeGood.getGoodId());
                } else if (StringUtils.equals(result.get("return_code"), "SUCCESS") &&
                           StringUtils.equals(result.get("result_code"), "FAIL")) {
                    // 处理用户已解约或合约过期且后台未更新的情况
                    if (StringUtils.equals(result.get("err_code"), "CONTRACT_NOT_EXIST")) {
                        userWithholdContractService.updateCancelContract(contract.getContractId());
                    }
                }
                logger.error("{} withhold error: {}", contract.getId(), result.toString());
            }
        } catch (Exception e) {
            logger.error("{} withhold error: {}", contract.getId(), e.getMessage());
        }
    }

    private long getMaxId(Collection<UserWithholdContract> contracts) {
        long maxId = Integer.MIN_VALUE;
        for (UserWithholdContract contract : contracts) {
            if (contract.getId() > maxId) {
                maxId = contract.getId();
            }
        }
        return maxId;
    }
}
