package com.netease.snailreader.service.readtime.impl.business.message.listener.user;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * @author baizhichao
 */
public interface UserMessageListener {

    void onUserLogin(long userId, long loginAccountId, long time, JsonNode clientInfo);

    void onUserAdd(long userId);
}
