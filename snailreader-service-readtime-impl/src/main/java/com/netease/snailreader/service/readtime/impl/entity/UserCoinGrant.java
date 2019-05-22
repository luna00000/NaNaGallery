package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import lombok.Data;

@Data
public class UserCoinGrant implements Serializable {
    private static final long serialVersionUID = -7000782107968935327L;

    @KeyProperty
    private long id;

    private long userId;

    private String operator;

    private String remark;

    private long createTime;

    private long taskId;
}
