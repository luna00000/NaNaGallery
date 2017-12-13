package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.impl.constant.PayPlatform;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RechargePaymentMapper;
import com.netease.snailreader.service.readtime.impl.entity.RechargePayment;

/**
 * @author baizhichao
 */
@Service
public class RechargePaymentService {

    @Autowired
    private RechargePaymentMapper rechargePaymentMapper;

    public int addPayment(RechargePayment payment) {
        return rechargePaymentMapper.addPayment(payment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void finishPayments(List<RechargePayment> payments) {
        for (RechargePayment payment : payments) {
            if (payment.isFinish()) {
                continue;
            }

            String remark = StringUtils.defaultString(payment.getRemark());
            List<String> remarks = CollectionUtil.createList(StringUtils.split(remark, '|'));
            if (!remarks.contains(RechargePayment.IAP_FINISH)) {
                remarks.add(RechargePayment.IAP_FINISH);
            }
            remark = StringUtils.join(remarks, '|');
            rechargePaymentMapper.finishPayment(payment.getId(), remark);
        }
    }

    public int countBySqlQuery(SqlQuery sqlQuery) {
        return rechargePaymentMapper.countBySqlQuery(sqlQuery);
    }

    public List<RechargePayment> getPayments(PayPlatform payPlatform, Collection<String> transactionIds) {
        return rechargePaymentMapper.getPayments(payPlatform, transactionIds);
    }
}
