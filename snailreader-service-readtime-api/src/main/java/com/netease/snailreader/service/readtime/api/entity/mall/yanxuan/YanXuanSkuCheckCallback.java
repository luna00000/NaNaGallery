package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.util.List;

/**
 * @author xuqiang
 * @since 2019-03-12
 */
public class YanXuanSkuCheckCallback implements Serializable {

    private static final long serialVersionUID = 6293181213451036179L;

    private String id;

    private List<SkuCheck> skuChecks;

    // seconds
    private long operateTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<SkuCheck> getSkuChecks() {
        return skuChecks;
    }

    public void setSkuChecks(
            List<SkuCheck> skuChecks) {
        this.skuChecks = skuChecks;
    }

    public long getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(long operateTime) {
        this.operateTime = operateTime;
    }

    public static class SkuCheck implements Serializable {

        private static final long serialVersionUID = 4952057471805452520L;

        private long skuId;

        private int count;

        public long getSkuId() {
            return skuId;
        }

        public void setSkuId(long skuId) {
            this.skuId = skuId;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }
}
