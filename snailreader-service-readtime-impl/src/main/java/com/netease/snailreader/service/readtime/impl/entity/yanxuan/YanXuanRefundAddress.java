package com.netease.snailreader.service.readtime.impl.entity.yanxuan;

import java.io.Serializable;

import lombok.Data;

@Data
public class YanXuanRefundAddress implements Serializable {
    private static final long serialVersionUID = -6404705386387185532L;

    private String applyId;

    private String orderId;

    private int type;//1：无理由(普通退货);2：质量问题(顺丰到付)

    private MallReturnAddress returnAddr;

    @Data
    public static class MallReturnAddress implements Serializable {

        private static final long serialVersionUID = 1877004122356447969L;

        private String provinceName;

        private String cityName;

        private String districtName;

        private String address;

        private String fullAddress;

        private String zipCode;

        private String name;

        private String mobile;
    }
}
