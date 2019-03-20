package com.netease.snailreader.service.readtime;

import java.util.Collections;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.MallService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallRefundRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderPackageCallback;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderPackageService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;
import com.netease.snailreader.service.readtime.impl.task.MallOrderTask;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public class MallOrderTest extends BaseTest {

    @Autowired
    private MallOrderFacade mallOrderFacade;

    @Autowired
    private MallService mallService;

    @Autowired
    private MallOrderPackageService mallOrderPackageService;

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderTask mallOrderTask;

    @Test
    public void test() {
        MallOrder mallOrder = mallOrderService.getMallOrder(151);
        mallOrderFacade.onOrderPaid(mallOrder);
    }

    @Test
    public void test2() {
        mallService.cancelOrder(189, "不想买了");
    }

    @Test
    public void test3() {
        MallOrderPackage mallOrderPackage = new MallOrderPackage();
        mallOrderPackage.setPackageId("5001451422");
        mallOrderPackage.setOrderId(50);
        mallOrderPackageService.updatePackageAsDelivered(mallOrderPackage);
    }

    @Test
    public void test4() {
        String test = "{\"sign\":\"C8648FB37860D090BE93430AB2AF7656\",\"orderPackage\":\"{\\\"expCreateTime\\\":1551442438971,\\\"expressDetailInfos\\\":[{\\\"expressCompany\\\":\\\"EMS\\\",\\\"expressNo\\\":\\\"613079\\\",\\\"skus\\\":[{\\\"activityTotalAmount\\\":0.00,\\\"couponTotalAmount\\\":0.00,\\\"originPrice\\\":10.00,\\\"productName\\\":\\\"openapi专用勿改10038001\\\",\\\"saleCount\\\":1,\\\"skuId\\\":\\\"10038001\\\",\\\"subtotalAmount\\\":10.00}],\\\"storeHouseName\\\":\\\"EMS杭州仓\\\"}],\\\"expressInfos\\\":[{\\\"expressCompany\\\":\\\"EMS\\\",\\\"expressNos\\\":[\\\"613079\\\"]}],\\\"orderId\\\":\\\"YX20190301144509904257664\\\",\\\"packageId\\\":5001451390}\",\"appKey\":\"5e487f5a99c3402db20b335751b08927\",\"method\":\"yanxuan.notification.order.delivered\",\"timestamp\":\"2019-03-01 20:13:59\"}\n";
        YanXuanOrderPackageCallback callback = JacksonUtil
                .readValue(JacksonUtil.readTree(test).get("orderPackage").asText(), YanXuanOrderPackageCallback.class);

        mallOrderFacade.onOrderDelivered(callback);
    }

    @Test
    public void test5() {
        mallOrderFacade.getExpress(Collections.singleton(49L));
    }

    @Test
    public void test6() {
        MallRefundRequest request = new MallRefundRequest();
        request.setCount(1);
        request.setOrderId(49);
        request.setRefundReason("测试");
        request.setRefundReasonDesc("测试描述");
        request.setSkuId("10038001");
        mallService.applyRefund(request);
    }

    @Test
    public void test7() {
        String deliveryInfo = "{\"expCreateTime\":1551956811895,\"expressDetailInfos\":[{\"expressCode\":\"ems\",\"expressCompany\":\"EMS\",\"expressNo\":\"711922\",\"skus\":[{\"activityTotalAmount\":0.00,\"couponTotalAmount\":0.00,\"originPrice\":116.20,\"productName\":\"渠道书架测试2121\",\"saleCount\":1,\"skuId\":\"1087002\",\"subtotalAmount\":116.20}],\"storeHouseName\":\"EMS南京仓\"}],\"expressInfos\":[{\"expressCompany\":\"EMS\",\"expressNos\":[\"711922\"]}],\"orderId\":\"208\",\"packageId\":5001458254}";
        YanXuanOrderPackageCallback callback = JacksonUtil
                .treeToValue(JacksonUtil.readTree(deliveryInfo), YanXuanOrderPackageCallback.class);
        mallOrderFacade.onOrderDelivered(callback);
    }

    @Test
    public void test8() {
        mallOrderFacade.confirmOrder(409);
    }

    @Test
    public void test9() {
        mallOrderTask.freeCreatedOrders();
    }

    @Test
    public void test10() {
        mallOrderTask.autoReceivePackage();
    }
}
