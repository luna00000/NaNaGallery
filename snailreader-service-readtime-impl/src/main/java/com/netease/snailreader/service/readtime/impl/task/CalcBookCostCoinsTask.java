package com.netease.snailreader.service.readtime.impl.task;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * Created On 09/12 2017
 * 计算书籍的蜗牛壳价格
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class CalcBookCostCoinsTask {

    private static final Logger logger = LoggerFactory.getLogger(CalcBookCostCoinsTask.class);

    @Autowired
    private BookService bookService;

    /**
     * 人均阅读速度(字／分钟)，用来计算书籍定价
     */
    private static final double READ_SPEED = 500.0D;

    public void execute() {
        logger.info("start CalcBookCostCoinsTask");
        long anchor = 0;
        while (true) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("BookType", 0).andEquals("Status", 0);
            sqlQuery.andGreaterThan("BookId", anchor).orderAsc("BookId");

            List<Book> books = bookService.getBookByPageQuery(sqlQuery.pageQuery(1, 1000, false));

            if (books.isEmpty()) {
                break;
            }

            // do with books
            updateCostCoins(books);
            logger.info("updateCostCoins for {} books", books.size());

            if (books.size() < 1000) {
                break;
            }
            anchor = books.get(books.size() - 1).getBookId();
        }
        logger.info("end CalcBookCostCoinsTask");
    }

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.CalcBookCostCoinsTask.updateCostCoins",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "snailreader_protocol.edit.publish.book"))
    public void updateCostCoins(Message message) {
        String body = new String(message.getBody());

        if (logger.isDebugEnabled()) {
            logger.debug("handle message update book cost coins, message:{}", body);
        }

        long bookId = 0;
        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            bookId = rootNode.get("resourceId").asLong();
        } catch (Exception e) {
            logger.error("error handle message update book cost coins, message:{}", body, e);
        }
        if (bookId <= 0) {
            return;
        }

        updateCostCoins(bookService.getBooks(Collections.singleton(bookId)));
    }

    private void updateCostCoins(Collection<Book> books) {
        if (books.isEmpty()) {
            return;
        }

        Map<String, Integer> bookPrices = bookService.getBookPrices(books);

        for (Book book : books) {
            Integer price = bookPrices.get(book.getUuid());
            int costCoins = calcCostCoins(book.getWordCount(), price == null ? 0 : price);
            if ((costCoins > 0 && book.getCostCoins() == 0) || Math.abs(costCoins - book.getCostCoins()) >= 100) {
                bookService.updateBookCostCoins(book.getBookId(), costCoins);
            }
        }
    }

    private int calcCostCoins(int wordCount, int price) {
        price = (int) Math.ceil(price / 100.0D) * 100;
        int calcPrice = (int) Math.ceil((wordCount / READ_SPEED) * 2 / 60) * 100;
        return Math.max(price, calcPrice);
    }
}
