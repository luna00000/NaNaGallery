package com.netease.snailreader.service.readtime.impl.business.facade.readlog;

import java.io.IOException;

import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.api.ReadTimeService;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.activity.UserActivityRecordService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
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
class Activity1Y7DReadLogPostProcessor extends AbstractReadLogPostProcessor {

    private static final String CODE = "WN_201806_1Y7D";

    private static final Logger logger = LoggerFactory.getLogger(CODE);

    private static final KeyMaker keymaker = KeyMakerFactory.getKeyMaker(CODE);

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private UserService userService;

    @Autowired
    private ReadTimeService readTimeService;

    @Autowired
    private UserActivityRecordService userActivityRecordService;

    @Autowired
    @Qualifier("unionKvService")
    private KvService kvService;

    @Autowired
    private YunXinService yunXinService;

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

        if (!kvService.getLock(keymaker.make("ConcurrentLock", userId), 30)) {
            return;
        }

        if (readTimeService.getDeadLineReadTime(userId) > time) {
            //付费用户除外
            return;
        }

        User user = userService.getUser(userId);
        long _7DaysAgoZeroTime = now.withMillisOfDay(0).minusDays(6).getMillis();
        if (user == null || user.getCreateTime() < _7DaysAgoZeroTime) {
            //非7日内新用户除外
            return;
        }

        if (readDataAdapter.getDayReadTimes(userId, time) < config.getInt("minReadSeconds", 1800)) {
            return;
        }

        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("ActivityCode", CODE);
        sqlQuery.and().leftBracket();
        sqlQuery.whereEquals("UserId", userId);
        if (clientInfo.getClientPlatform() == ClientPlatform.IPHONE) {
            sqlQuery.orEquals("DeviceId", clientInfo.getDeviceId());
        }
        sqlQuery.rightBracket();

        if (userActivityRecordService.count(sqlQuery) > 0) {
            return;
        }

        UserActivityRecord record = new UserActivityRecord();
        record.setUserId(userId);
        record.setDeviceId(clientInfo.getDeviceId());
        record.setActivityCode(CODE);
        record.setRelatedId("readTimes");
        record.setCreateTime(time);
        record.setUpdateTime(time);
        userActivityRecordService.add(record);

        long deadLineTime = time + config.getInt("deadlineDaysLimit", 3) * DateTimeConstants.MILLIS_PER_DAY;
        String msg = String.format("【新用户专享】你今日的阅读表现优秀，已成为蜗牛读书的深度用户，送你「1元购7天」的优惠作为奖励。截止%s有效，[点击此立享优惠](%s)",
                                   new DateTime(deadLineTime).toString("yyyy-MM-dd HH:mm"),
                                   config.get("url", "https://du.163.com/"));
        for (int retry = 0; retry < 3; retry++) {
            try {
                boolean success = yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), msg);
                if (success) {
                    break;
                }
            } catch (IOException e) {
                logger.error("error send yunxin message toUserId={}, msg={}, retry={}", userId, msg, retry, e);
            }
        }
    }
}
