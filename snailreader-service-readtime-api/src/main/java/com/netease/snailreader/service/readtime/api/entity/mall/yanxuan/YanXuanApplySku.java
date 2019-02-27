package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author baizhichao
 */
public class YanXuanApplySku implements Serializable {

    private static final long serialVersionUID = -6533850036418663094L;

    private String packageId;

    private String skuId;

    private int count;

    private Reason applySkuReason;

    private List<Picture> applyPicList;

    private BigDecimal originalPrice;

    private BigDecimal subtotalPrice;

    public String getPackageId() {
        return packageId;
    }

    public YanXuanApplySku setPackageId(String packageId) {
        this.packageId = packageId;
        return this;
    }

    public String getSkuId() {
        return skuId;
    }

    public YanXuanApplySku setSkuId(String skuId) {
        this.skuId = skuId;
        return this;
    }

    public int getCount() {
        return count;
    }

    public YanXuanApplySku setCount(int count) {
        this.count = count;
        return this;
    }

    public Reason getApplySkuReason() {
        return applySkuReason;
    }

    public YanXuanApplySku setApplySkuReason(Reason applySkuReason) {
        this.applySkuReason = applySkuReason;
        return this;
    }

    public List<Picture> getApplyPicList() {
        return applyPicList;
    }

    public YanXuanApplySku setApplyPicList(List<Picture> applyPicList) {
        this.applyPicList = applyPicList;
        return this;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public YanXuanApplySku setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
        return this;
    }

    public YanXuanApplySku setOriginalPriceInCents(int originalPriceInCents) {
        return setOriginalPrice(BigDecimal.valueOf(originalPriceInCents).divide(BigDecimal.valueOf(100)));
    }

    public BigDecimal getSubtotalPrice() {
        return subtotalPrice;
    }

    public YanXuanApplySku setSubtotalPrice(BigDecimal subtotalPrice) {
        this.subtotalPrice = subtotalPrice;
        return this;
    }

    public YanXuanApplySku setSubtotalPriceInCents(int subtotalPriceInCents) {
        return setSubtotalPrice(BigDecimal.valueOf(subtotalPriceInCents).divide(BigDecimal.valueOf(100)));
    }

    public static class Reason implements Serializable {

        private static final long serialVersionUID = 8381589515292375134L;

        private String reason;

        private String reasonDesc;

        public String getReason() {
            return reason;
        }

        public Reason setReason(String reason) {
            this.reason = reason;
            return this;
        }

        public String getReasonDesc() {
            return reasonDesc;
        }

        public Reason setReasonDesc(String reasonDesc) {
            this.reasonDesc = reasonDesc;
            return this;
        }
    }

    public static class Picture implements Serializable {

        private static final long serialVersionUID = 1713589695609105211L;

        private String url;

        private String fileName;

        public String getUrl() {
            return url;
        }

        public Picture setUrl(String url) {
            this.url = url;
            return this;
        }

        public String getFileName() {
            return fileName;
        }

        public Picture setFileName(String fileName) {
            this.fileName = fileName;
            return this;
        }
    }
}


