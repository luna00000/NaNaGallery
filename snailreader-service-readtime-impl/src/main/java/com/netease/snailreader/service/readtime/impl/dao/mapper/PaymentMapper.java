package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.Collection;
import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.entity.Payment;

/**
 * @author baizhichao
 */
public interface PaymentMapper {

    int addPayment(Payment payment);

    int finishPayment(@Param("id") long id, @Param("remark") String remark);

    Payment getPayment(@Param("payPlatform") PayPlatform payPlatform, @Param("transactionId") String transactionId);

    Payment getPaymentByUni(@Param("payPlatform") PayPlatform payPlatform, @Param("uni") String uni);

    List<Payment> getPayments(@Param("payPlatform") PayPlatform payPlatform,
                              @Param("transactionIds") Collection<String> transactionIds);
}
