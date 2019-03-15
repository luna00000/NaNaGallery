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
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderCancelResponse;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderDetailService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderPackageService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallOrderService;
import com.netease.snailreader.service.readtime.impl.business.service.mall.MallSkuService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanCancelStatus;
import com.netease.snailreader.service.readtime.impl.constant.YanXuanPackageStatus;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderDetail;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrderPackage;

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
    private MallOrderPackageService mallOrderPackageService;

    @Autowired
    private MallSkuService mallSkuService;

    @Autowired
    private YanXuanService yanXuanService;

    @Autowired
    private MallOrderFacade mallOrderFacade;

    /**
     * 两个小时内未付款自动关闭订单
     * 关闭订单的时间较payExpireTime延后一分钟，避免用户支付后订单被关闭
     */
    @ScheduledTask
    @Scheduled(cron = "0 */10 * * * ?")
    public void closeUnpaidOrders() {
        logger.info("start mall unpaid order close task");
        long time = System.currentTimeMillis() - Duration.ofMinutes(1).toMillis();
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

    /**
     * 发货30天后自动收货
     */
    @ScheduledTask
    @Scheduled(cron = "0 15 */6 * * ?")
    public void autoReceive() {
        logger.info("start order auto receive task");
        long time = System.currentTimeMillis() -
                    (CommonConfig.DEV_MODE ? Duration.ofDays(3).toMillis() : Duration.ofDays(30).toMillis());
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
     * 用户确认收货时严选时尚有package未发货，这种情况按30天后自动收货逻辑处理
     */
    @ScheduledTask
    @Scheduled(cron = "0 10 4 * * ?")
    public void autoReceivePackage() {
        logger.info("start order package auto receive task");
        long curTime = System.currentTimeMillis();
        long time = curTime - (CommonConfig.DEV_MODE ? Duration.ofDays(4).toMillis() : Duration.ofDays(31).toMillis());
        long minTime =
                curTime - (CommonConfig.DEV_MODE ? Duration.ofDays(9).toMillis() : Duration.ofDays(36).toMillis());
        long anchor = 0;
        while (true) {
            SqlQuery sqlQuery = new SqlQuery().whereLessThanEquals("expCreateTime", time)
                                              .andGreaterThan("expCreateTime", minTime)
                                              .andEquals("packageStatus", YanXuanPackageStatus.START_DELIVERY)
                                              .andGreaterThan("createTime", anchor).orderAsc("createTime");
            List<MallOrderPackage> mallOrderPackages = mallOrderPackageService
                    .partiallyGetPackages(sqlQuery.pageQuery(1, 500, false));
            if (mallOrderPackages.isEmpty()) {
                break;
            }
            for (MallOrderPackage orderPackage : mallOrderPackages) {
                BaseYanXuanResponse response;
                try {
                    response = yanXuanService
                            .confirmReceived(String.valueOf(orderPackage.getOrderId()), orderPackage.getPackageId());
                    if (response.isSuccess()) {
                        orderPackage.setPackageStatus(YanXuanPackageStatus.WAITING_COMMENT.getStringValue());
                        orderPackage.setConfirmTime(System.currentTimeMillis());
                        mallOrderPackageService.updatePackageAsConfirmed(orderPackage);
                    }
                    TimeUnit.SECONDS.sleep(1);
                } catch (Exception ex) {
                    logger.error("auto receive order package fail", ex);
                }
            }
            anchor = mallOrderPackages.get(mallOrderPackages.size() - 1).getCreateTime();
        }
        logger.info("end order package auto receive task");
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
