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

    private BigDecimal originPrice;

    private BigDecimal subtotalAmount;

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getSaleCount() {
        return saleCount;
    }

    public void setSaleCount(int saleCount) {
        this.saleCount = saleCount;
    }

    public BigDecimal getOriginPrice() {
        return originPrice;
    }

    public void setOriginPrice(BigDecimal originPrice) {
        this.originPrice = originPrice;
    }

    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }

    public void setSubtotalAmount(BigDecimal subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }
}
