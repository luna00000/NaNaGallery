package com.netease.snailreader.service.readtime.impl.entity.yanxuan;

import java.io.Serializable;

import lombok.Data;

@Data
public class YanXuanRefundExpressConfirm implements Serializable {
    private static final long serialVersionUID = -2381895404789606063L;

    private String applyId;

    private String trackingCompany;

    private String trackingNum;

    private long trackingTime;
}
