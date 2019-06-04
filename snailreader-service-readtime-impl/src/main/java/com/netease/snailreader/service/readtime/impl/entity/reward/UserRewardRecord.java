package com.netease.snailreader.service.readtime.impl.entity.reward;

import java.io.Serializable;

import com.netease.snailreader.common.ext.mybatis.annotation.KeyProperty;
import lombok.Data;

@Data
public class UserRewardRecord implements Serializable {

    private static final long serialVersionUID = 3505673233703636432L;

    @KeyProperty
    private long id;

    private long userId;

    private long relateUserId;

    private long bookId;

    private String sourceType;

    private String sourceId;

    private String relatedId;

    private int gainMoney;

    private int dayTime;

    private long createTime;

    private int status;
}
