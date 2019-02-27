package com.netease.snailreader.service.readtime.impl.business.message.listener.readlog;

import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * @author baizhichao
 */
public interface ReadLogMessageListener {

    void onReadLogAdd(long userId, Set<Long> bookIds, JsonNode clientInfo, long time);

    void onWebReadLogAdd(long userId, Set<Long> bookIds, long time);
}
