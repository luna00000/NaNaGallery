package com.netease.snailreader.service.readtime.impl.entity.yanxuan;

import java.io.Serializable;

import lombok.Data;

@Data
public class YanXuanRefundSystemCancel implements Serializable {
    private static final long serialVersionUID = 5720943384604175506L;

    private String applyId;

    private String orderId;

    private String errorMsg;
}
