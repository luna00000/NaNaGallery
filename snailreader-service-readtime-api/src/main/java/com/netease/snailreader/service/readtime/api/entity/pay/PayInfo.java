package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class PayInfo implements Serializable {
    private static final long serialVersionUID = 3150114131715603380L;

    private String tradeNo;

    private Object payParams;

    private String payUrl;

    public PayInfo() {
    }

    public PayInfo(String tradeNo, Object payParams) {
        this.tradeNo = tradeNo;
        this.payParams = payParams;
    }

    public PayInfo(String tradeNo, String payUrl) {
        this.tradeNo = tradeNo;
        this.payUrl = payUrl;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo) {
        this.tradeNo = tradeNo;
    }

    public Object getPayParams() {
        return payParams;
    }

    public void setPayParams(Object payParams) {
        this.payParams = payParams;
    }

    public String getPayUrl() {
        return payUrl;
    }

    public void setPayUrl(String payUrl) {
        this.payUrl = payUrl;
    }
}
