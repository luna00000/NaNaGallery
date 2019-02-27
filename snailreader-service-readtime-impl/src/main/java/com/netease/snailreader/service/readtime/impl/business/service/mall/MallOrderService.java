package com.netease.snailreader.service.readtime.impl.business.service.mall;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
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
}
