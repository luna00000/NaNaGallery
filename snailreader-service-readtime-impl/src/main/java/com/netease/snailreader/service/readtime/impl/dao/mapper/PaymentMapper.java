package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.intercept.InterceptableComponent;
import com.netease.snailreader.common.component.intercept.merge.annotation.MergeCollection;
import com.netease.snailreader.common.component.intercept.prevalid.annotation.NotEmpty;
import com.netease.snailreader.common.component.intercept.split.annotation.SplitParam;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.Payment;

/**
 * @author baizhichao
 */
public interface PaymentMapper extends InterceptableComponent {

    int addPayment(Payment payment);

    int finishPayment(@Param("id") long id, @Param("remark") String remark);

    @MergeCollection
    List<Payment> getPayments(@Param("payPlatform") PayPlatform payPlatform,
                              @NotEmpty @SplitParam @Param("transactionIds") Collection<String> transactionIds);

    int countBySqlQuery(@Param("sqlQuery") SqlQuery sqlQuery);

    @MergeCollection
    List<String> retainExistUni(@Param("payPlatform") PayPlatform payPlatform,
                                @NotEmpty @SplitParam @Param("unis") Collection<String> unis);
}
