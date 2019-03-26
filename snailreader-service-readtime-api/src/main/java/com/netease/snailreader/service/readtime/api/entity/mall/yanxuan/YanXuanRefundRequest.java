package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class YanXuanRefundRequest implements Serializable {
    private static final long serialVersionUID = -1476740440200010909L;

    private String requestId;

    private String orderId;

    private ApplyUser applyUser;

    private AsCustomInfo asCustomInfo;

    private YanXuanApplySku applySku;

    public String getRequestId() {
        return requestId;
    }

    public YanXuanRefundRequest setRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }

    public String getOrderId() {
        return orderId;
    }

    public YanXuanRefundRequest setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public ApplyUser getApplyUser() {
        return applyUser;
    }

    public YanXuanRefundRequest setApplyUser(ApplyUser applyUser) {
        this.applyUser = applyUser;
        return this;
    }

    public YanXuanApplySku getApplySku() {
        return applySku;
    }

    public YanXuanRefundRequest setApplySku(YanXuanApplySku applySku) {
        this.applySku = applySku;
        return this;
    }

    public AsCustomInfo getAsCustomInfo() {
        return asCustomInfo;
    }

    public YanXuanRefundRequest setAsCustomInfo(AsCustomInfo asCustomInfo) {
        this.asCustomInfo = asCustomInfo;
        return this;
    }

    public static class ApplyUser implements Serializable {

        private static final long serialVersionUID = -8474677380905518091L;

        private String name;

        private String mobile;

        public String getName() {
            return name;
        }

        public ApplyUser setName(String name) {
            this.name = name;
            return this;
        }

        public String getMobile() {
            return mobile;
        }

        public ApplyUser setMobile(String mobile) {
            this.mobile = mobile;
            return this;
        }
    }

    public static class AsCustomInfo implements Serializable {
        private static final long serialVersionUID = 297860561499901228L;

        private int templateType;//0标准流程 1自动审核通过 2有回寄物流

        private TemplateData templateData;

        public int getTemplateType() {
            return templateType;
        }

        public AsCustomInfo setTemplateType(int templateType) {
            this.templateType = templateType;
            return this;
        }

        public TemplateData getTemplateData() {
            return templateData;
        }

        public AsCustomInfo setTemplateData(TemplateData templateData) {
            this.templateData = templateData;
            return this;
        }
    }

    public static class TemplateData implements Serializable {
        private static final long serialVersionUID = 7581247043595058083L;

        private AuditInfo auditInfo;

        public AuditInfo getAuditInfo() {
            return auditInfo;
        }

        public TemplateData setAuditInfo(AuditInfo auditInfo) {
            this.auditInfo = auditInfo;
            return this;
        }
    }

    public static class AuditInfo implements Serializable {

        private static final long serialVersionUID = 1204310852715187527L;

        private int auditRes;//1直接退款 2审核通过 当templateType=2时不能为1

        private int auditType;//1无理由 2质量

        public int getAuditRes() {
            return auditRes;
        }

        public AuditInfo setAuditRes(int auditRes) {
            this.auditRes = auditRes;
            return this;
        }

        public int getAuditType() {
            return auditType;
        }

        public AuditInfo setAuditType(int auditType) {
            this.auditType = auditType;
            return this;
        }
    }
}
