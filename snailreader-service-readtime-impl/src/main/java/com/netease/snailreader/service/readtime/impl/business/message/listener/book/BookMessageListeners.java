package com.netease.snailreader.service.readtime.impl.business.message.listener.book;

import java.util.List;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.message.listener.BaseListener;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.entity.Book;

/**
 * @author baizhichao
 */
@Service
public class BookMessageListeners extends BaseListener {

    @Autowired
    private BookService bookService;

    @Autowired(required = false)
    private List<BookMessageListener> listeners;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(value = "${project.name}.BookMessageListeners.onBookPublish",
                                                            durable = "true"),
                                             exchange = @Exchange(value = CommonConfig.MQ.DEFAULT_EXCHANGE,
                                                                  type = ExchangeTypes.TOPIC,
                                                                  durable = "true",
                                                                  ignoreDeclarationExceptions = "true"),
                                             key = "snailreader_protocol.edit.publish.book"))
    public void onBookPublish(Message message) {
        String body = getMessageBody(message);

        long bookId = 0;
        try {
            JsonNode rootNode = JacksonUtil.readTree(body);
            bookId = rootNode.get("resourceId").asLong();
        } catch (Exception e) {
            logger.error("error parse message:{}", message, e);
            return;
        }

        if (bookId <= 0) {
            return;
        }

        Book book = bookService.getBook(bookId);
        if (book == null) {
            return;
        }

        if (listeners != null) {
            for (BookMessageListener listener : listeners) {
                listener.onBookPublish(book);
            }
        }
    }
}
