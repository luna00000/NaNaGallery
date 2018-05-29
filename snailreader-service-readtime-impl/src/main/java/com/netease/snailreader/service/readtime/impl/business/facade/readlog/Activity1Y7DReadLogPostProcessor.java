package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.ReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserActivityRecord;
import com.netease.snailreader.service.readtime.impl.util.SimpleConfig;

/**
 * Created On 05/29 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
class Activity1Y7DReadLogPostProcessor implements ReadLogPostProcessor {

    private static final String CODE = "WN_201806_1Y7D";

    private static final KeyMaker keymaker = KeyMakerFactory.getKeyMaker(CODE);

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private UserService userService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ReadTimeService readTimeService;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Autowired
    private NkvService nkvService;

    @Override
    public boolean isAsync() {
        return true;
    }

    @Override
    public void process(long userId, ImmutableList<ReadLog> readLogs, ClientInfo clientInfo) {
        DateTime now = DateTime.now();
        long time = now.getMillis();
        SimpleConfig config = propertiesService.getConfig(PropertyName.ACTIVITY_1Y7D_CONFIG);
        int hour = now.getHourOfDay();
        for (String muteHour : StringUtils.split(config.get("muteHours", "0,1,2,3,4,5,6"), ", \t\r\n")) {
            if (muteHour.equals(String.valueOf(hour))) {
                return;
            }
        }

        if (readTimeService.getDeadLineReadTime(userId) > 0) {
            //付费用户除外
            return;
        }

        User user = userService.getUser(userId);
        long _7DaysAgoZeroTime = now.withMillisOfDay(0).minusDays(6).getMillis();
        if (user == null || user.getType() != 0 || user.getCreateTime() < _7DaysAgoZeroTime) {
            //非7日内新用户除外
            return;
        }

        if (readDataAdapter.addDayReadTimes(userId, time, 0) < config.getInt("minReadSeconds", 1800)) {
            return;
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("ActivityCode", CODE).and().leftBracket().whereEquals("UserId", userId)
                .orEquals("DeviceId", clientInfo.getDeviceId()).rightBracket();

        if (userActivityRecordService.count(sqlQuery) > 0) {
            return;
        }

        if (!nkvService.getLock(keymaker.make(userId), 60)) {
            return;
        }

        UserActivityRecord record = new UserActivityRecord();
        record.setUserId(userId);
        record.setDeviceId(clientInfo.getDeviceId());
        record.setActivityCode(CODE);
        record.setRelatedId("readTimes");
        record.setCreateTime(time);
        record.setUserId(time);
        userActivityRecordService.add(record);
        rabbitTemplate.convertAndSend(CommonConfig.MQ.DEFAULT_EXCHANGE, "activity.1y7d", record.getId());
    }
}
