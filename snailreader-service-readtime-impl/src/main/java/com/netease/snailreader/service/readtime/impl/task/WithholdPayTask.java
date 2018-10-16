package com.netease.snailreader.service.readtime.impl.task;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdContractService;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;

/**
 * @author xuqiang
 * <p>
 * 支付宝 微信是自动续费任务
 */
@Component
public class WithholdPayTask {

    @Autowired
    private UserWithholdContractService userWithholdContractService;

    @Scheduled(cron = "0 0 */1 * * ?")
    public void execute() {
        SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 100)
                .whereEquals("status", PayContract.Status.VALID.getIntValue()).orderAsc("id");
        List<UserWithholdContract> validContracts = userWithholdContractService.getContracts(sqlPageQuery);
        // long totalCount = userWithholdContractService.count(sqlPageQuery.getSqlQuery());
        // userWithholdContractService.getAvailableContracts();
    }
}
