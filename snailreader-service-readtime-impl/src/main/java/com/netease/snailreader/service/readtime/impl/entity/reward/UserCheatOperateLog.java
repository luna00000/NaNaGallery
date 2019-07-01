package com.netease.snailreader.service.readtime.impl.entity.reward;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.impl.constant.reward.CheatOperateStatus;
import lombok.Data;

@Data
public class UserCheatOperateLog implements Serializable {
    private static final long serialVersionUID = -3313605471013096730L;

    private long id;

    private long cheatRecordId;

    private String operator;

    private String remark;

    private String message;

    private CheatOperateStatus status;

    private long createTime;
}
