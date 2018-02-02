package com.netease.snailreader.service.readtime;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Sets;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeGainWay;
import com.netease.snailreader.service.readtime.impl.constant.ReadTimeType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.activity.UserActivityRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadTime;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * Created On 01/30 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class GiftCodeTakeBack extends BaseTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    @Autowired
    private LocalReadTimeService localReadTimeService;

    @Autowired
    private UserActivityRecordMapper userActivityRecordMapper;

    private int gainWay = ReadTimeGainWay.GIFT_CODE_TAKE_BACK.getIntValue();

    private String platform = ClientPlatform.CLIENT.getStringValue();

    private String deviceId = null;

    private Set<String> excludedActivityCodes = Sets.newHashSet("GiftCode_1508832717026", "GiftCode_1513244780382");

    @Test
    public void takeBack() {
        List<Long> userIds = Arrays
                .asList(2289748L, 2395538L, 1102524L, 2270954L, 2451637L, 2457096L, 28765L, 831934L, 104005L, 2393432L,
                        778350L, 346820L, 2452648L, 104942L, 1657763L, 1870533L, 3370L, 98826L, 2364153L, 686398L,
                        2263544L, 2396711L, 1519720L, 2099224L, 1601148L, 2470638L, 68776L, 100159L, 193237L, 1983561L,
                        2067241L, 2436995L, 2357807L, 2376696L, 2378915L, 2476879L, 1919531L, 2314823L, 2364912L,
                        90478L, 2482721L, 1561450L, 104082L, 2474808L, 2411087L, 2284841L, 2284957L, 504456L, 1530837L,
                        2467963L, 620645L, 770953L, 711253L, 1528467L, 2264054L, 1674114L, 2468649L, 848549L, 2118033L,
                        2478332L, 3534683L, 2405751L, 1729057L, 2471045L, 2419435L, 2441746L, 1437847L, 2404940L,
                        1486322L, 2468715L, 1953670L, 2492556L, 2396352L, 2538582L, 2338659L, 3767082L, 2943275L,
                        3579800L, 2458824L, 3570099L, 3814859L, 2944473L, 3799057L, 3799645L, 1640823L, 2231392L,
                        3647855L, 3217147L, 3486258L, 3705109L, 3473791L, 3639616L, 3787989L, 3678225L, 3785150L,
                        2164155L, 3448173L, 3642531L, 3648294L, 3637170L, 3705113L, 2291487L, 2294585L, 3439412L,
                        2409652L, 3378233L);
        //        SqlQuery sqlQuery = new SqlQuery().columns("UserId").whereEquals("Status", -1);
        //        List<Long> userIds = userMapper.partiallySelectListNoLimit(sqlQuery);
        for (Long userId : userIds) {
            takeBack(userId);
        }
    }

    public void takeBack(long userId) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", ReadTimeGainWay.GIFT_CODE_TAKE_BACK)
                .andEquals("Type", ReadTimeType.DEAD_LINE);
        List<ReadTime> takeBackReadTimes = localReadTimeService.getByPageQuery(sqlQuery.pageQuery(1, 1000, false));
        int alreadyTakeBackDays = 0;
        for (ReadTime readTime : takeBackReadTimes) {
            if (StringUtils.isNumeric(readTime.getRelatedId())) {
                alreadyTakeBackDays += Integer.parseInt(readTime.getRelatedId());
            }
        }

        long time = System.currentTimeMillis();
        sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", userId).andEquals("GainWay", ReadTimeGainWay.ACTIVITY_GIFT_GIFT_CODE)
                .andEquals("Type", ReadTimeType.DEAD_LINE).andGreaterThan("EndTime", time);
        int days = -alreadyTakeBackDays;
        List<Long> userActivityRecordIds = new ArrayList<>();
        for (ReadTime readTime : localReadTimeService.getByPageQuery(sqlQuery.pageQuery(1, 10000, false))) {
            if (StringUtils.isNumeric(readTime.getRelatedId())) {
                userActivityRecordIds.add(Long.valueOf(readTime.getRelatedId()));
            }
        }
        if (userActivityRecordIds.isEmpty()) {
            return;
        }
        sqlQuery = new SqlQuery().whereIn("Id", userActivityRecordIds, true);
        for (UserActivityRecord record : userActivityRecordMapper.partiallySelectListNoLimit(sqlQuery)) {
            if (excludedActivityCodes.contains(record.getActivityCode())) {
                continue;
            }
            days += JacksonUtil.readTree(record.getExtraInfo()).get("giftDays").asInt();
        }

        if (days > 10) {
            readTimeFacade
                    .takeBackDeadLineReadTime(userId, days, gainWay, time, String.valueOf(days), platform, deviceId);
            System.out.printf("success take back %d days for userId=%d\n", days, userId);
        } else if (days > 0) {
            System.out.printf("ignore take back %d days for userId=%d\n", days, userId);
        }
    }
}
