package com.netease.snailreader.service.readtime;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;

/**
 * Created On 01/30 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class InviteGiftTakeBack extends BaseTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    private int gainWay = ReadTimeGainWay.INVITE_GIFT_TAKE_BACK.getIntValue();

    private String platform = ClientPlatform.CLIENT.getStringValue();

    private String deviceId = null;

    @Test
    public void takeBack() {
        SqlQuery sqlQuery = new SqlQuery().columns("UserId").whereEquals("Status", -1);
        List<Long> userIds = userMapper.partiallySelectListNoLimit(sqlQuery);
        for (Long userId : userIds) {
            takeBack(userId);
        }
    }

    public void takeBack(long userId) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", ReadTimeGainWay.INVITE_GIFT_TAKE_BACK)
                .andEquals("Type", ReadTimeType.DEAD_LINE);
        List<ReadTime> takeBackReadTimes = localReadTimeService.getByPageQuery(sqlQuery.pageQuery(1, 1000, false));
        int alreadyTakeBackDays = 0;
        for (ReadTime readTime : takeBackReadTimes) {
            if (StringUtils.isNumeric(readTime.getRelatedId())) {
                alreadyTakeBackDays += Integer.parseInt(readTime.getRelatedId());
            }
        }

        sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", ReadTimeGainWay.ACTIVITY_GIFT_INVITE_CODE)
                .andEquals("Type", ReadTimeType.DEAD_LINE);
        int days = localReadTimeService.countBySqlQuery(sqlQuery) - alreadyTakeBackDays;
        if (days > 10) {
            long time = System.currentTimeMillis();
            readTimeFacade
                    .takeBackDeadLineReadTime(userId, days, gainWay, time, String.valueOf(days), platform, deviceId);
            System.out.printf("success take back %d days for userId=%d\n", days, userId);
        } else if (days > 0) {
            System.out.printf("ignore take back %d days for userId=%d\n", days, userId);
        }
    }
}
