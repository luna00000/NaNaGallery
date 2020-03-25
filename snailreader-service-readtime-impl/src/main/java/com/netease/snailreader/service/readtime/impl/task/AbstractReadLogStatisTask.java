package com.netease.snailreader.service.readtime.impl.task;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ExecutorService;

import org.apache.commons.lang3.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.util.PropertyPlaceholderHelper;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.impl.business.message.listener.readlog.ReadLogMessageListener;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractBookReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.business.service.PropertiesService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.shareread.ShareReadRecordService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.shareread.ShareReadRecord;
import com.netease.snailreader.service.readtime.impl.util.BlockingExecutor;
import com.netease.snailreader.service.readtime.impl.util.BookUtil;

/**
 * @author baizhichao
 */
public abstract class AbstractReadLogStatisTask implements ReadLogMessageListener {
    protected static final Logger logger = LoggerFactory.getLogger("READLOG");

    protected final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    private final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper("${", "}");

    @Autowired
    @Qualifier("redisKvService")
    protected KvService kvService;

    @Autowired
    protected BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private PropertiesService propertiesService;

    @Autowired
    private ShareReadRecordService shareReadRecordService;

    @Autowired
    private YunXinService yunXinService;

    @Autowired
    @Qualifier("sharedExecutorService")
    protected ExecutorService executorService;

    abstract AbstractReadLogService getLocalReadLogService();

    abstract AbstractReadLogStatisService getReadLogStatisService();

    abstract AbstractBookReadLogStatisService getBookReadLogStatisService();

    protected void statis(DateTime fromTime, DateTime toTime) {
        for (DateTime dateTime = fromTime;
             dateTime.isBefore(toTime);
             dateTime = dateTime.plusDays(1).withMillisOfDay(0)) {
            statis(dateTime);
        }
    }

