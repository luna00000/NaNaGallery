package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.Collection;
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
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.message.SendMessages;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.facade.readlog.ReadLogPostProcessor;
import com.netease.snailreader.service.readtime.impl.business.service.WebLocalReadLogService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;

/**
 * @author baizhichao
 */
@Service
public class WebReadLogFacade {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private WebLocalReadLogService localReadLogService;

    @Autowired
    private List<ReadLogPostProcessor> readLogPostProcessors;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

    @SendMessages(value = { @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                         routingKey = "webReadlog.add",
                                         body = "#thisObject.buildMessage(#userId, #readLogs)") })
    public void addReadLog(final long userId, List<ReadLog> readLogs) {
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

        //客户端可能重复上报，这个时候可能添加无效
        removeRepeated(userId, readLogs);
        if (CollectionUtils.isEmpty(readLogs)) {
            return;
        }

        localReadLogService.addReadLog(userId, readLogs);

        final ImmutableList<ReadLog> immutableReadLogs = ImmutableList.copyOf(readLogs);//CME
        for (final ReadLogPostProcessor postProcessor : readLogPostProcessors) {
            if (postProcessor.isAsync()) {
                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        postProcessor.processWeb(userId, immutableReadLogs);
                    }
                });
            } else {
                postProcessor.processWeb(userId, immutableReadLogs);
            }
        }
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

    public Map<String, Object> buildMessage(long userId, List<ReadLog> readLogs) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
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
}
