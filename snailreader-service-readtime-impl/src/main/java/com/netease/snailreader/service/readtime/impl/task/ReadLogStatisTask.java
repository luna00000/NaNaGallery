package com.netease.snailreader.service.readtime.impl.task;

import java.util.List;
import java.util.Set;

import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractBookReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.BookReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;

/**
 * @author baizhichao
 */
@Component
public class ReadLogStatisTask extends AbstractReadLogStatisTask {
    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private ReadLogStatisService readLogStatisService;

    @Autowired
    private BookReadLogStatisService bookReadLogStatisService;

    @Override
    AbstractReadLogService getLocalReadLogService() {
        return localReadLogService;
    }

    @Override
    AbstractReadLogStatisService getReadLogStatisService() {
        return readLogStatisService;
    }

    @Override
    AbstractBookReadLogStatisService getBookReadLogStatisService() {
        return bookReadLogStatisService;
    }

    /**
     * 统计历史阅读记录
     */
    @Scheduled(cron = "0 15 0 * * ?")
    @ScheduledTask
    public void execute1() throws Exception {
        logger.info("start readlog statis history");

        DateTime toTime = new DateTime().withMillisOfDay(0);
        DateTime fromTime = toTime.plusDays(-1);
        statis(fromTime, toTime);

        logger.info("end readlog statis history");
    }

    /**
     * 统计当天阅读记录
     */
    @Scheduled(cron = "0 0 * * * ?")
    @ScheduledTask
    public void execute2() throws Exception {
        logger.info("start readlog statis today");

        DateTime dateTime = new DateTime();
        DateTime fromTime = dateTime.plusHours(-1);
        DateTime toTime = dateTime.plusDays(1).withMillisOfDay(0);
        statis(fromTime, toTime);

        logger.info("end readlog statis today");
    }

    /**
     * 统计历史阅读记录
     */
    @Scheduled(cron = "0 15 1 * * ?")
    @ScheduledTask
    public void executeBook1() throws Exception {
        logger.info("start book readlog statis history");

        DateTime toTime = new DateTime().withMillisOfDay(0);
        DateTime fromTime = toTime.plusDays(-1);
        statisBook(fromTime, toTime);

        logger.info("end book readlog statis history");
    }

    /**
     * 统计当天阅读记录
     */
    @Scheduled(cron = "0 30 * * * ?")
    @ScheduledTask
    public void executeBook2() throws Exception {
        logger.info("start book readlog statis today");

        DateTime dateTime = new DateTime();
        DateTime fromTime = dateTime.plusHours(-1);
        DateTime toTime = dateTime.plusDays(1).withMillisOfDay(0);
        statisBook(fromTime, toTime);

        logger.info("end book readlog statis today");
    }

    @Override
    public void onReadLogAdd(long userId, Set<Long> bookIds, JsonNode clientInfo, long time) {
        statisUserReadLog(userId, time);
        statisBookReadLog(bookIds, time);
    }

    public void statisUserReadLog(long userId, long time) {
        String key = keyMaker.make("statisUserReadLog", userId);
        if (!nkvService.getLock(key, DateConstants.SECONDS_PER_MINUTE)) {
            return;
        }

        boolean sendShareReadMessage = false;//1.7.5版本上线后开启
        new StatisTask(CollectionUtil.createList(userId), new DateTime(time), sendShareReadMessage).run();
    }

    public void statisBookReadLog(Set<Long> bookIds, long time) {
        List<Long> filteredBookIds = Lists.newLinkedList();
        for (Long bookId : bookIds) {
            String key = keyMaker.make("statisBookReadLog", bookId + "#" + DateUtil.getIntDate(time));
            if (nkvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
                filteredBookIds.add(bookId);
            }
        }

        if (!filteredBookIds.isEmpty()) {
            new BookStatisTask(filteredBookIds, new DateTime(time)).run();
        }
    }
}
