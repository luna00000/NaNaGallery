package com.netease.snailreader.service.readtime.impl.business.support;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author baizhichao
 */
@Service
public class TransactionSupport {

    @Transactional(rollbackFor = Exception.class)
    public void doWithTransaction(Runnable runnable) {
        runnable.run();
    }
}
