package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.CacheKeys;
import com.netease.snailreader.common.component.cache.annotation.MultiCache;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.message.SendMessages;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.adapter.ReadDataAdapter;
import com.netease.snailreader.service.readtime.impl.business.adapter.ShareReadAdapter;
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadProgressService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ResourceType;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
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
    private BookExchangeService bookExchangeService;

    @Autowired
    private ReadDataAdapter readDataAdapter;

    @Autowired
    private ReadProgressService readProgressService;

    @Autowired
    private ShareReadAdapter shareReadAdapter;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

    @SendMessages(value = { @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "action.add",
                                         body = "#thisObject.buildActionLogs(#userId, #readLogs, #clientInfo)"),
                            @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "readlog.add",
                                         body = "#thisObject.buildMessage(#userId, #readLogs, #clientInfo)") })
    public void addReadLog(long userId, List<ReadLog> readLogs, ClientInfo clientInfo) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        for (Iterator<ReadLog> it = readLogs.iterator(); it.hasNext(); ) {
            ReadLog readLog = it.next();
            if (!readLog.validate()) {
                logger.warn("invalidate readlog, userId:{}, readlog:{}", userId, JacksonUtil.toString(readLog));
                it.remove();
                continue;
            }
            //老版本没有提交有效阅读时长，使用阅读时长替代
            if (readLog.getEffectiveReadTimes() == null) {
                readLog.setEffectiveReadTimes(readLog.getReadTimes());
            }
        }

        //客户端可能重复上报，这个时候可能添加无效，insert ignore
        localReadLogService.addReadLog(userId, readLogs);
        if (!readLogs.isEmpty()) {
            executorService.execute(new ReadLogPostProcessor(userId, readLogs));
        }
    }

    private class ReadLogPostProcessor implements Runnable {

        private final long userId;

        private final List<ReadLog> readLogs;

        public ReadLogPostProcessor(long userId, List<ReadLog> readLogs) {
            this.userId = userId;
            this.readLogs = readLogs;
        }

        @Override
        public void run() {

            Set<Long> bookIds = new HashSet<>(readLogs.size());
            long time = System.currentTimeMillis();
            long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
            long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
            int addDayReadWords = 0;//今日阅读字数
            int addDayReadTimes = 0;//今日阅读时长
            int addDayExchangedReadTimes = 0;//今日兑换书籍阅读时长(不包括免费)
            int addDayFreeReadTimes = 0;//今日免费阅读时长
            for (ReadLog readLog : readLogs) {
                if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                    addDayReadWords += readLog.getReadWords();
                    addDayReadTimes += readLog.getReadTimes();
                    if (readDataAdapter.isFree(readLog)) {
                        addDayFreeReadTimes += readLog.getReadTimes();
                    } else {
                        bookIds.add(readLog.getBookId());
                    }
                }
            }

            if (!bookIds.isEmpty()) {
                Map<Long, BookExchangeRecord> recordMap = bookExchangeService.getRecordMap(userId, bookIds);
                for (ReadLog readLog : readLogs) {
                    BookExchangeRecord record = recordMap.get(readLog.getBookId());
                    if (record != null && readLog.getStartTime() >= record.getCreateTime()) {
                        addDayExchangedReadTimes += readLog.getReadTimes();
                    }
                }
            }

            shareReadAdapter.addReadLogs(userId, readLogs);

            if (addDayReadWords > 0) {
                readDataAdapter.removeDayReadWordsCache(userId, time);
            }
            if (addDayReadTimes > 0) {
                readDataAdapter.removeDayReadTimesCache(userId, time);
            }
            if (addDayExchangedReadTimes > 0) {
                readDataAdapter.removeDayExchangedReadTimesCache(userId, time);
            }
            if (addDayFreeReadTimes > 0) {
                readDataAdapter.removeDayFreeReadTimesCache(userId, time);
            }
        }
    }

    public Map<String, Object> buildMessage(long userId, List<ReadLog> readLogs, ClientInfo clientInfo) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        if (clientInfo != null) {
            map.put("clientInfo", clientInfo);
        }
        Set<Long> bookIds = new HashSet<>();
        for (ReadLog readLog : readLogs) {
            if (readLog.validate()) {
                bookIds.add(readLog.getBookId());
            }
        }
        map.put("bookIds", bookIds);
        map.put("time", System.currentTimeMillis());
        return map;
    }

    public List<ActionLog> buildActionLogs(long userId, Collection<ReadLog> readLogs, ClientInfo clientInfo) {
        if (readLogs.isEmpty()) {
            return null;
        }
        List<ActionLog> actionLogs = new ArrayList<>();
        Set<Long> bookIds = new HashSet<>();
        for (ReadLog readLog : readLogs) {
            bookIds.add(readLog.getBookId());
        }
        for (ReadLog readLog : readLogs) {
            if (readLog.getEffectiveReadTimes() == null || readLog.getEffectiveReadTimes() <= 0) {
                continue;
            }
            bookIds.add(readLog.getBookId());
            String bookId = String.valueOf(readLog.getBookId());
            ActionLog actionLog = ActionLog.newInstance(Action.READ, ResourceType.BOOK.getStringValue(), bookId);
            actionLog.setUserId(userId);
            actionLog.setActionDuration(readLog.getEffectiveReadTimes() * 1000); // 行为上报单位为毫秒
            actionLog.setActionTime(readLog.getStartTime());
            if (clientInfo != null) {
                actionLog.setClientPlatform(clientInfo.getClientPlatform().getStringValue());
                actionLog.setClientVersion(clientInfo.getClientVersion());
                actionLog.setChannelId(clientInfo.getChannelId());
            }
            // 阅读进度现在没有用，暂不上报
            actionLogs.add(actionLog);
        }

        if (actionLogs.isEmpty()) {
            return null;
        }
        return actionLogs;
    }

    @MultiCache(namespace = "'LastReadTime#' + #bookId",
                namespaceUseSpEL = true,
                expireSeconds = DateConstants.SECONDS_PER_MINUTE)
    public Map<Long, Long> getLastReadTime(long bookId, @CacheKeys Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        Set<Long> userIdSet = new HashSet<>(userIds);
        Map<Long, Long> result = localReadLogService.getLastReadLogTime(bookId, userIdSet);
        userIdSet.removeAll(result.keySet());
        result.putAll(readProgressService.getLastReadProgressTime(bookId, userIdSet));
        userIdSet.removeAll(result.keySet());
        for (Long userId : userIdSet) {
            result.put(userId, 0L);
        }
        return result;
    }
}
