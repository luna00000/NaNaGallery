package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.RechargePayment;

/**
 * @author baizhichao
 */
public interface RechargePaymentMapper {

    int addPayment(RechargePayment payment);

    int finishPayment(@Param("id") long id, @Param("remark") String remark);

    List<RechargePayment> getPayments(@Param("payPlatform") PayPlatform payPlatform,
                                      @Param("transactionIds") Collection<String> transactionIds);

    int countBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);
}
