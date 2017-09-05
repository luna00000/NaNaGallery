package com.netease.snailreader.service.readtime.impl.task;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;

import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.OrderRule;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Component
public class ReadLogStatisTask {
    private static final Logger logger = LoggerFactory.getLogger("READLOG");

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private ReadLogStatisService readLogStatisService;

    @Autowired
    private BookService bookService;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

    /**
     * 统计历史阅读记录
     */
    @Scheduled(cron = "0 30 0 * * ?")
    @ScheduledTask
    public void execute1() throws Exception {
        logger.info("start readlog statis history");

        DateTime endTime = DateUtil.getDayZeroTime(System.currentTimeMillis());
        DateTime fromTime = endTime.plusDays(-1);
        for (DateTime dateTime = fromTime; dateTime.isBefore(endTime); dateTime = dateTime.plusDays(1)) {
            statis(dateTime, false);
        }

        logger.info("end readlog statis history");
    }

    /**
     * 统计当天阅读记录
     */
    @Scheduled(cron = "0 0 * * * ?")
    @ScheduledTask
    public void execute2() throws Exception {
        logger.info("start readlog statis today");

        statis(new DateTime(), true);

        logger.info("end readlog statis today");
    }

    public void statis(final DateTime dateTime, boolean hourMode) throws Exception {
        long dayZeroTime = dateTime.withMillisOfDay(0).getMillis();
        long createTime = dayZeroTime;
        if (hourMode) {
            createTime = dateTime.plusHours(-3).getMillis();
            if (createTime < dayZeroTime) {
                createTime = dayZeroTime;
            }
        }

        long anchor = 0;
        final LinkedBlockingQueue<Object> blockingQueue = new LinkedBlockingQueue<Object>(10);
        for (int page = 1; ; page++) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            if (hourMode) {
                sqlPageQuery.whereGreaterThanEquals("CreateTime", createTime).andGreaterThan("UserId", anchor)
                            .order("UserId", OrderRule.ASC);
            } else {
                sqlPageQuery.whereGreaterThanEquals("CreateTime", createTime)
                            .andLessThan("CreateTime", createTime + DateUtils.MILLIS_PER_DAY)
                            .andGreaterThan("UserId", anchor).order("UserId", OrderRule.ASC);
            }
            List<Long> userIds = localReadLogService.getUserIdByPageQuery(sqlPageQuery);

            if (userIds.isEmpty()) {
                break;
            }

            blockingQueue.put(new Object());
            logger.info("statis readlog of date:{}, page:{}", dateTime.toString("yyyy-MM-dd"), page);

            executorService.execute(new FutureTask<Void>(new StatisTask(userIds, dayZeroTime), null) {
                @Override
                protected void done() {
                    try {
                        blockingQueue.take();
                    } catch (InterruptedException e) {
                        logger.error("", e);
                    }

                    if (blockingQueue.isEmpty()) {
                        logger.info("all task finished of date:{}", dateTime.toString("yyyy-MM-dd"));
                    }
                }
            });

            anchor = userIds.get(userIds.size() - 1);
        }
    }

    private class StatisTask implements Runnable {

        private List<Long> userIds;

        private long dayZeroTime;

        public StatisTask(List<Long> userIds, long dayZeroTime) {
            this.userIds = userIds;
            this.dayZeroTime = dayZeroTime;
        }

        @Override
        public void run() {
            for (int i = 0; i < 3; i++) {
                for (Iterator<Long> it = userIds.iterator(); it.hasNext(); ) {
                    if (statisReadLog(it.next())) {
                        it.remove();
                    }
                }
            }

            if (userIds.isEmpty()) {
                return;
            }

            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < userIds.size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(userIds.get(i));
            }
            logger.error("statis readlog error, userIds:{}", builder.toString());
        }

        private boolean statisReadLog(long userId) {
            try {
                addOrUpdateReadLog(userId);
                return true;
            } catch (Exception e) {
                logger.error("", e);
            }
            return false;
        }

        private void addOrUpdateReadLog(long userId) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("CreateTime", dayZeroTime)
                    .andLessThan("CreateTime", dayZeroTime + DateUtils.MILLIS_PER_DAY);
            List<ReadLogStatis> statises = localReadLogService.getStatises(sqlQuery);

            Set<Long> bookIds = new HashSet<Long>(statises.size());
            for (ReadLogStatis statis : statises) {
                bookIds.add(statis.getBookId());
            }
            Map<Long, Book> bookMap = bookService.getBookMap(bookIds);

            long time = System.currentTimeMillis();
            int dayTime = DateUtil.getIntDate(dayZeroTime);
            for (ReadLogStatis statis : statises) {
                statis.setUserId(userId);
                statis.setDayTime(dayTime);
                statis.setCreateTime(time);
                Book book = bookMap.get(statis.getBookId());
                statis.setProviderId(book == null ? 0 : book.getProviderId());
            }
            readLogStatisService.addStatis(statises);
        }
    }
}
