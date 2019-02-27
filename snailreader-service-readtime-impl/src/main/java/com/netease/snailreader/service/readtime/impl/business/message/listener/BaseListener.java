package com.netease.snailreader.service.readtime.impl.business.message.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;

import com.netease.snailreader.common.util.StringUtil;

/**
 * Created On 09/20 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
public abstract class BaseListener {
    protected static final Logger logger = LoggerFactory.getLogger("MQ");

    protected String getMessageBody(Message message) {
        String body = StringUtil.newString(message.getBody(), "UTF-8");
        if (logger.isDebugEnabled()) {
            logger.debug("received message:{}", message);
        }
        return body;
    }
}
