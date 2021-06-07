package com.netease.snailreader.service.readtime.impl.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author baizhichao
 */
public class BlockingExecutor {

    private int concurrentCount = 1;

    private final LinkedBlockingQueue<Object> blocks;

    private ExecutorService executorService;

    private Listener listener;

    private final AtomicInteger runningCount = new AtomicInteger(0);

    public BlockingExecutor(int concurrentCount) {
        if (concurrentCount <= 0) {
            throw new IllegalArgumentException("concurrentCount should greater than 0");
        }
        this.concurrentCount = concurrentCount;
        this.blocks = new LinkedBlockingQueue<Object>(concurrentCount);
    }

    public ExecutorService getExecutorService() {
        if (this.executorService == null) {
            this.executorService = Executors.newFixedThreadPool(this.concurrentCount);
        }
        return executorService;
    }

    public void setExecutorService(ExecutorService executorService) {
        this.executorService = executorService;
    }

    public Listener getListener() {
        return listener;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void onFinish() {
        if (this.listener != null) {
            this.listener.finish();
        }
    }

    public void execute(Runnable task) {
        runningCount.incrementAndGet();
        try {
            blocks.put(new Object());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        executorService.execute(new FutureTask<Void>(task, null) {
            @Override
            protected void done() {
                try {
                    blocks.take();
                } catch (InterruptedException ignored) {
                }

                if (runningCount.decrementAndGet() == 0) {
                    onFinish();
                }
            }
        });
    }

    public void execute(Iterable<Runnable> iterable) {
        boolean empty = true;
        for (Runnable task : iterable) {
            empty = false;
            execute(task);
        }

        if (empty) {
            onFinish();
        }
    }

    public static interface Listener {
        void finish();
    }
}
