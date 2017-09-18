package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * @author baizhichao
 */
public class IAP implements Serializable {
    private static final long serialVersionUID = 6228968398885537097L;

    private String transactionId;

    private String originalTransactionId;

    private String productId;

    private long payTime;

    private String receiptKey;

    private boolean sandbox;

    public IAP(String transactionId, String originalTransactionId, String productId, long payTime, String receiptKey,
               boolean sandbox) {
        this.transactionId = transactionId;
        this.originalTransactionId = originalTransactionId;
        this.productId = productId;
        this.payTime = payTime;
        this.receiptKey = receiptKey;
        this.sandbox = sandbox;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getOriginalTransactionId() {
        return originalTransactionId;
    }

    public void setOriginalTransactionId(String originalTransactionId) {
        this.originalTransactionId = originalTransactionId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public long getPayTime() {
        return payTime;
    }

    public void setPayTime(long payTime) {
        this.payTime = payTime;
    }

    public String getReceiptKey() {
        return receiptKey;
    }

    public void setReceiptKey(String receiptKey) {
        this.receiptKey = receiptKey;
    }

    public boolean isSandbox() {
        return sandbox;
    }

    public void setSandbox(boolean sandbox) {
        this.sandbox = sandbox;
    }

    public boolean isOriginalTransaction() {
        return StringUtils.equals(this.transactionId, this.originalTransactionId);
    }

    public String toJsonString() {
        return JacksonUtil.toString(this);
    }

    public static List<IAP> parse(JsonNode rootNode, String receiptKey, boolean sandbox) {
        List<IAP> iapList = new LinkedList<IAP>();
        JsonNode receiptNode = rootNode.get("receipt");
        if (receiptNode.has("in_app")) {
            JsonNode inAppNode = receiptNode.get("in_app");
            for (Iterator<JsonNode> it = inAppNode.iterator(); it.hasNext(); ) {
                JsonNode node = it.next();
                String transactionId = node.get("transaction_id").asText();
                String originalTransactionId = node.get("original_transaction_id").asText();
                String productId = node.get("product_id").asText();
                String purchaseDate = node.get("purchase_date").asText();
                long payTime = DateUtil.parseDateTime(purchaseDate, "yyyy-MM-dd HH:mm:ss ZZZ").getMillis();
                iapList.add(new IAP(transactionId, originalTransactionId, productId, payTime, receiptKey, sandbox));
            }
        } else if (receiptNode.has("product_id")) {
            String transactionId = receiptNode.get("transaction_id").asText();
            String originalTransactionId = receiptNode.get("original_transaction_id").asText();
            String productId = receiptNode.get("product_id").asText();
            String purchaseDate = receiptNode.get("purchase_date").asText();
            long payTime = DateUtil.parseDateTime(purchaseDate, "yyyy-MM-dd HH:mm:ss ZZZ").getMillis();
            iapList.add(new IAP(transactionId, originalTransactionId, productId, payTime, receiptKey, sandbox));
        }
        return iapList;
    }
}
