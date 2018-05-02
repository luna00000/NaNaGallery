package com.netease.snailreader.service.readtime.impl.task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;

import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.service.BookReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;
import com.netease.snailreader.service.readtime.impl.util.BlockingExecutor;

/**
 * @author baizhichao
 */
@Component
public class ReadLogStatisTask {
    private static final Logger logger = LoggerFactory.getLogger("READLOG");

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadLogStatisTask.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private LocalReadLogService localReadLogService;

    @Autowired
    private ReadLogStatisService readLogStatisService;

    @Autowired
    private BookReadLogStatisService bookReadLogStatisService;

    @Autowired
    private BookService bookService;

    @Autowired
    @Qualifier("sharedExecutorService")
    private ExecutorService executorService;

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

    private void statis(DateTime fromTime, DateTime toTime) throws Exception {
        for (DateTime dateTime = fromTime;
             dateTime.isBefore(toTime);
             dateTime = dateTime.plusDays(1).withMillisOfDay(0)) {
            statis(dateTime);
        }
    }

    private void statis(final DateTime dateTime) throws Exception {
        BlockingExecutor executor = new BlockingExecutor(5);
        executor.setExecutorService(executorService);
        executor.setListener(new BlockingExecutor.Listener() {
            @Override
            public void finish() {
                logger.info("[{}] statis task finished!", dateTime.toString("yyyy-MM-dd HH:mm:ss"));
            }
        });

        long anchor = 0;
        long fromTime = dateTime.getMillis();
        long toTime = dateTime.plusDays(1).withMillisOfDay(0).getMillis();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThanEquals("CreateTime", fromTime).andLessThan("CreateTime", toTime)
                        .andGreaterThan("UserId", anchor).orderAsc("UserId");
            List<Long> userIds = localReadLogService.getUserIdByPageQuery(sqlPageQuery);
            if (userIds.isEmpty()) {
                break;
            }

            executor.execute(new StatisTask(userIds, dateTime));

            if (userIds.size() < 1000) {
                break;
            }
            anchor = userIds.get(userIds.size() - 1);
        }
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

    private void statisBook(DateTime fromTime, DateTime toTime) {
        for (DateTime dateTime = fromTime;
             dateTime.isBefore(toTime);
             dateTime = dateTime.plusDays(1).withMillisOfDay(0)) {
            statisBook(dateTime);
        }
    }

    private void statisBook(final DateTime dateTime) {
        BlockingExecutor executor = new BlockingExecutor(5);
        executor.setExecutorService(executorService);
        executor.setListener(new BlockingExecutor.Listener() {
            @Override
            public void finish() {
                logger.info("[{}] statisBook task finished!", dateTime.toString("yyyy-MM-dd HH:mm:ss"));
            }
        });

        long anchor = 0;
        long fromTime = dateTime.getMillis();
        long toTime = dateTime.plusDays(1).withMillisOfDay(0).getMillis();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThanEquals("CreateTime", fromTime).andLessThan("CreateTime", toTime)
                        .andGreaterThan("BookId", anchor).orderAsc("BookId");
            List<Long> bookIds = localReadLogService.getBookIdByPageQuery(sqlPageQuery);
            if (bookIds.isEmpty()) {
                break;
            }

            executor.execute(new BookStatisTask(bookIds, dateTime));

            if (bookIds.size() < 1000) {
                break;
            }
            anchor = bookIds.get(bookIds.size() - 1);
        }
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.ReadLogStatisTask.statisUserReadLog",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "readlog.add"))
    public void statisUserReadLog(Message message) {
        String body = new String(message.getBody());

        if (logger.isDebugEnabled()) {
            logger.debug("handler message statis user readlog, message:{}", body);
        }

        long userId = 0;
        long time = System.currentTimeMillis();
        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            if (rootNode.has("userId")) {
                userId = rootNode.get("userId").asLong();
            }
            if (rootNode.has("time")) {
                time = rootNode.get("time").asLong();
            }
        } catch (Exception e) {
            logger.error("error handler statis user readlog, messege:{}", body, e);
            return;
        }

        if (userId <= 0) {
            return;
        }

        String key = keyMaker.make("statisUserReadLog", userId);
        if (!nkvService.getLock(key, DateConstants.SECONDS_PER_MINUTE)) {
            return;
        }

