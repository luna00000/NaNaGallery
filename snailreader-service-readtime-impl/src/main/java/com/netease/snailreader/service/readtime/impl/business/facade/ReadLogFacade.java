package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
import com.netease.snailreader.service.readtime.impl.business.service.BookExchangeService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.ResourceType;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.util.execute.DefaultExecuteChain;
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

    @Transactional(rollbackFor = Exception.class)

    @SendMessages(value = { @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "action.add",
                                         body = "@readLogFacade.buildActionLogs(#userId, #readLogs, #extraMap)"),
                            @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "readlog.add",
                                         body = "#extraMap") })
    public void addReadLog(final long userId, final List<ReadLog> readLogs, Map<String, Object> extraMap) {
        extraMap.put("userId", userId);
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        Set<Long> bookIds = new HashSet<>(readLogs.size());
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
            bookIds.add(readLog.getBookId());
        }

        Map<Long, BookExchangeRecord> recordMap = bookExchangeService.getRecordMap(userId, bookIds);

        final long time = System.currentTimeMillis();
        long dayZeroTime = DateUtil.getDayZeroTime(time).getMillis();
        long dayEndTime = dayZeroTime + DateUtils.MILLIS_PER_DAY;
        int addDayReadWords = 0;
        int addDayReadTimes = 0;
        int addDayEffectiveReadTimes = 0;
        int addDayExchangedReadTimes = 0;
        for (ReadLog readLog : readLogs) {
            if (dayZeroTime <= readLog.getStartTime() && readLog.getStartTime() < dayEndTime) {
                addDayReadWords += readLog.getReadWords();
                addDayReadTimes += readLog.getReadTimes();
                addDayEffectiveReadTimes += readLog.getEffectiveReadTimes();

                BookExchangeRecord record = recordMap.get(readLog.getBookId());
                if (record != null && readLog.getStartTime() >= record.getCreateTime()) {
                    addDayExchangedReadTimes += readLog.getReadTimes();
                }
            }
        }

        final int finalAddDayReadWords = addDayReadWords;
        final int finalAddDayReadTimes = addDayReadTimes;
        final int finalAddDayEffectiveReadTimes = addDayEffectiveReadTimes;
        final int finalAddExchangedDayReadTimes = addDayExchangedReadTimes;
        DefaultExecuteChain chain = new DefaultExecuteChain();
        chain.addExecutor(new DefaultExecuteChain.ExecutorWithRollback() {
            @Override
            public void rollback() {
                readDataAdapter.removeDayReadWordsCache(userId, time);
            }

            @Override
            public void execute() {
                readDataAdapter.addDayReadWords(userId, time, finalAddDayReadWords);
            }
        }).addExecutor(new DefaultExecuteChain.ExecutorWithRollback() {
            @Override
            public void rollback() {
                readDataAdapter.removeUsedDayReadTimesCache(userId, time);
            }

            @Override
            public void execute() {
                readDataAdapter.addUsedDayReadTimes(userId, time, finalAddDayReadTimes);
            }
        }).addExecutor(new DefaultExecuteChain.ExecutorWithRollback() {
            @Override
            public void rollback() {
                readDataAdapter.removeDayEffectiveReadTimesCache(userId, time);
            }

            @Override
            public void execute() {
                readDataAdapter.addDayEffectiveReadTimes(userId, time, finalAddDayEffectiveReadTimes);
            }
        }).addExecutor(new DefaultExecuteChain.ExecutorWithRollback() {
            @Override
            public void rollback() {
                readDataAdapter.removeExchangedDayReadTimesCache(userId, time);
            }

            @Override
            public void execute() {
                readDataAdapter.addExchangedDayReadTimes(userId, time, finalAddExchangedDayReadTimes);
            }
        }).addExecutor(new DefaultExecuteChain.Executor() {
            @Override
            public void execute() {
                localReadLogService.addReadLog(userId, readLogs);
            }
        }).doExecute();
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
