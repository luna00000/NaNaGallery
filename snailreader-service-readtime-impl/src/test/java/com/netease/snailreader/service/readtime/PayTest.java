package com.netease.snailreader.service.readtime;

import java.io.IOException;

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
import com.netease.snailreader.service.readtime.impl.task.MallOrderTask;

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
    private MallOrderTask mallOrderTask;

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
                                                         .setType(RefundType.ORDER_CANCEL.getIntValue());
        System.out.println(payService.refund(refundRequest));
    }

    @Test
    public void weixinpayRefund() {
        RefundRequest refundRequest = new RefundRequest().setUserId(50003664L).setMoney(2).setTotalMoney(2)
                                                         .setTradeNo("12344")
                                                         .setPayMethod("weixinpay.sdk")
                                                         .setReason("售后退款")
                                                         .setType(RefundType.AFTER_SALE_REFUND.getIntValue());
        System.out.println(payService.refund(refundRequest));
    }

    @Test
    public void payClose() {
        mallOrderTask.closeUnpaidOrders();
    }

    @Test
    public void testAlipayClose() throws IOException {
        alipayClose.closeTrade(AlipayConfig.APP, "YX20190227192549468264664");
    }

    @Test
    public void testWeixinpayClose() throws IOException {
        weixinpayClose.closeTrade(WeixinpayConfig.APP, "YX20190227192602581379664");
    }

    @Test
    public void test1() {
        String content = "<xml><return_code>SUCCESS</return_code><appid><![CDATA[wx0ca9ea7300df70cd]]></appid><mch_id><![CDATA[1387797602]]></mch_id><nonce_str><![CDATA[85361554af492d2ac83cb9023123ac43]]></nonce_str><req_info><![CDATA[zoNBNJ+c8bPeuq7B3giKVLkevW1Bt6zesg9xfPuGCvmbeeaZvXcy1I/zLkoEXKnq1L1aFXj3wQ9M29FOKr2wmZrzYD403vRH2oU/cZ2yiYUfSV72/yYojWcpAIOiXF0NEzZobjICpFYAcBn6mVmp8bW4wBvzKu/wRoRU+bFiUscBhXBFi6JszZFFNzvcnP3DiQvnVgqsgocp9Cmd9oL1yrjJgFK0v+ESByX4WaQdYM8VneMOzFEdSuERvVFmxUAAOqrs/43lg0l/cQjkR3eYKC4CiZbTxKq6Jopq8yE4MKHZeKlk6wGDSM753HCvQ9eRYrqMCE+tYxYrtvvoAZm23C780v3Z82nPLPp8jRmZsE9ZOPnvglcZD8yq/X4yCCZe1EfiAnOAguxJSh0T4MzkLMXBRWsf7TFi7/JApzGo4xP+JUP6BwEfdTOtLIWbwnbvZAcfIStKBll7S8VGd5ZdYhIfp9FFerMziWAxEWJIAp7WbRat+WzovO1W+37yWSmtXE8iUVMODaUZmI/wg11xHxCSWHYWmzpMKNp7KlQRTv6AQlCCLmhvw5TAtzNZ+2CA5eoKGy7ccRQ59SREYvn2rgvml0pq1osWaH7+Y8gHEstOgSvwlq5NzQS82tilycjWYB1wq07IqQvPyeXFo6e6id7i3hT9vJWhJKR3PklXu5gTdjL4P27AmoF+fW/3p/Z1qVEUSK0VPM4PHjURSaEuQYV6kaJiGRQFu+9vFxE8hOODugwTNIDG1YsQ/u8iEUesBu3lt+A4rOT9Wnz/RTMcMz5AmPtaOHSH6lJbgZtx9bDuwWX4vYY8FukjGCm2/Ipa2/NyPsHYuaP2woGvFa7sYv17/W8yhrixLwiqNwu4yuguxzgiHOUjpqZ3bDp/eieHv/HFCqSUVYqstCx1qtsjXyWafa3wE8ba2jN96ik3em5mQJFOEcFLSvIEQEKdNaE730I+ZT5IUPSMVAyTWdgnj76tLqQoL17O6Cmef7lokMMwXvDoi5TOWRhzlHLeRUWURTw6vofoLduSaBGHfcxC5lU81kvbTsg3c2Br6L1Xwz07+FtdTVdMe3I57qkkxwgR]]></req_info></xml>";
        payService.weixinpayRefundCallback(content);
    }
}
