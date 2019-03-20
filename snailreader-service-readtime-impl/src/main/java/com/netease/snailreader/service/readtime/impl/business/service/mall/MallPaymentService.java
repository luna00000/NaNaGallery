package com.netease.snailreader.service.readtime.impl.business.service.mall;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallPaymentMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallPayment;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
@Service
public class MallPaymentService {

    @Autowired
    private MallPaymentMapper mallPaymentMapper;

    public int addMallPayment(MallPayment payment) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(MallPayment.class, "id").mappingLiteral("id", "seq");
        return mallPaymentMapper.insertOne(sqlInsert, payment);
    }
}
