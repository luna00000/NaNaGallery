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

    public List<String> getBindTransactionIds(long userId) {
        return iapBindMapper.getBindTransactionIds(userId);
    }

    public long getBindUserId(String transactionId) {
        Long bindUserId = iapBindMapper.getBindUserId(transactionId);
        return bindUserId == null ? 0 : bindUserId;
    }

    public void unbindUserId(String transactionId) {
        iapBindMapper.unbindUserId(transactionId);
    }

    public void bindUserId(String transactionId, long bindUserId) {
        iapBindMapper.bindUserId(transactionId, bindUserId);
    }
}
