package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.nos.NosService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.dao.mapper.PaymentMapper;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

/**
 * @author baizhichao
 */
@Service
public class PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {
        @Autowired
        @Qualifier("publicNosService")
        private NosService nosService;

        @SingleCache(namespace = "receipt", key = "#receiptKey", expireSeconds = DateConstants.SECONDS_PER_DAY)
        public String getReceipt(String receiptKey) {
            try {
                String receipt = nosService.getNotNullText(receiptKey, "UTF-8");
                return receipt;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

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

    public List<String> retainExistUni(PayPlatform payPlatform, Collection<String> unis) {
        return paymentMapper.retainExistUni(payPlatform, unis);
    }

    public int countBySqlQuery(SqlQuery sqlQuery) {
        return paymentMapper.countBySqlQuery(sqlQuery);
    }

    public List<Payment> getPayments(PayPlatform payPlatform, Collection<String> transactionIds) {
        return paymentMapper.getPayments(payPlatform, transactionIds);
    }

    public String getReceipt(Payment payment) {
        if (payment.getPayPlatform() != PayPlatform.APPLE) {
            return null;
        }
        JsonNode detailInfo = JacksonUtil.readTree(payment.getDetailInfo());
        String receiptKey = detailInfo.get("receiptKey").asText();
        return delegate.getReceipt(receiptKey);
    }
}
