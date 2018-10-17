package com.netease.snailreader.service.readtime.impl.task;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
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
 * 支付宝 微信是自动续费任务
 */
// @Component
@Service
public class WithholdPayTask {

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
    // @PostConstruct
    public void execute() {
        long userId = 50003532L;
        UserWithholdContract contract = userWithholdContractService.getUserContract(userId);
        System.out.println(contract.getId());
        UserWithholdGood good = userWithholdGoodService.getUserWithholdGood(userId);
        ReadTimeGood readTimeGood = readTimeGoodService.getGood(good.getGoodId());
        if (PayContract.Type.ALIPAY.getIntValue() == contract.getType()) {
            ReadTimeTrade trade = ReadTimeTrade.newInstance(contract.getUserId(), readTimeGood, PayMethod.ALIPAY_SDK,
                                                            ClientPlatform.ANDROID.getStringValue(), null, null,
                                                            "0.0.0.0");
            System.out.println(trade.getTradeId());
            String tradeNo = trade.getPlatformTradeNo();
            int moneyInCents = trade.getTradeMoneyInCents();
            String goodsName = AlipayConstants.GOODS_NAME;
            try {
                readTimeTradeService.addReadTimeTrade(trade);
                alipayPay.withholdParams(AlipayConfig.APP, goodsName, goodsName, tradeNo, contract.getContractId(),
                                         moneyInCents, AlipayConstants.PAY_NOTIFY_URL);
            } catch (Exception e) {
            }
        } else if (PayContract.Type.WEIXIN.getIntValue() == contract.getType()) {
            ReadTimeTrade trade = ReadTimeTrade.newInstance(contract.getUserId(), readTimeGood, PayMethod.WEIXINPAY_SDK,
                                                            ClientPlatform.ANDROID.getStringValue(), null, null,
                                                            "0.0.0.0");
            System.out.println(trade.getTradeId());
            String tradeNo = trade.getPlatformTradeNo();
            int moneyInCents = trade.getTradeMoneyInCents();
            String ip = trade.getUserIp();
            String body = WeixinpayConstants.BODY;
            try {
                readTimeTradeService.addReadTimeTrade(trade);
                weixinpayPay.withhold(WeixinpayConfig.APP, contract.getContractId(), tradeNo, moneyInCents, body, ip,
                                      WeixinpayConstants.PAY_NOTIFY_URL, null);
            } catch (Exception e) {
            }
        }
        // SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 100)
        //         .whereEquals("status", PayContract.Status.VALID.getIntValue()).orderAsc("id");
        // List<UserWithholdContract> validContracts = userWithholdContractService.getContracts(sqlPageQuery);
        // Set<Long> userIds = new HashSet<>();
        // Set<Long> contractIds = new HashSet<>();
        // for (UserWithholdContract contract : validContracts) {
        //     contractIds.add(contract.getId());
        //     userIds.add(contract.getUserId());
        // }
        // userWithholdGoodService.getWithholdGoodMap(contractIds);
        // List<ReadTimeTrade> withholdTrades = readTimeTradeService.getLastWithholdTrades(userIds);
        // List<ReadTimeGood> readTimeGoods = readTimeGoodService.getGoodMap()
    }

    public void withhold() {

    }
}
