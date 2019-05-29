package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserDeviceMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserDevice;

@Service
public class UserDeviceService {

    @Autowired
    private UserDeviceMapper userDeviceMapper;

    public UserDevice getLatestDevice(long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("UserId", userId).orderDesc("LastTime");
        return userDeviceMapper.partiallySelectOne(sqlQuery);
    }
}
