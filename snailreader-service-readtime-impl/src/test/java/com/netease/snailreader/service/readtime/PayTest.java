package com.netease.snailreader.service.readtime;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.alipay2.AlipayRequest;
import com.netease.snailreader.common.component.pay.alipay2.AlipaySignType;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;
import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayPayHelper;

/**
 * @author xuqiang
 */
public class PayTest extends BaseTest {

    @Autowired
    private WeixinpayPay weixinpayPay;

    @Autowired
    private AlipayPay alipayPay;

    @Autowired
    private WeixinpayPayHelper weixinpayPayHelper;

    @Autowired
    private ReadTimeGoodService readTimeGoodService;

    // @Test
    public void testWeixinPayRefund() {
        IWeixinpayConfig config = WeixinpayConfig.APP;
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setBody("测试退款")
                                                         .setTradeNo("WN20181026130416724343664")
                                                         .setRefundNo("REFUND_WN20181026130416724343664_1")
                                                         .setNotifyUrl(
                                                                 "https://testp.du.163.com/pay/callback/weixin/refund")
                                                         .setMoneyInCents(1).setRefundFee(1).setRefundDesc("不想买了");
        System.out.println(weixinpayPay.refund(request));
    }

    // @Test
    public void testAlipayRefund() {
        IAlipayConfig config = AlipayConfig.REFUND;
        // AlipayRequest.GoodDetail goodDetail = new AlipayRequest.GoodDetail().setGoodsId("")
        AlipayRequest request = new AlipayRequest().setConfig(config).setSignType(AlipaySignType.RSA)
                                                   .setTradeNo("WN20181111150000016256664").setRefundAmount(1)
                                                   .setRefundReason("买错了")
                                                   .setOutRequestNo("REFUND_WN20181113150000019398664_1");
        System.out.println(alipayPay.refund(request));
    }

    // @Test
    public void testWeixinPrepay() throws Exception {
        ReadTimeGood readTimeGood = readTimeGoodService.getGood(1003L);
        ReadTimeTrade timeTrade = ReadTimeTrade
                .newInstance(50003664L, readTimeGood, PayMethod.WEIXINPAY_SDK, "android", "", null, "127.0.0.1");
        Object params = weixinpayPayHelper
                .getPayParams(timeTrade, readTimeGood, "https://testp.du.163.com/pay/callback/weixin", null);
        System.out.println(params);
    }
}
