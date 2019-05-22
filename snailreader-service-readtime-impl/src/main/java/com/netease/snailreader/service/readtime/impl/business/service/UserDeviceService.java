package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserDeviceMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserDevice;

@Service
public class UserDeviceService {

    @Autowired
    private UserDeviceMapper userDeviceMapper;

    public Map<Long, ClientPlatform> getLatestClientPlatformMap(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        SqlQuery sqlQuery = new SqlQuery().columns("UserId", "ClientPlatform", "max(LastTime) as LastTime")
                                          .whereIn("UserId", userIds, true).groupBy("UserId");
        List<UserDevice> userDevices = userDeviceMapper.partiallySelectListNoLimit(sqlQuery);
        return userDevices.stream().collect(Collectors.toMap(UserDevice::getUserId, UserDevice::getClientPlatform));
    }
}
