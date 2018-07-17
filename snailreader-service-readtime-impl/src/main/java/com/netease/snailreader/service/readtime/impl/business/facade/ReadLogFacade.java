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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;
import com.netease.snailreader.common.component.cache.annotation.CacheKeys;
import com.netease.snailreader.common.component.cache.annotation.MultiCache;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.message.SendMessages;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.impl.business.facade.readlog.ReadLogPostProcessor;
import com.netease.snailreader.service.readtime.impl.business.facade.readlog.free.FreeTypeEvaluator;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadProgressService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.ResourceType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.free.FreeLocationStatis;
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
    private ReadProgressService readProgressService;

    @Autowired(required = false)
    private List<FreeTypeEvaluator> freeTypeEvaluators;

    @Autowired
    private List<ReadLogPostProcessor> readLogPostProcessors;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

    @SendMessages(value = { @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "action.add",
                                         body = "#thisObject.buildActionLogs(#userId, #readLogs, #clientInfo)"),
                            @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "readlog.add",
                                         body = "#thisObject.buildMessage(#userId, #readLogs, #clientInfo)"),
                            @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "freelog.add",
                                         body = "#thisObject.buildFreeLogs(#userId, #readLogs)") })
    public ReadLogResult addReadLog(final long userId, List<ReadLog> readLogs, final ClientInfo clientInfo) {
        ReadLogResult result = new ReadLogResult(readLogs.size() == 1);
        if (CollectionUtils.isEmpty(readLogs)) {
            return result;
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

        //客户端可能重复上报，这个时候可能添加无效
        removeRepeated(userId, readLogs);
        if (CollectionUtils.isEmpty(readLogs)) {
            return result;
        }

        if (freeTypeEvaluators != null) {
            for (FreeTypeEvaluator freeTypeEvaluator : freeTypeEvaluators) {
                freeTypeEvaluator.evaluate(userId, readLogs, clientInfo, result);
            }
        }

        localReadLogService.addReadLog(userId, readLogs);

        final ImmutableList<ReadLog> immutableReadLogs = ImmutableList.copyOf(readLogs);//CME
        for (final ReadLogPostProcessor postProcessor : readLogPostProcessors) {
            if (postProcessor.isAsync()) {
                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        postProcessor.process(userId, immutableReadLogs, clientInfo);
                    }
                });
            } else {
                postProcessor.process(userId, immutableReadLogs, clientInfo);
            }
        }
        return result;
    }

    /**
     * 去掉重复的ReadLog
     */
    private void removeRepeated(long userId, Collection<ReadLog> readLogs) {
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        Set<String> repeatedMd5s = localReadLogService.getExistsMd5s(userId, readLogs);
        for (Iterator<ReadLog> it = readLogs.iterator(); it.hasNext(); ) {
            ReadLog readLog = it.next();
            if (!repeatedMd5s.add(readLog.getMd5())) {
                it.remove();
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
    
    public List<FreeLocationStatis> buildFreeLogs(long userId, Collection<ReadLog> readLogs) {
        
        if(CollectionUtils.isEmpty(readLogs)) {
            return Collections.emptyList();
        }
        List<FreeLocationStatis> freeLogs = new ArrayList<FreeLocationStatis>();
        for(ReadLog readLog : readLogs) {
            if(readLog.getFreeLocationId() <= 0) {
                continue;
            }
            FreeLocationStatis freeLog = new FreeLocationStatis();
            freeLog.setEffectiveReadTimes(readLog.getEffectiveReadTimes());
            freeLog.setFreeLocationId(readLog.getFreeLocationId());
            freeLog.setReadTimes(readLog.getReadTimes());
            freeLog.setReadWords(readLog.getReadWords());
            freeLog.setUserId(userId);
            freeLog.setCreateTime(readLog.getCreateTime());
            freeLog.setDayTime(DateUtil.getIntDate(readLog.getCreateTime()));
            freeLogs.add(freeLog);
        }
        return freeLogs;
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
