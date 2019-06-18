package com.netease.snailreader.service.readtime.impl.entity.reward;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.impl.constant.reward.CheatRecordStatus;
import lombok.Data;

@Data
public class UserCheatRecord implements Serializable {

    private static final long serialVersionUID = 8814000074982398412L;

    private long id;

    private long userId;

    private String type;

    private int dayTime;

    private String operator;

    private String remark;

    private CheatRecordStatus status;

    private long createTime;

    private long updateTime;
}
