package com.netease.snailreader.service.readtime.api.entity.mall;

import java.io.Serializable;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
public class MallOrderSkuDetail implements Serializable {

    private static final long serialVersionUID = -8850453054174679830L;

    private long productId;

    private String productName;

    private String productImage;

    private String skuId;

    private String skuName;

    private String skuImage;

    private int unitMoney;

    private int buyCount;

    public long getProductId() {
        return productId;
    }

    public void setProductId(long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getSkuImage() {
        return skuImage;
    }

    public void setSkuImage(String skuImage) {
        this.skuImage = skuImage;
    }

    public int getUnitMoney() {
        return unitMoney;
    }

    public void setUnitMoney(int unitMoney) {
        this.unitMoney = unitMoney;
    }

    public int getBuyCount() {
        return buyCount;
    }

    public void setBuyCount(int buyCount) {
        this.buyCount = buyCount;
    }
}
