package com.netease.snailreader.service.readtime.impl.business.support;

import java.util.concurrent.Callable;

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

    @Transactional(rollbackFor = Exception.class)
    public <T> T doWithTransaction(Callable<T> callable) {
        try {
            return callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
