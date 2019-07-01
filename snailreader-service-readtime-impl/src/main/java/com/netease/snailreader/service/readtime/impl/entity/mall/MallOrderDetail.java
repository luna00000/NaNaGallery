package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    private int totalExpFee;

    private int totalMoney;

    private String packageId;

    private String expressCompany;

    private String expressNo;

    private int refundStatus;

    private long createTime;

    private long updateTime;

    public static MallOrderDetail newInstance(MallOrder order, MallOrderSkuDetail skuDetail, int totalExpFee) {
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
        orderDetail.setTotalExpFee(totalExpFee);
        orderDetail.setCreateTime(time);
        orderDetail.setUpdateTime(time);
        return orderDetail;
    }

    public static List<MallOrderDetail> newInstances(final MallOrder order, List<MallOrderSkuDetail> skuDetails) {
        Map<String, Integer> skuUnitExpFeeMap = new HashMap<>(skuDetails.size());
        int currentTotalExpFee = 0;
        for (int i = 0; i < skuDetails.size(); i++) {
            MallOrderSkuDetail skuDetail = skuDetails.get(i);
            int totalExpFee = 0;
            if (order.getOrderMoney() > 0) {
                if (i == skuDetails.size() - 1 && currentTotalExpFee < order.getExpFee()) {
                    totalExpFee = order.getExpFee() - currentTotalExpFee;
                } else {
                    totalExpFee = (int) (order.getExpFee() * (skuDetail.getUnitMoney() * skuDetail.getBuyCount() * 1.0 /
                                                              order.getOrderMoney()));
                }
                currentTotalExpFee += totalExpFee;
            }
            skuUnitExpFeeMap.put(skuDetail.getSkuId(), totalExpFee);
        }
        return skuDetails.stream().map(skuDetail -> MallOrderDetail
                .newInstance(order, skuDetail, skuUnitExpFeeMap.getOrDefault(skuDetail.getSkuId(), 0)))
                         .collect(Collectors.toList());
    }

    public static MallOrderDetail newInstance(String packageId, String expressCompany, String expressNo) {
        MallOrderDetail orderDetail = new MallOrderDetail();
        orderDetail.setPackageId(packageId);
        orderDetail.setExpressCompany(expressCompany);
        orderDetail.setExpressNo(expressNo);
        return orderDetail;
    }

    public static void main(String[] args) {

        MallOrder mallOrder = new MallOrder();
        mallOrder.setExpFee(1000);
        mallOrder.setOrderMoney(3000);

        List<MallOrderSkuDetail> skuDetails = new ArrayList<>();
        MallOrderSkuDetail skuDetail1 = new MallOrderSkuDetail();
        skuDetail1.setSkuId("1");
        skuDetail1.setBuyCount(1);
        skuDetail1.setUnitMoney(1000);
        skuDetails.add(skuDetail1);

        MallOrderSkuDetail skuDetail2 = new MallOrderSkuDetail();
        skuDetail2.setSkuId("2");
        skuDetail2.setBuyCount(1);
        skuDetail2.setUnitMoney(1000);
        skuDetails.add(skuDetail2);

        MallOrderSkuDetail skuDetail3 = new MallOrderSkuDetail();
        skuDetail3.setSkuId("3");
        skuDetail3.setBuyCount(1);
        skuDetail3.setUnitMoney(1000);
        skuDetails.add(skuDetail3);

        newInstances(mallOrder, skuDetails).forEach(orderDetail -> System.out.println(orderDetail.getTotalExpFee()));
    }
}
