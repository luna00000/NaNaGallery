package com.netease.snailreader.service.readtime.impl.entity.reward;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.impl.constant.reward.UserRewardGainWay;
import lombok.Data;

@Data
public class UserRewardBalanceRecord implements Serializable {
    private static final long serialVersionUID = 692520617073678118L;

    private long id;

    private long userId;

    private int gainMoney;

    private UserRewardGainWay gainWay;

    private int oldMoney;

    private int newMoney;

    private String relatedId;

    private long createTime;
}
