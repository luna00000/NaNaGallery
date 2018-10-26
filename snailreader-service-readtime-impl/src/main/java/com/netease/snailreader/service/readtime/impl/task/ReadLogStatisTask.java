package com.netease.snailreader.service.readtime.impl.task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.joda.time.DateTime;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractBookReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.AbstractReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.BookReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadLogService;
import com.netease.snailreader.service.readtime.impl.business.service.ReadLogStatisService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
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

        boolean sendShareReadMessage = false;//1.7.5版本上线后开启
        new StatisTask(CollectionUtil.createList(userId), new DateTime(time), sendShareReadMessage).run();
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
}
