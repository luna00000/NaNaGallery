package com.netease.snailreader.service.readtime.api.entity.mall.yanxuan;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * @author baizhichao
 */
public class YanXuanOrderRequest implements Serializable {
    private static final long serialVersionUID = -3800424380827325297L;

    private String orderId;

    //下单时间，格式yyyy-MM-dd hh:mm:ss
    private String submitTime;

    //支付时间(预下单可以跟下单时间保持一致)，格式yyyy-MM-dd hh:mm:ss
    private String payTime;

    private String receiverName;

    private String receiverPhone;

    private String receiverProvinceName;

    private String receiverCityName;

    private String receiverDistrictName;

    private String receiverTownName;

    private String receiverAddressDetail;

    //订单金额，格式：50.00
    private BigDecimal realPrice;

    //邮费金额，格式：50.00
    private BigDecimal expFee;

    private String payMethod;

    private List<YanXuanOrderSku> orderSkus;

    public String getOrderId() {
        return orderId;
    }

    public YanXuanOrderRequest setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public String getSubmitTime() {
        return submitTime;
    }

    public YanXuanOrderRequest setSubmitTime(String submitTime) {
        this.submitTime = submitTime;
        return this;
    }

    public YanXuanOrderRequest setSubmitTimeMills(long submitTime) {
        String time = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(new Date((submitTime)));
        return setSubmitTime(time);
    }

    public String getPayTime() {
        return payTime;
    }

    public YanXuanOrderRequest setPayTime(String payTime) {
        this.payTime = payTime;
        return this;
    }

    public YanXuanOrderRequest setPayTimeMills(long payTime) {
        String time = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(new Date((payTime)));
        return setPayTime(time);
    }

    public String getReceiverName() {
        return receiverName;
    }

    public YanXuanOrderRequest setReceiverName(String receiverName) {
        this.receiverName = receiverName;
        return this;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public YanXuanOrderRequest setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
        return this;
    }

    public String getReceiverProvinceName() {
        return receiverProvinceName;
    }

    public YanXuanOrderRequest setReceiverProvinceName(String receiverProvinceName) {
        this.receiverProvinceName = receiverProvinceName;
        return this;
    }

    public String getReceiverCityName() {
        return receiverCityName;
    }

    public YanXuanOrderRequest setReceiverCityName(String receiverCityName) {
        this.receiverCityName = receiverCityName;
        return this;
    }

    public String getReceiverDistrictName() {
        return receiverDistrictName;
    }

    public YanXuanOrderRequest setReceiverDistrictName(String receiverDistrictName) {
        this.receiverDistrictName = receiverDistrictName;
        return this;
    }

    public String getReceiverTownName() {
        return receiverTownName;
    }

    public YanXuanOrderRequest setReceiverTownName(String receiverTownName) {
        this.receiverTownName = receiverTownName;
        return this;
    }

    public String getReceiverAddressDetail() {
        return receiverAddressDetail;
    }

    public YanXuanOrderRequest setReceiverAddressDetail(String receiverAddressDetail) {
        this.receiverAddressDetail = receiverAddressDetail;
        return this;
    }

    public BigDecimal getRealPrice() {
        return realPrice;
    }

    public YanXuanOrderRequest setRealPrice(BigDecimal realPrice) {
        this.realPrice = realPrice;
        return this;
    }

    public YanXuanOrderRequest setRealPriceInCents(int realPriceInCents) {
        return setRealPrice(BigDecimal.valueOf(realPriceInCents).divide(BigDecimal.valueOf(100)));
    }

    public BigDecimal getExpFee() {
        return expFee;
    }

    public YanXuanOrderRequest setExpFee(BigDecimal expFee) {
        this.expFee = expFee;
        return this;
    }

    public YanXuanOrderRequest setExpFeeInCents(int expFeeInCents) {
        return setExpFee(BigDecimal.valueOf(expFeeInCents).divide(BigDecimal.valueOf(100)));
    }

    public String getPayMethod() {
        return payMethod;
    }

    public YanXuanOrderRequest setPayMethod(String payMethod) {
        this.payMethod = payMethod;
        return this;
    }

    public List<YanXuanOrderSku> getOrderSkus() {
        return orderSkus;
    }

    public YanXuanOrderRequest setOrderSkus(List<YanXuanOrderSku> orderSkus) {
        this.orderSkus = orderSkus;
        return this;
    }
}
