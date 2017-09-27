package com.netease.snailreader.service.readtime.impl.task;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.business.service.IapBindService;
import com.netease.snailreader.service.readtime.impl.business.service.ItunesService;
import com.netease.snailreader.service.readtime.impl.business.service.PaymentService;
import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.IapBind;
import com.netease.snailreader.service.readtime.impl.entity.Payment;

/**
 * 苹果iap自动续订轮询
 *
 * @author baizhichao
 */
@Component
public class AppleIapPollingTask {

    private static final Logger logger = LoggerFactory.getLogger(AppleIapPollingTask.class);

    @Autowired
    private IapBindService iapBindService;

    @Autowired
    private ItunesService itunesService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ReadTimeFacade readTimeFacade;

    //测试环境每分钟轮询
    @Scheduled(cron = "0 0/3 * * * ?")
    @ScheduledTask
    public void execute1() {
        if (!CommonConstants.CURRENT_ENV.isDevMode()) {
            return;
        }
        doExecute();
    }

    //正式环境每小时轮询
    @Scheduled(cron = "0 0 0/3 * * ?")
    @ScheduledTask
    public void execute2() {
        if (CommonConstants.CURRENT_ENV.isDevMode()) {
            return;
        }
        doExecute();
    }

    private void doExecute() {
        long anchor = 0L;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThan("Id", anchor).andEquals("Status", 0).orderAsc("Id");
            List<IapBind> iapBinds = iapBindService.getByPageQuery(sqlPageQuery);
            if (iapBinds.size() == 0) {
                break;
            }

            doPolling(iapBinds);

            if (iapBinds.size() < 1000) {
                break;
            }
            anchor = iapBinds.get(iapBinds.size() - 1).getId();
        }
    }

    private void doPolling(List<IapBind> iapBinds) {
        Set<String> transactionIds = new HashSet<>(iapBinds.size());
        for (IapBind iapBind : iapBinds) {
            transactionIds.add(iapBind.getTransactionId());
        }

        List<Payment> payments = paymentService.getPayments(PayPlatform.APPLE, transactionIds);
        if (payments.isEmpty()) {
            return;
        }

        for (Payment payment : payments) {
            for (int i = 0; i < 3; i++) {
                if (doPolling(payment)) {
                    break;
                }
            }
        }
    }

    private boolean doPolling(Payment payment) {
        try {
            String receipt = paymentService.getReceipt(payment);
            ItunesService.ReceiptInfo receiptInfo = itunesService.verifyReceipt(receipt, false);
            String clientPlatform = ClientPlatform.IPHONE.getStringValue();
            readTimeFacade.addIapTrades(0, receiptInfo, clientPlatform, null, null);
            return true;
        } catch (Exception e) {
            logger.error("polling iap error, paymentId:{}", payment.getId(), e);
        }
        return false;
    }
}
