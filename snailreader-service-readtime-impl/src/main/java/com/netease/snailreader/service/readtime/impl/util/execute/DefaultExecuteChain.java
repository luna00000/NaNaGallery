package com.netease.snailreader.service.readtime.impl.util.execute;

import java.util.ArrayList;
import java.util.List;

/**
 * @author baizhichao
 */
public class DefaultExecuteChain implements ExecuteChain {

    private List<Executor> executors = new ArrayList<>();

    public List<Executor> getExecutors() {
        return executors;
    }

    public DefaultExecuteChain addExecutor(Executor executor) {
        this.executors.add(executor);
        return this;
    }

    @Override
    public void doExecute() {
        List<ExecutorWithRollback> rollbacks = new ArrayList<ExecutorWithRollback>();
        try {
            for (Executor executor : executors) {
                if (executor instanceof ExecutorWithRollback) {
                    rollbacks.add(((ExecutorWithRollback) executor));
                }
                executor.execute();
            }
        } catch (Exception e) {
            rollback(rollbacks);
            throw e;
        }
    }

    private void rollback(List<ExecutorWithRollback> rollbacks) {
        for (ExecutorWithRollback rollback : rollbacks) {
            try {
                rollback.rollback();
            } catch (Exception ignore) {
            }
        }
    }

    public interface Executor {
        void execute();
    }

    public interface ExecutorWithRollback extends Executor {
        void rollback();
    }
}
