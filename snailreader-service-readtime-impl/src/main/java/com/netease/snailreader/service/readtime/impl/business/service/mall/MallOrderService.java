package com.netease.snailreader.service.readtime.impl.business.service.mall;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallOrderMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallOrder;

/**
 * @author xuqiang
 * @since 2019-02-25
 */
@Service
public class MallOrderService {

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
        SqlQuery sqlQuery = new SqlQuery().whereEquals("orderId", orderId);
        return mallOrderMapper.selectOne(sqlQuery);
    }

    public void updateMallOrderAsPaid(MallOrder order) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("tradeStatus", "payTime")
                                             .whereEquals("orderId", order.getOrderId())
                                             .andEquals("tradeStatus", TradeStatus.UNPAID.getIntValue());
        int count = mallOrderMapper.update(sqlUpdate, order);
        if (count != 1) {
            throw new IllegalStateException(String.format("update mall order as paid error, orderId: %s, count: %d",
                                                          order.getOrderId(), count));
        }
    }

    // todo: tradeStatus fits more

    public void updateMallOrderAsDelivered(long orderId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("tradeStatus", TradeStatus.DELIVERED.getIntValue())
                                             .whereEquals("orderId", orderId)
                                             .andEquals("tradeStatus", TradeStatus.PAID.getIntValue());
        int count = mallOrderMapper.update(sqlUpdate, null);
        if (count != 1) {
            throw new IllegalStateException("update mall order as delivered error, order: " + orderId);
        }
    }

    public void updateMallOrderAsReceived(long orderId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("tradeStatus", TradeStatus.RECEIVED.getIntValue())
                                             .whereEquals("orderId", orderId)
                                             .andEquals("tradeStatus", TradeStatus.DELIVERED.getIntValue());
        int count = mallOrderMapper.update(sqlUpdate, null);
        if (count != 1) {
            throw new IllegalStateException("update mall order as received error, order: " + orderId);
        }
    }

    public void updateMallOrderAsCancelAudit(long orderId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("tradeStatus", TradeStatus.CANCEL_AUDIT.getIntValue())
                                             .whereEquals("orderId", orderId);
        mallOrderMapper.update(sqlUpdate, null);
    }
}
