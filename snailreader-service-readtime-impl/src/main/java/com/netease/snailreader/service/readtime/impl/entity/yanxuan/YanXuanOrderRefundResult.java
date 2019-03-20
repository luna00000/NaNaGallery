package com.netease.snailreader.service.readtime.impl.entity.yanxuan;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class YanXuanOrderRefundResult implements Serializable {
    private static final long serialVersionUID = 5384126326414435354L;

    private String applyId;

    private String orderId;

    private List<RefundSku> refundSkuList;

    @Data
    public static class RefundSku implements Serializable {
        private static final long serialVersionUID = -7135915427231440673L;

        private String skuId;

        private int count;

        private List<OperateSku> operateSkus;
    }

    @Data
    public static class OperateSku implements Serializable {

        private static final long serialVersionUID = -3897409510020476962L;

        private String skuId;

        private int status;

        private String reason;

        private int exceptionType;
    }
}
