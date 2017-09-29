package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.IapBindMapper;
import com.netease.snailreader.service.readtime.impl.entity.IapBind;

/**
 * @author hzbaizhichao
 */
@Service
public class IapBindService {

    @Autowired
    private IapBindMapper iapBindMapper;

    public List<IapBind> getByPageQuery(SqlPageQuery sqlPageQuery) {
        return iapBindMapper.getByPageQuery(sqlPageQuery);
    }

    public List<IapBind> getIapBinds(long userId) {
        return iapBindMapper.getIapBinds(userId);
    }

    public IapBind getIapBind(String transactionId) {
        return iapBindMapper.getIapBind(transactionId);
    }

    public void unbindUserId(String transactionId) {
        iapBindMapper.unbindUserId(transactionId);
    }

    public void bindUserId(String transactionId, long bindUserId, long expireTime) {
        iapBindMapper.bindUserId(transactionId, bindUserId, expireTime);
    }

    public void updateExpireTime(IapBind iapBind, long expireTime) {
        iapBindMapper.updateExpireTime(iapBind.getId(), expireTime);
    }
}
