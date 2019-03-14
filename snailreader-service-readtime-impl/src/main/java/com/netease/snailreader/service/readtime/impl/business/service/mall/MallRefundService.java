package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.RefundStatus;
import com.netease.snailreader.service.readtime.impl.constant.RefundType;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallRefundMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallRefund;

@Service
public class MallRefundService {

    @Autowired
    private MallRefundMapper mallRefundMapper;

    public void insert(MallRefund mallRefund) {
        SqlInsert sqlInsert = new SqlInsert()
                .mappingAllFields(MallRefund.class, "requestId", "createTime", "updateTime")
                .mappingLiteral("requestId", "seq").mappingLiteral("createTime", "unix_timestamp()*1000")
                .mappingLiteral("updateTime", "updateTime");
        mallRefundMapper.insertOne(sqlInsert, mallRefund);
    }

    public void update(MallRefund mallRefund) {
        SqlUpdate sqlupdate = new SqlUpdate()
                .setFields("trackingCompany", "trackingNum", "refundStatus", "applyId", "returnType", "returnAddress",
                           "denyReason").setLiteral("updateTime", "unix_timestamp()*1000")
                .whereEquals("requestId", mallRefund.getRequestId());
        mallRefundMapper.update(sqlupdate, mallRefund);
    }

    public MallRefund getMallRefund(long requestId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("requestId", requestId);
        return mallRefundMapper.selectOne(sqlQuery);
    }

    public MallRefund getMallRefund(String applyId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("applyId", applyId);
        return mallRefundMapper.selectOne(sqlQuery);
    }

    public List<MallRefund> selectListNoLimit(SqlQuery sqlQuery) {
        return mallRefundMapper.selectListNoLimit(sqlQuery);
    }

    public boolean notRefunded(long userId, String tradeNo) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("tradeNo", tradeNo)
                                          .andEquals("refundType", RefundType.ORDER_CANCEL)
                                          .andEquals("refundStatus", RefundStatus.SUCCESS);
        return mallRefundMapper.count(sqlQuery) == 0;
    }
}
