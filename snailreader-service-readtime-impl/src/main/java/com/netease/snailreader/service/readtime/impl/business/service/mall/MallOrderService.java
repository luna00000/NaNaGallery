package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;
import com.netease.snailreader.common.component.message.SendMessage;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.PayMethod;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Service
public class MallOrderService {

    private static final Logger logger = LoggerFactory.getLogger("MALL");

    @Autowired
    private MallOrderMapper mallOrderMapper;

    public int insertOrder(MallOrder mallOrder) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(MallOrder.class, "orderId")
                                             .mappingLiteral("orderId", "seq");
        return mallOrderMapper.insertOne(sqlInsert, mallOrder);
    }

    public MallOrder getMallOrder(String orderNo) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("orderNo", orderNo);
        return mallOrderMapper.selectOne(sqlQuery);
    }

    public MallOrder getMallOrder(long orderId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("orderId", orderId).andEquals("status", 0);
        return mallOrderMapper.selectOne(sqlQuery);
    }

    public List<MallOrder> getMallOrders(SqlPageQuery sqlPageQuery) {
        return mallOrderMapper.partiallySelectList(sqlPageQuery);
    }

    public void updateTradeStatus(long orderId, TradeStatus targetStatus, Collection<TradeStatus> updatableStatus,
                                  boolean checkCount) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("tradeStatus", targetStatus).whereEquals("orderId", orderId)
                                             .andIn("tradeStatus", updatableStatus);
        int count = mallOrderMapper.update(sqlUpdate, null);
        if (checkCount && count != 1) {
            logger.error(
                    "update mall order tradeStatus error, orderId: {}, updatableStatus: {}, targetStatus: {}, updatedCount: {}",
                    orderId, updatableStatus.toString(), targetStatus, count);
            throw new IllegalStateException("update mall order tradeStatus error");
        }
    }

    public void updateTradeStatus(long orderId, TradeStatus targetStatus, TradeStatus sourceStatus,
                                  boolean checkCount) {
        updateTradeStatus(orderId, targetStatus, Collections.singleton(sourceStatus), checkCount);
    }

    public void updateOrderAsUnpaid(long orderId) {
        updateTradeStatus(orderId, TradeStatus.UNPAID, TradeStatus.CREATE, true);
    }

    public void updateOrderAsPaid(MallOrder mallOrder) {
        long orderId = mallOrder.getOrderId();
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("tradeStatus", "payTime", "payNo")
                                             .whereEquals("orderId", orderId)
                                             .andEquals("tradeStatus", TradeStatus.UNPAID.getIntValue());
        int count = mallOrderMapper.update(sqlUpdate, mallOrder);
        if (count != 1) {
            logger.error("update mall order tradeStatus as paid error, orderId: {}, updatedCount: {}", orderId, count);
            throw new IllegalStateException("update mall order tradeStatus paid error");
        }
    }

    public void updatePayMethod(long orderId, PayMethod payMethod) {
        MallOrder mallOrder = new MallOrder();
        mallOrder.setPayMethod(payMethod);
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("payMethod").whereEquals("orderId", orderId).andIsNull("payNo")
                                             .andEquals("payTime", 0);
        int count = mallOrderMapper.update(sqlUpdate, mallOrder);
        if (count != 1) {
            throw new IllegalStateException("update mallOrder payMethod error");
        }
    }

    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE, routingKey = "mall.order.delivered", body = "#orderId")
    public void updateOrderAsDelivered(long orderId) {
        List<TradeStatus> updatableStatuses = Lists
                .newArrayList(TradeStatus.PAID, TradeStatus.CANCEL_AUDIT, TradeStatus.CANCEL_REJECTED);
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("tradeStatus", "deliveredTime").whereEquals("orderId", orderId)
                                             .andIn("tradeStatus", updatableStatuses);
        MallOrder mallOrder = new MallOrder();
        mallOrder.setTradeStatus(TradeStatus.DELIVERED);
        mallOrder.setDeliveredTime(System.currentTimeMillis());
        int count = mallOrderMapper.update(sqlUpdate, mallOrder);
        if (count != 1) {
            logger.error("update mall order tradeStatus as delivered error, orderId: {}, updatedCount: {}", orderId,
                         count);
            throw new IllegalStateException("update mall order tradeStatus as delivered error");
        }
    }

    @SendMessage(exchange = CommonConfig.MQ.DEFAULT_EXCHANGE,
                 routingKey = "mall.order.received",
                 body = "#mallOrder.getOrderId()")
    public void updateMallOrderAsReceived(MallOrder mallOrder) {
        List<TradeStatus> updatableStatus = Lists.newArrayList(TradeStatus.DELIVERED);
        long orderId = mallOrder.getOrderId();
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("tradeStatus", "confirmTime").whereEquals("orderId", orderId)
                                             .andIn("tradeStatus", updatableStatus);
        int count = mallOrderMapper.update(sqlUpdate, mallOrder);
        if (count != 1) {
            logger.error("update mall order tradeStatus as received error, orderId: {},  updatedCount: {}", orderId,
                         count);
            throw new IllegalStateException("update mall order tradeStatus as received error");
        }
    }

    public void updateStatusWithReason(long orderId, String reason, TradeStatus targetStatus,
                                       List<TradeStatus> updatableStatus) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("tradeStatus", "cancelReason").whereEquals("orderId", orderId)
                                             .andIn("tradeStatus", updatableStatus);
        MallOrder mallOrder = new MallOrder();
        mallOrder.setTradeStatus(targetStatus);
        mallOrder.setCancelReason(reason);
        int count = mallOrderMapper.update(sqlUpdate, mallOrder);
        if (count != 1) {
            logger.error(
                    "update mall order tradeStatus error, orderId: {}, updatableStatus: {}, targetStatus: {}, updatedCount: {}",
                    orderId, updatableStatus.toString(), targetStatus, count);
            throw new IllegalStateException("update mall order tradeStatus error");
        }
    }

    public void updateOrderAsCancelAudit(long orderId, String reason) {
        List<TradeStatus> updatableStatus = Lists.newArrayList(TradeStatus.PAID, TradeStatus.CANCEL_AUDIT);
        updateStatusWithReason(orderId, reason, TradeStatus.CANCEL_AUDIT, updatableStatus);
    }

    public void updateOrderAsChannelCancel(long orderId, String reason) {
        List<TradeStatus> updatableStatus = Lists
                .newArrayList(TradeStatus.UNPAID, TradeStatus.PAID, TradeStatus.CANCEL_AUDIT,
                              TradeStatus.CHANNEL_CANCEL, TradeStatus.CANCEL_REJECTED);
        updateStatusWithReason(orderId, reason, TradeStatus.CHANNEL_CANCEL, updatableStatus);
    }

    public void updateOrderAsCanceled(long orderId, String reason) {
        List<TradeStatus> updatableStatus = Lists
                .newArrayList(TradeStatus.UNPAID, TradeStatus.PAID, TradeStatus.CANCEL_AUDIT, TradeStatus.CANCELED);
        updateStatusWithReason(orderId, reason, TradeStatus.CANCELED, updatableStatus);
    }

    public void updateOrderAsCancelRejected(long orderId, String reason) {
        List<TradeStatus> updatableStatus = Lists
                .newArrayList(TradeStatus.PAID, TradeStatus.CANCEL_AUDIT, TradeStatus.CANCEL_REJECTED);
        updateStatusWithReason(orderId, reason, TradeStatus.CANCEL_REJECTED, updatableStatus);
    }

    public void updateOrderAsClosed(long orderId) {
        List<TradeStatus> updatableStatus = Lists.newArrayList(TradeStatus.UNPAID);
        updateStatusWithReason(orderId, "系统定时关闭", TradeStatus.CLOSE, updatableStatus);
    }

    public int deleteOrder(long orderId) {
        List<TradeStatus> deletableStatus = Lists
                .newArrayList(TradeStatus.CREATE, TradeStatus.CLOSE, TradeStatus.CANCELED, TradeStatus.CHANNEL_CANCEL,
                              TradeStatus.RECEIVED);
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("status", 1).whereEquals("orderId", orderId)
                                             .andEquals("status", 0).andIn("tradeStatus", deletableStatus);
        return mallOrderMapper.update(sqlUpdate, null);
    }

    public int updateCreatedOrdersAsDeleted(Collection<Long> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            return 0;
        }
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("status", 1).whereIn("orderId", orderIds)
                                             .andEquals("status", 0).andEquals("tradeStatus", TradeStatus.CREATE);
        return mallOrderMapper.update(sqlUpdate, null);
    }
}
