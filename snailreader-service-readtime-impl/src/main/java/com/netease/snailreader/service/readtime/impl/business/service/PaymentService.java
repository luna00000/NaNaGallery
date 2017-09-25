package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.dao.mapper.PaymentMapper;
import com.netease.snailreader.service.readtime.impl.entity.Payment;

/**
 * @author baizhichao
 */
@Service
public class PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    public int addPayment(Payment payment) {
        return paymentMapper.addPayment(payment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void finishPayments(List<Payment> payments) {
        for (Payment payment : payments) {
            if (payment.isFinish()) {
                continue;
            }

            String remark = StringUtils.defaultString(payment.getRemark());
            List<String> remarks = CollectionUtil.createList(StringUtils.split(remark, '|'));
            if (!remarks.contains(Payment.IAP_FINISH)) {
                remarks.add(Payment.IAP_FINISH);
            }
            remark = StringUtils.join(remarks, '|');
            paymentMapper.finishPayment(payment.getId(), remark);
        }
    }

    public Payment getPayment(PayPlatform payPlatform, String transactionId) {
        return paymentMapper.getPayment(payPlatform, transactionId);
    }

    public List<Payment> getPayments(PayPlatform payPlatform, Collection<String> transactionIds) {
        return paymentMapper.getPayments(payPlatform, transactionIds);
    }
}
