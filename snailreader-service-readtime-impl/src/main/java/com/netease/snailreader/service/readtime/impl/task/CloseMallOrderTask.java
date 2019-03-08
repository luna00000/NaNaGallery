package com.netease.snailreader.service.readtime.impl.task;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.pay.alipay2.AlipayClose;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;
import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayClose;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;

/**
 * @author xuqiang
 * @since 2019-03-08
 */
@Component
public class CloseMallOrderTask {
    private static final Logger logger = LoggerFactory.getLogger("MALL");

    @Autowired
    private AlipayClose alipayClose;

    @Autowired
    private WeixinpayClose weixinpayClose;

    @Autowired
    private MallOrderService mallOrderService;

    @ScheduledTask
    @Scheduled(cron = "0 */10 * * * ?")
    public void close() {
        logger.info("start mall unpaid order close task");
        long time = System.currentTimeMillis();
        int count = 0;
        long anchor = 0;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereLessThanEquals("payExpireTime", time).andEquals("TradeStatus", TradeStatus.UNPAID)
                        .andGreaterThan("orderId", anchor).orderAsc("orderId");

            List<MallOrder> orders = mallOrderService.getMallOrders(sqlPageQuery);
            if (orders.isEmpty()) {
                break;
            }

            closeOrders(orders);
            count += orders.size();
            anchor = orders.get(orders.size() - 1).getOrderId();
        }
        logger.info("end mall unpaid order close task, need closed count: {}", count);
    }

    public void closeOrders(List<MallOrder> orders) {
        for (MallOrder order : orders) {
            long orderId = order.getOrderId();
            try {
                int result = closePlatformTrade(order);
                if (result != 0) {
                    if (result == -1) {
                        logger.error("close mallUnpaidOrder fail, orderId:{}", orderId);
                    }
                    return;
                }

                mallOrderService.updateMallOrderAsClosed(orderId);
            } catch (Exception ex) {
                logger.error("close mallOrder error, orderId:{}", orderId, ex);
            }
        }
    }

    private int closePlatformTrade(MallOrder order) throws IOException {
        PayMethod payMethod = order.getPayMethod();
        if (payMethod == null) {
            return 0;
        }

        if (payMethod.getPayPlatform() == PayPlatform.ALIPAY) {
            return alipayClose.closeTrade((IAlipayConfig) payMethod.getPayConfig(), order.getOrderNo()) ? 0 : -1;
        } else if (payMethod.getPayPlatform() == PayPlatform.WEIXINPAY) {
            return weixinpayClose.closeTrade((IWeixinpayConfig) payMethod.getPayConfig(), order.getOrderNo()) ? 0 : -1;
        }
        return 0;
    }
}
