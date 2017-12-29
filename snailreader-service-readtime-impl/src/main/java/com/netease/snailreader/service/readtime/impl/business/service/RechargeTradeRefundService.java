package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RechargeTradeRefundMapper;
import com.netease.snailreader.service.readtime.impl.entity.RechargeTradeRefund;

/**
 * @author baizhichao
 */
@Service
public class RechargeTradeRefundService {

    @Autowired
    private RechargeTradeRefundMapper rechargeTradeRefundMapper;

    public RechargeTradeRefund getRefund(long refundId) {
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("Id", refundId);
        return rechargeTradeRefundMapper.selectOne(sqlQuery);
    }

    /**
     * 不建议直接调用，因为有一些额外的工作需要完成<br>
     * 完整的过程参考 {@link com.netease.snailreader.service.readtime.impl.RechargeServiceImpl#confirmRefund(long, long, long)}
     */
    @Deprecated
    public void finishRefund(long refundId) {
        SqlUpdate sqlUpdate = new SqlUpdate();
        sqlUpdate.setLiteral("Status", 4).setLiteral("UpdateTime", System.currentTimeMillis())
                 .whereEquals("Id", refundId).andEquals("Status", 2);
        int count = rechargeTradeRefundMapper.update(sqlUpdate, null);
        if (count != 1) {
            throw new IllegalStateException("confirm refund error, refundId:" + refundId);
        }
    }
}
