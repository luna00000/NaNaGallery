package com.netease.snailreader.service.readtime.impl.task;

import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netease.snailreader.common.component.pay.alipay2.AlipayClose;
import com.netease.snailreader.common.component.pay.alipay2.IAlipayConfig;
import com.netease.snailreader.common.component.pay.weixin.IWeixinpayConfig;
import com.netease.snailreader.common.component.pay.weixin.WeixinpayClose;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.service.readtime.api.YanXuanService;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallSkuService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanCancelStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;

/**
 * @author xuqiang
 * @since 2019-03-08
 */
@Component
public class MallOrderTask {
    private static final Logger logger = LoggerFactory.getLogger("MALL");

    @Autowired
    private AlipayClose alipayClose;

    @Autowired
    private WeixinpayClose weixinpayClose;

    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private MallOrderDetailService mallOrderDetailService;

    @Autowired
    private MallSkuService mallSkuService;

    @Autowired
    private YanXuanService yanXuanService;

    @Autowired
    private MallOrderFacade mallOrderFacade;

    /**
     * 两个小时内未付款自动关闭订单
     */
    @ScheduledTask
    @Scheduled(cron = "0 */10 * * * ?")
    public void closeUnpaidOrders() {
        logger.info("start mall unpaid order close task");
        long time = System.currentTimeMillis();
        int count = 0;
        long anchor = 0;
        while (true) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.columns("orderId", "orderNo", "payMethod", "userId", "payExpireTime", "tradeStatus")
                    .whereLessThanEquals("payExpireTime", time)
                    .andEquals("tradeStatus", TradeStatus.UNPAID)
                    .andGreaterThan("orderId", anchor).orderAsc("orderId");

            List<MallOrder> orders = mallOrderService.getMallOrders(sqlQuery.pageQuery(1, 1000, false));
            if (orders.isEmpty()) {
                break;
            }

            closeOrders(orders);
            count += orders.size();
            anchor = orders.get(orders.size() - 1).getOrderId();
        }
        logger.info("end mall unpaid order close task, count: {}", count);
    }

    /**
     * 发货30天后自动收货
     */
    @ScheduledTask
    @Scheduled(cron = "0 15 */6 * * ?")
    public void autoReceive() {
        logger.info("start order auto receive task");
        long time = System.currentTimeMillis() - (CommonConfig.DEV_MODE ? Duration.ofDays(3).toMillis()
                                                                        : Duration.ofDays(30).toMillis());
        int count = 0;
        long anchor = 0;
        while (true) {
            SqlQuery sqlQuery = new SqlQuery().columns("orderId", "userId", "tradeStatus", "deliveredTime")
                                              .whereLessThanEquals("deliveredTime", time)
                                              .andEquals("tradeStatus", TradeStatus.DELIVERED)
                                              .andGreaterThan("orderId", anchor).orderAsc("orderId");
            List<MallOrder> orders = mallOrderService.getMallOrders(sqlQuery.pageQuery(1, 1000, false));
            if (orders.isEmpty()) {
                break;
            }
            for (MallOrder order : orders) {
                try {
                    mallOrderFacade.confirmOrder(order.getOrderId());
                    TimeUnit.SECONDS.sleep(1);
                } catch (Exception ex) {
                    logger.error("auto receive order fail, orderId: {}", order.getOrderId());
                }
            }
            count += orders.size();
            anchor = orders.get(orders.size() - 1).getOrderId();
        }
        logger.info("end order auto receive task, count: {}", count);
    }

    /**
     * 取消CREATED状态的订单，释放严选库存，这里不能操作内部库存
     */
    @ScheduledTask
    @Scheduled(cron = "0 35 */6 * * ?")
    public void freeCreatedOrders() {
        logger.info("start free created mall order");
        long anchor = 0;
        int count = 0;
        int freeCount = 0;
        while (true) {
            SqlQuery sqlQuery = new SqlQuery().columns("orderId", "userId", "tradeStatus", "status")
                                              .whereEquals("tradeStatus", TradeStatus.CREATE).andEquals("status", 0)
                                              .andGreaterThan("orderId", anchor).orderAsc("orderId");
            List<MallOrder> orders = mallOrderService.getMallOrders(sqlQuery.pageQuery(1, 500, false));
            if (orders.isEmpty()) {
                break;
            }
            Set<Long> deletableOrderIds = new HashSet<>();
            for (MallOrder order : orders) {
                try {
                    YanXuanOrderCancelResponse response = yanXuanService.cancelOrder(order.getOrderIdInString());
                    if (response.getCode() == 20108 || (response.isSuccess() &&
                                                        response.getParsedResult().getCancelStatus() ==
                                                        YanXuanCancelStatus.ALLOWED.getIntValue())) {
                        deletableOrderIds.add(order.getOrderId());
                    }
                    TimeUnit.SECONDS.sleep(1);
                } catch (Exception ex) {
                    logger.error("free created order fail", ex);
                }
            }
            int updatedCount = mallOrderService.updateCreatedOrdersAsDeleted(deletableOrderIds);
            anchor = orders.get(orders.size() - 1).getOrderId();
            count += orders.size();
            freeCount += updatedCount;
        }
        logger.info("end free created mall order, need free count: {}, freed count: {}", count, freeCount);
    }

    private void closeOrders(List<MallOrder> orders) {
        for (MallOrder order : orders) {
            long orderId = order.getOrderId();
            try {
                int result = closePlatformTrade(order);
                if (result != 0) {
                    if (result == -1) {
                        logger.error("close mallUnpaidOrder fail, orderId: {}", orderId);
                    }
                    continue;
                }

                try {
                    YanXuanOrderCancelResponse response = yanXuanService.cancelOrder(order.getOrderIdInString());
                    // 20108: 订单不存在
                    if (response.getCode() == 20108 || (response.isSuccess() &&
                                                        response.getParsedResult().getCancelStatus() ==
                                                        YanXuanCancelStatus.ALLOWED.getIntValue())) {
                        List<MallOrderDetail> mallOrderDetails = mallOrderDetailService
                                .getMallOrderDetails(order.getUserId(), orderId);
                        for (MallOrderDetail orderDetail : mallOrderDetails) {
                            mallSkuService.incInventory(orderDetail.getSkuId(), orderDetail.getBuyCount());
                        }
                        mallOrderService.updateMallOrderAsClosed(orderId);
                    }
                    //避免超过严选API次数限制
                    TimeUnit.SECONDS.sleep(1);
                } catch (Exception ex) {
                    logger.error("close yanXuan order error", ex);
                }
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
