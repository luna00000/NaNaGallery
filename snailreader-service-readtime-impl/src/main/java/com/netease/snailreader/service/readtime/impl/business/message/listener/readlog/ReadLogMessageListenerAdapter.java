package com.netease.snailreader.service.readtime.impl.business.message.listener.readlog;

import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * @author baizhichao
 */
public class ReadLogMessageListenerAdapter implements ReadLogMessageListener {
    @Override
    public void onReadLogAdd(long userId, Set<Long> bookIds, JsonNode clientInfo, long time) {
        
    }

    @Override
    public void onWebReadLogAdd(long userId, Set<Long> bookIds, long time) {

    }
}
