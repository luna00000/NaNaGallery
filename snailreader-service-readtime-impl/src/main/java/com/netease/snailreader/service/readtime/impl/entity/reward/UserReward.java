package com.netease.snailreader.service.readtime.impl.entity.reward;

import java.io.Serializable;

import lombok.Data;

@Data
public class UserReward implements Serializable {

    private static final long serialVersionUID = -6052338903515414734L;

    private long id;

    private long userId;

    private int money;

    private long createTime;
}
