package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderSkuDetail;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResult;
import com.netease.snailreader.service.readtime.api.exception.MallOrderException;
import com.netease.snailreader.service.readtime.impl.business.message.listener.mall.MallMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderPackageService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallPaymentService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallSkuService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallPayment;

/**
 * @author xuqiang
 * @since 2019-02-26
 */
@Service
public class MallOrderFacade implements MallMessageListener {

    private static final Logger logger = LoggerFactory.getLogger("MALL");

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderDetailService mallOrderDetailService;

    @Autowired
    private MallPaymentService mallPaymentService;

    @Autowired
    private MallOrderPackageService mallOrderPackageService;

    @Autowired
    private YanXuanService yanXuanService;

    @Autowired
    private MallSkuService mallSkuService;

    @Transactional(rollbackFor = Exception.class)
    public MallOrder createOrder(MallOrderRequest orderRequest) {
        List<MallOrderSkuDetail> skuDetails = orderRequest.getSkuDetails();
        for (MallOrderSkuDetail skuDetail : skuDetails) {
            int count = mallSkuService.decInventory(skuDetail.getSkuId(), skuDetail.getBuyCount());
            if (count != 1) {
                throw new MallOrderException();
            }
        }
        MallOrder mallOrder = MallOrder.newInstance(orderRequest);
        int insertCount = mallOrderService.insertOrder(mallOrder);
        if (insertCount != 1) {
            throw new IllegalStateException("add mall order error");
        }
        List<MallOrderDetail> mallOrderDetails = orderRequest.getSkuDetails().stream().map(skuDetail -> MallOrderDetail
                .newInstance(mallOrder, skuDetail)).collect(Collectors.toList());
        insertCount = mallOrderDetailService.insertOrderDetails(mallOrderDetails);
        if (insertCount != orderRequest.getSkuDetails().size()) {
            throw new IllegalStateException("add mall order details error");
        }
        return mallOrder;
    }

    @Transactional(rollbackFor = Exception.class)
    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "mall.order.paid",
                 body = "#order.getOrderId()")
    public void mallOrderPaid(MallOrder order, MallPayment payment, long payTime) {
        mallOrderService.updateMallOrderAsPaid(order.getOrderId(), payTime);
        mallPaymentService.addMallPayment(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderPaid(long orderId) {
        try {
            MallOrder mallOrder = mallOrderService.getMallOrder(orderId);
            if (mallOrder == null) {
                throw new IllegalStateException("mallOrder not found, orderId: " + orderId);
            }
            YanXuanOrderResponse response = yanXuanService.preCreateOrderPaid(mallOrder.getOrderNo());
            if (!response.isSuccess()) {
                throw new RuntimeException("preCreateOrderPaid error");
            }
            YanXuanOrderResult orderResult = response.getParsedResult();
            if (orderResult != null && CollectionUtils.isNotEmpty(orderResult.getOrderPackages())) {
                List<MallOrderPackage> orderPackages = orderResult.getOrderPackages().stream()
                                                                  .map((orderPackage -> MallOrderPackage
                                                                          .newInstance(mallOrder, orderPackage)))
                                                                  .collect(Collectors.toList());
                mallOrderPackageService.addOrderPackages(orderPackages);
                // todo: 是否需要遍历
            }
            // todo: 是否需要判断状态
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
