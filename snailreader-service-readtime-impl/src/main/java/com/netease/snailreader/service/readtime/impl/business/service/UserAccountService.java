package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.UserAccountMapper;

/**
 * @author hzbaizhichao
 */
@Service
public class UserAccountService {

    @Autowired
    private UserAccountMapper userAccountMapper;

    public long getDeviceUserId(String deviceId) {
        Long userId = userAccountMapper.getDeviceUserId(deviceId);
        return userId == null ? 0 : userId;
    }
}
