package com.netease.snailreader.service.readtime;

import java.io.IOException;

import org.eclipse.jetty.util.IO;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.component.pay.alipay2.AlipayClose;
import com.netease.snailreader.common.component.pay.alipay2.AlipayPay;
import com.netease.snailreader.common.component.pay.alipay2.AlipayRequest;
import com.netease.snailreader.common.component.pay.alipay2.AlipaySignType;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;
import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayClose;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayPay;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayRequest;
import com.netease.snailreader.service.readtime.api.PayService;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.entity.pay.RefundRequest;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.RefundType;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;
import com.netease.snailreader.service.readtime.impl.helper.pay.alipay.AlipayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayConfig;
import com.netease.snailreader.service.readtime.impl.helper.pay.weixin.WeixinpayPayHelper;
import com.netease.snailreader.service.readtime.impl.task.CloseMallOrderTask;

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

    @Autowired
    private PayService payService;

    @Autowired
    private CloseMallOrderTask closeMallOrderTask;

    @Autowired
    private AlipayClose alipayClose;

    @Autowired
    private WeixinpayClose weixinpayClose;

    @Test
    public void testWeixinPayRefund() {
        IWeixinpayConfig config = WeixinpayConfig.APP;
        WeixinpayRequest request = new WeixinpayRequest().setConfig(config).setBody("测试退款")
                                                         .setTradeNo("YX20190306151751161816135")
                                                         .setRefundNo("REFUND_YX20190306151751161816135")
                                                         .setNotifyUrl(
                                                                 "https://testp.du.163.com/pay/callback/weixin/refund")
                                                         .setMoneyInCents(100).setRefundFee(1).setRefundDesc("不想买了");
        System.out.println(weixinpayPay.refund(request));
    }

    @Test
    public void testAlipayRefund() {
        IAlipayConfig config = AlipayConfig.REFUND;
        // AlipayRequest.GoodDetail goodDetail = new AlipayRequest.GoodDetail().setGoodsId("")
        AlipayRequest request = new AlipayRequest().setConfig(config).setSignType(AlipaySignType.RSA)
                                                   .setTradeNo("YX20190306151751161816135").setRefundAmount(1)
                                                   .setRefundReason("无条件退款")
                                                   .setOutRequestNo("REFUND_YX20190306151751161816135");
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

    @Test
    public void alipayRefund() {
        RefundRequest refundRequest = new RefundRequest().setUserId(16135L).setMoney(1).setTotalMoney(1)
                                                         .setTradeNo("YX20190306161941874716135")
                                                         .setPayMethod("alipay.sdk")
                                                         .setReason("不想买了")
                                                         .setType(RefundType.USER_CANCEL_ORDER.getIntValue());
        System.out.println(payService.refund(refundRequest));
    }

    @Test
    public void weixinpayRefund() {
        RefundRequest refundRequest = new RefundRequest().setUserId(50003664L).setMoney(2).setTotalMoney(2)
                                                         .setTradeNo("YX20190312195342333228664")
                                                         .setPayMethod("weixinpay.sdk")
                                                         .setReason("售后退款")
                                                         .setType(RefundType.AFTER_SALE_REFUND.getIntValue());
        System.out.println(payService.refund(refundRequest));
    }

    @Test
    public void payClose() {
        closeMallOrderTask.close();
    }

    @Test
    public void testAlipayClose() throws IOException {
        alipayClose.closeTrade(AlipayConfig.APP, "YX20190227192549468264664");
    }

    @Test
    public void testWeixinpayClose() throws IOException {
        weixinpayClose.closeTrade(WeixinpayConfig.APP, "YX20190227192602581379664");
    }
}
