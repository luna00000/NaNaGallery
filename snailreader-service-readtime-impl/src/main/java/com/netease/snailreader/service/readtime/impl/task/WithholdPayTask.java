package com.netease.snailreader.service.readtime.impl.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author xuqiang
 * <p>
 * 支付宝 微信是自动续费任务
 */
@Component
public class WithholdPayTask {

    @Scheduled(cron = "0 0 */1 * * ?")
    public void execute() {

    }
}
