package com.netease.snailreader.service.readtime.impl.task;

import java.io.IOException;
import java.util.List;

import org.joda.time.DateTime;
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
import com.netease.snailreader.common.component.sql.OrderRule;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.service.readtime.impl.business.service.ReadTimeTradeService;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;

/**
 * @author baizhichao
 */
@Component
public class CloseReadTimeTradeTask {
    private static final Logger logger = LoggerFactory.getLogger("PAY");

    @Autowired
    private ReadTimeTradeService readTimeTradeService;

    @Autowired
    private AlipayClose alipayClose;

    @Autowired
    private WeixinpayClose weixinpayClose;

    @Scheduled(cron = "0 0 1 * * ?")
    @ScheduledTask
    public void execute() {
        logger.info("start readtime trade close task");

        DateTime dayZeroTime = new DateTime().withMillisOfDay(0);
        DateTime fromTime = dayZeroTime.plusDays(-8);
        DateTime toTime = dayZeroTime.plusDays(-1);

        long preTradeId = 0;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, 1000);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThanEquals("CreateTime", fromTime.getMillis())
                        .andLessThan("CreateTime", toTime.getMillis()).andEquals("TradeStatus", TradeStatus.UNPAID)
                        .andGreaterThan("TradeId", preTradeId).order("TradeId", OrderRule.ASC);

            List<ReadTimeTrade> trades = readTimeTradeService.getByPageQuery(sqlPageQuery);
            if (trades.isEmpty()) {
                break;
            }

            closeTrades(trades);
            preTradeId = trades.get(trades.size() - 1).getTradeId();
        }
        logger.info("end readtime trade close task");
    }

    private void closeTrades(List<ReadTimeTrade> trades) {
        for (ReadTimeTrade trade : trades) {
            closeTrade(trade);
        }
    }

    private void closeTrade(ReadTimeTrade trade) {
        try {
            int result = closeTransactionTrade(trade);
            if (result != 0) {
                if (result == -1) {
                    logger.error("close trade fail, tradeId:{}", trade.getTradeId());
                }
                return;
            }

            int count = readTimeTradeService.updateTradeAsClosed(trade.getTradeId());
            if (count != 1) {
                logger.error("close trade fail, tradeId:{}", trade.getTradeId());
            }
        } catch (Exception e) {
            logger.error("close trade error, tradeId:{}", trade.getTradeId(), e);
        }
    }

    private int closeTransactionTrade(ReadTimeTrade trade) throws IOException {
        PayMethod payMethod = trade.getPayMethod();
        if (payMethod == null) {
            return -2;
        }

        if (payMethod.getPayPlatform() == PayPlatform.ALIPAY) {
            return alipayClose.closeTrade((IAlipayConfig) payMethod.getPayConfig(), trade.getTradeNo()) ? 0 : -1;
        } else if (payMethod.getPayPlatform() == PayPlatform.WEIXINPAY) {
            return weixinpayClose.closeTrade((IWeixinpayConfig) payMethod.getPayConfig(), trade.getTradeNo()) ? 0 : -1;
        }
        return -2;
    }
}
