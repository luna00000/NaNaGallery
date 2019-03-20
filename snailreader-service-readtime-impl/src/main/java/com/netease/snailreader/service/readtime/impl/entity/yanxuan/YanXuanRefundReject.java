package com.netease.snailreader.service.readtime.impl.entity.yanxuan;

import java.io.Serializable;

import lombok.Data;

@Data
public class YanXuanRefundReject implements Serializable {
    private static final long serialVersionUID = -5237825758749880586L;

    private String applyId;

    private String orderId;

    private String rejectReason;
}
