package com.netease.snailreader.service.readtime.impl.task;

import org.springframework.scheduling.annotation.Scheduled;

/**
 * @author baizhichao
 */
// @Component
public class Example {

    @Scheduled(cron = "* * * * * ?")
    public void execute() {
        System.out.println("hello");
    }
}