        new StatisTask(CollectionUtil.createList(userId), new DateTime(time)).run();
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.ReadLogStatisTask.statisBookReadLog",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "readlog.add"))
    public void statisBookReadLog(Message message) {
        String body = new String(message.getBody());

        if (logger.isDebugEnabled()) {
            logger.debug("handler message statis book readlog, message:{}", body);
        }

        Set<Long> bookIds = new HashSet<>();
        long time = System.currentTimeMillis();
        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            if (rootNode.has("bookIds")) {
                bookIds.addAll(Arrays.asList(JacksonUtil.treeToValue(rootNode.get("bookIds"), Long[].class)));
            }
            if (rootNode.has("time")) {
                time = rootNode.get("time").asLong();
            }
        } catch (Exception e) {
            logger.error("error handler statis book readlog, messege:{}", body, e);
            return;
        }

        if (bookIds.isEmpty()) {
            return;
        }

        for (Iterator<Long> it = bookIds.iterator(); it.hasNext(); ) {
            Long bookId = it.next();
            String key = keyMaker.make("statisBookReadLog", bookId + "#" + DateUtil.getIntDate(time));
            if (!nkvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
                it.remove();
            }
        }

        if (!bookIds.isEmpty()) {
            new BookStatisTask(new ArrayList<>(bookIds), new DateTime(time)).run();
        }
    }

    private class StatisTask implements Runnable {

        private List<Long> userIds;

        private DateTime dateTime;

        public StatisTask(List<Long> userIds, DateTime dateTime) {
            this.userIds = userIds;
            this.dateTime = dateTime;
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
            logger.error("statis readlog error, userIds:{}, dateTime:{}", builder.toString(),
                         dateTime.toString("yyyy-MM-dd HH:mm:ss"));
        }

        private boolean statisReadLog(long userId) {
            try {
                addOrUpdateReadLog(userId);
                return true;
            } catch (Exception e) {
                logger.error("statis readlog error, userId:{}, dateTime:{}", userId,
                             dateTime.toString("yyyy-MM-dd HH:mm:ss"), e);
            }
            return false;
        }

        private void addOrUpdateReadLog(long userId) {
            long fromTime = dateTime.withMillisOfDay(0).getMillis();
            long toTime = fromTime + DateUtils.MILLIS_PER_DAY;

            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("UserId", userId).andGreaterThanEquals("CreateTime", fromTime)
                    .andLessThan("CreateTime", toTime);
            List<ReadLogStatis> statises = localReadLogService.getStatises(sqlQuery);
            if (statises.isEmpty()) {
                return;
            }

            Set<Long> bookIds = new HashSet<Long>(statises.size());
            for (ReadLogStatis statis : statises) {
                bookIds.add(statis.getBookId());
            }
            Map<Long, Book> bookMap = bookService.getBookMap(bookIds);

            long time = System.currentTimeMillis();
            int dayTime = DateUtil.getIntDate(fromTime);
            for (ReadLogStatis statis : statises) {
                statis.setUserId(userId);
                statis.setDayTime(dayTime);
                statis.setCreateTime(time);
                Book book = bookMap.get(statis.getBookId());
                statis.setProviderId(book == null ? 0 : book.getProviderId());
                statis.setCategoryId(book == null ? 0 : book.getCategoryId());
            }
            readLogStatisService.addStatis(statises);
        }
    }

    private class BookStatisTask implements Runnable {

        private List<Long> bookIds;

        private DateTime dateTime;

        public BookStatisTask(List<Long> bookIds, DateTime dateTime) {
            this.bookIds = bookIds;
            this.dateTime = dateTime;
        }

        @Override
        public void run() {
            for (int i = 0; i < 3; i++) {
                for (Iterator<Long> it = bookIds.iterator(); it.hasNext(); ) {
                    if (statisReadLog(it.next())) {
                        it.remove();
                    }
                }
            }

            if (bookIds.isEmpty()) {
                return;
            }

            logger.error("statis readlog error, bookIds:{}, dateTime:{}", bookIds,
                         dateTime.toString("yyyy-MM-dd HH:mm:ss"));
        }

        private boolean statisReadLog(long bookId) {
            try {
                addOrUpdateReadLog(bookId);
                return true;
            } catch (Exception e) {
                logger.error("statis readlog error, bookId:{}, dateTime:{}", bookId,
                             dateTime.toString("yyyy-MM-dd HH:mm:ss"), e);
            }
            return false;
        }

        private void addOrUpdateReadLog(long bookId) {
            int dayTime = DateUtil.getIntDate(dateTime.getMillis());
            ReadLogStatis statis = readLogStatisService.getBookStatis(bookId, dayTime);
            if (statis == null) {
                return;
            }

            Book book = bookService.getBook(statis.getBookId());
            statis.setProviderId(book == null ? 0 : book.getProviderId());
            bookReadLogStatisService.addOrUpdate(statis);
        }
    }
}
