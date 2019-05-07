package com.netease.snailreader.service.readtime.impl.business.message.listener.user;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * @author baizhichao
 */
public class UserMessageListenerAdapter implements UserMessageListener {
    @Override
    public void onUserLogin(long userId, long loginAccountId, long time, JsonNode clientInfo) {

    }

    @Override
    public void onUserAdd(long userId) {

    }
}
