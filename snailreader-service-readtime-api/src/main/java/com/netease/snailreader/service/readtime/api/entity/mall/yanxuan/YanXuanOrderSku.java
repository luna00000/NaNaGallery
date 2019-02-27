package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author baizhichao
 */
public class YanXuanOrderSku implements Serializable {
    private static final long serialVersionUID = -844509855735298811L;

    private String skuId;

    private String productName;

    private int saleCount;

    //单价，格式：50.00
    private BigDecimal originPrice;

    //小计，格式：50.00
    private BigDecimal subtotalAmount;

    public String getSkuId() {
        return skuId;
    }

    public YanXuanOrderSku setSkuId(String skuId) {
        this.skuId = skuId;
        return this;
    }

    public String getProductName() {
        return productName;
    }

    public YanXuanOrderSku setProductName(String productName) {
        this.productName = productName;
        return this;
    }

    public int getSaleCount() {
        return saleCount;
    }

    public YanXuanOrderSku setSaleCount(int saleCount) {
        this.saleCount = saleCount;
        return this;
    }

    public BigDecimal getOriginPrice() {
        return originPrice;
    }

    public YanXuanOrderSku setOriginPrice(BigDecimal originPrice) {
        this.originPrice = originPrice;
        return this;
    }

    public YanXuanOrderSku setOriginPriceInCents(int originPriceInCents) {
        return setOriginPrice(BigDecimal.valueOf(originPriceInCents).divide(BigDecimal.valueOf(100)));
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public YanXuanOrderSku setSubtotalAmount(BigDecimal subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
        return this;
    }

    public YanXuanOrderSku setSubtotalAmountInCents(int subtotalAmountInCents) {
        return setSubtotalAmount(BigDecimal.valueOf(subtotalAmountInCents).divide(BigDecimal.valueOf(100)));
    }
}
