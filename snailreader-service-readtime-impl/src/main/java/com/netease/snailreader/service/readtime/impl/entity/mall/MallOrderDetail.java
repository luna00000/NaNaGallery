package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderSkuDetail;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Getter
@Setter
public class MallOrderDetail implements Serializable {

    private static final long serialVersionUID = -1962376446612957010L;

    @KeyProperty
    private long id;

    private long userId;

    private long orderId;

    private long productId;

    private String productName;

    private String productImage;

    private String skuId;

    private String skuName;

    private String skuImage;

    private int buyCount;

    private int unitMoney;

    private int totalMoney;

    private String packageId;

    private String expressCompany;

    private String expressNo;

    private int refundStatus;

    private long createTime;

    private long updateTime;

    public static MallOrderDetail newInstance(MallOrder order, MallOrderSkuDetail skuDetail) {
        MallOrderDetail orderDetail = new MallOrderDetail();
        long time = System.currentTimeMillis();
        orderDetail.setUserId(order.getUserId());
        orderDetail.setOrderId(order.getOrderId());
        orderDetail.setProductId(skuDetail.getProductId());
        orderDetail.setProductName(skuDetail.getProductName());
        orderDetail.setProductImage(skuDetail.getProductImage());
        orderDetail.setSkuId(skuDetail.getSkuId());
        orderDetail.setSkuName(skuDetail.getSkuName());
        orderDetail.setBuyCount(skuDetail.getBuyCount());
        orderDetail.setUnitMoney(skuDetail.getUnitMoney());
        orderDetail.setTotalMoney(skuDetail.getUnitMoney() * skuDetail.getBuyCount());
        orderDetail.setSkuImage(skuDetail.getSkuImage());
        orderDetail.setCreateTime(time);
        orderDetail.setUpdateTime(time);
        return orderDetail;
    }

    public static MallOrderDetail newInstance(String packageId, String expressCompany, String expressNo) {
        MallOrderDetail orderDetail = new MallOrderDetail();
        orderDetail.setPackageId(packageId);
        orderDetail.setExpressCompany(expressCompany);
        orderDetail.setExpressNo(expressNo);
        return orderDetail;
    }
}
