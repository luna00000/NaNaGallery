package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessage;
import com.netease.snailreader.service.readtime.impl.business.interceptor.message.SendMessages;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.ResourceType;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;
import com.netease.snailreader.service.statistics.api.constant.Action;
import com.netease.snailreader.service.statistics.api.entity.ActionLog;

/**
 * @author baizhichao
 */
@Service
public class ReadLogFacade {

    private static final Logger logger = LoggerFactory.getLogger(ReadLogFacade.class);

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Transactional(rollbackFor = Exception.class)

    @SendMessages(value = { @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "action.add",
                                         body = "@readLogFacade.buildActionLogs(#userId, #readLogs, #extraMap)"),
                            @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "readlog.add",
                                         body = "#extraMap") })
    public void addReadLog(final long userId, List<ReadLog> readLogs, Map<String, Object> extraMap) {
        extraMap.put("userId", userId);
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        long time = System.currentTimeMillis();
        int addDayReadWords = 0;
        int addDayReadTimes = 0;
        int addDayEffectiveReadTimes = 0;
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        for (Iterator<ReadLog> it = readLogs.iterator(); it.hasNext(); ) {
            ReadLog readLog = it.next();
            if (!readLog.validate()) {
                logger.warn("invalidate readlog, userId:{}, readlog:{}", userId, JacksonUtil.toString(readLog));
                it.remove();
                continue;
            }

            if (readLog.getEffectiveReadTimes() == null) {
                readLog.setEffectiveReadTimes(readLog.getReadTimes());
            }

            if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                addDayReadWords += readLog.getReadWords();
                addDayReadTimes += readLog.getReadTimes();
                addDayEffectiveReadTimes += readLog.getEffectiveReadTimes();
            }
        }

        try {
            readDataAdapter.addDayReadWords(userId, time, addDayReadWords);
            readDataAdapter.addUsedDayReadTimes(userId, time, addDayReadTimes);
            readDataAdapter.addDayEffectiveReadTimes(userId, time, addDayEffectiveReadTimes);
            localReadLogService.addReadLog(userId, readLogs);
        } catch (Exception e) {
            readDataAdapter.removeDayReadWordsCache(userId, time);
            readDataAdapter.removeUsedDayReadTimesCache(userId, time);
            readDataAdapter.removeDayEffectiveReadTimesCache(userId, time);
            throw e;
        }
    }

    public List<ActionLog> buildActionLogs(long userId, Collection<ReadLog> readLogs, Map<String, Object> extraMap) {
        if (readLogs.isEmpty()) {
            return null;
        }
        List<ActionLog> actionLogs = new ArrayList<>();
        for (ReadLog readLog : readLogs) {
            if (readLog.getEffectiveReadTimes() == null || readLog.getEffectiveReadTimes() <= 0) {
                continue;
            }
            String bookId = String.valueOf(readLog.getBookId());
            ActionLog actionLog = ActionLog.newInstance(Action.READ, ResourceType.BOOK.getStringValue(), bookId);
            actionLog.setUserId(userId);
            actionLog.setActionDuration(readLog.getEffectiveReadTimes());
            actionLog.setActionTime(readLog.getStartTime());
            actionLog.setClientPlatform((String) extraMap.get("clientInfo.clientPlatform"));
            actionLog.setClientVersion((String) extraMap.get("clientInfo.clientVersion"));
            actionLog.setChannelId((String) extraMap.get("clientInfo.channelId"));
            actionLogs.add(actionLog);
        }
        if (actionLogs.isEmpty()) {
            return null;
        }
        return actionLogs;
    }
}
