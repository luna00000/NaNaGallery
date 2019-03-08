package com.netease.snailreader.service.readtime.impl.entity.mall;

import java.io.Serializable;

import lombok.Data;

@Data
public class MallRefundResult implements Serializable {
    private static final long serialVersionUID = -6572716320486891716L;

    private long id;

    private String applyId;

    private long orderId;

    private String skuId;

    private int count;

    private int exceptionType;

    private int status;

    private String reason;

    private long createTime;
}
