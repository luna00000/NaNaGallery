package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.IapBindMapper;

/**
 * @author hzbaizhichao
 */
@Service
public class IapBindService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(IapBindService.class);

    private static final String NAMESPACE_BIND_USER = "bindUser";

    @Autowired
    private NkvService nkvService;

    @Autowired
    private IapBindMapper iapBindMapper;

    public long getBindUserId(String transactionId) {
        String key = keyMaker.make(NAMESPACE_BIND_USER, transactionId);
        Object obj = nkvService.get(key);
        if (obj instanceof Long) {
            return (long) obj;
        }

        Long bindUserId = iapBindMapper.getBindUserId(transactionId);
        bindUserId = bindUserId == null ? 0 : bindUserId;
        nkvService.set(key, bindUserId, DateConstants.SECONDS_FIVE_MINUTES);
        return bindUserId;
    }

    private void removeCache(String transactionId) {
        String key = keyMaker.make(NAMESPACE_BIND_USER, transactionId);
        for (int i = 0; i < 3; i++) {
            if (nkvService.remove(key)) {
                return;
            }
        }
    }

    public void unbindUserId(String transactionId) {
        iapBindMapper.unbindUserId(transactionId);
        removeCache(transactionId);
    }

    public void bindUserId(String transactionId, long bindUserId) {
        iapBindMapper.bindUserId(transactionId, bindUserId);
        removeCache(transactionId);
    }
}
