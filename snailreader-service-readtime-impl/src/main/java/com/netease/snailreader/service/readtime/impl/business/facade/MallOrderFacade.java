package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;

/**
 * @author xuqiang
 * @since 2019-02-26
 */
@Service
public class MallOrderFacade {

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderDetailService mallOrderDetailService;

    @Transactional(rollbackFor = Exception.class)
    public MallOrder insertOrder(MallOrderRequest orderRequest) {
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
}