    protected void statis(final DateTime dateTime) {
        BlockingExecutor executor = new BlockingExecutor(2);
        executor.setExecutorService(executorService);
        executor.setListener(() -> logger.info("[{}] statis task finished!", dateTime.toString("yyyy-MM-dd HH:mm:ss")));

        long anchor = 0;
        long fromTime = dateTime.getMillis();
        long toTime = dateTime.plusDays(1).withMillisOfDay(0).getMillis();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThanEquals("CreateTime", fromTime).andLessThan("CreateTime", toTime)
                        .andGreaterThan("UserId", anchor).orderAsc("UserId");
            List<Long> userIds = getLocalReadLogService().getUserIdByPageQuery(sqlPageQuery);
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

    protected void statisBook(DateTime fromTime, DateTime toTime) {
        for (DateTime dateTime = fromTime;
             dateTime.isBefore(toTime);
             dateTime = dateTime.plusDays(1).withMillisOfDay(0)) {
            statisBook(dateTime);
        }
    }

    protected void statisBook(final DateTime dateTime) {
        BlockingExecutor executor = new BlockingExecutor(2);
        executor.setExecutorService(executorService);
        executor.setListener(
                () -> logger.info("[{}] statisBook task finished!", dateTime.toString("yyyy-MM-dd HH:mm:ss")));

        long anchor = 0;
        long fromTime = dateTime.getMillis();
        long toTime = dateTime.plusDays(1).withMillisOfDay(0).getMillis();
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThanEquals("CreateTime", fromTime).andLessThan("CreateTime", toTime)
                        .andGreaterThan("BookId", anchor).orderAsc("BookId");
            List<Long> bookIds = getLocalReadLogService().getBookIdByPageQuery(sqlPageQuery);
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

    @Override
    public void onReadLogAdd(long userId, Set<Long> bookIds, JsonNode clientInfo, long time) {

    }

    @Override
    public void onWebReadLogAdd(long userId, Set<Long> bookIds, long time) {

    }

    protected class StatisTask implements Runnable {

        private List<Long> userIds;

        private DateTime dateTime;

        private boolean sendShareReadMessage;

        public StatisTask(List<Long> userIds, DateTime dateTime) {
            this.userIds = userIds;
            this.dateTime = dateTime;
        }

        public StatisTask(List<Long> userIds, DateTime dateTime, boolean sendShareReadMessage) {
            this.userIds = userIds;
            this.dateTime = dateTime;
            this.sendShareReadMessage = sendShareReadMessage;
        }

        @Override
        public void run() {
            for (int i = 0; i < 3; i++) {
                userIds.removeIf(this::statisReadLog);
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
            List<ReadLogStatis> statises = getLocalReadLogService().getStatises(sqlQuery.copy());
            if (statises.isEmpty()) {
                return;
            }

            Set<Long> bookIds = new HashSet<Long>(statises.size());
            for (ReadLogStatis statis : statises) {
                bookIds.add(statis.getBookId());
            }
            Map<Long, Book> bookMap = bookService.getBookMap(bookIds);
            Map<Long, Integer> freeTimesMap = getLocalReadLogService().getFreeReadTimes(sqlQuery);

            long time = System.currentTimeMillis();
            int dayTime = DateUtil.getIntDate(fromTime);
            for (ReadLogStatis statis : statises) {
                statis.setUserId(userId);
                statis.setDayTime(dayTime);
                statis.setCreateTime(time);
                Book book = bookMap.get(statis.getBookId());
                statis.setProviderId(book == null ? 0 : book.getProviderId());
                statis.setCategoryId(book == null ? 0 : book.getCategoryId());
                Integer freeTimes = freeTimesMap.get(statis.getBookId());
                statis.setFreeReadTimes(freeTimes == null ? 0 : freeTimes);
            }
            getReadLogStatisService().addStatis(statises);

            if (sendShareReadMessage) {
                sendShareReadInviteMessage(userId, bookIds, bookMap);
            }
        }

        private void sendShareReadInviteMessage(long userId, Set<Long> bookIds, Map<Long, Book> bookMap) {
            boolean hasSend = propertiesService.getBoolean(userId, PropertyName.SEND_SHARE_READ_INVITE_MESSAGE, false);
            if (!hasSend) {
                String key = keyMaker.make("sendShareReadInviteMessageLock", userId);
                if (!kvService.getLock(key, DateConstants.SECONDS_PER_MINUTE)) {
                    return;
                }
                String config = propertiesService.get(PropertyName.SEND_SHARE_READ_INVITE_MESSAGE_CONFIG);
                JsonNode jsonNode = JacksonUtil.readTree(config);
                int minReadSeconds = jsonNode.get("minReadSeconds").asInt(3600);
                int recentDays = jsonNode.get("recentDays").asInt(10);
                int oldestDayTime = DateUtil.getIntDate(dateTime.minusDays(recentDays).withMillisOfDay(0).getMillis());
                List<ReadLogStatis> readLogStatis = getReadLogStatisService()
                        .getRecentBookStatis(bookIds, userId, minReadSeconds, oldestDayTime);
                Map<Long, ShareReadRecord> shareReadRecords = shareReadRecordService
                        .getEffectiveRecordMap(userId, bookIds);
                for (ReadLogStatis statis : readLogStatis) {
                    long bookId = statis.getBookId();
                    // 过滤正在共读的书籍
                    if (shareReadRecords.get(bookId) != null) {
                        continue;
                    }
                    Book book = bookMap.get(bookId);
                    // 过滤不参与共读的书籍
                    if (BookUtil.hasFeature(book, BookUtil.NO_SHARE_READ)) {
                        continue;
                    }
                    Properties properties = new Properties();
                    properties.setProperty("bookTitle", book.getTitle());
                    String pushMessage = jsonNode.get("pushMessage").asText();
                    pushMessage = helper.replacePlaceholders(pushMessage, properties);
                    properties.setProperty("bookId", String.valueOf(book.getBookId()));
                    String message = jsonNode.get("message").asText();
                    message = helper.replacePlaceholders(message, properties);
                    User user = userService.getUser(userId);
                    for (int i = 0; i < 3; i++) {
                        try {
                            yunXinService
                                    .sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), message, pushMessage);
                            propertiesService.set(userId, PropertyName.SEND_SHARE_READ_INVITE_MESSAGE, true);
                            logger.info("successfully send {} to {}", message, userId);
                            break;
                        } catch (IOException ignore) {
                        }
                    }
                    break;
                }
            }
        }
    }

    protected class BookStatisTask implements Runnable {

        private List<Long> bookIds;

        private DateTime dateTime;

        public BookStatisTask(List<Long> bookIds, DateTime dateTime) {
            this.bookIds = bookIds;
            this.dateTime = dateTime;
        }

        @Override
        public void run() {
            for (int i = 0; i < 3; i++) {
                bookIds.removeIf(this::statisReadLog);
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
            ReadLogStatis statis = getReadLogStatisService().getBookStatis(bookId, dayTime);
            if (statis == null) {
                return;
            }

            Book book = bookService.getBook(statis.getBookId());
            statis.setProviderId(book == null ? 0 : book.getProviderId());
            getBookReadLogStatisService().addOrUpdate(statis);
        }
    }
}
