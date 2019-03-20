package com.netease.snailreader.service.readtime.impl.business.service.mall;

import java.util.Collection;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallRefundResultMapper;
import com.netease.snailreader.service.readtime.impl.entity.mall.MallRefundResult;

@Service
public class MallRefundResultService {

    @Autowired
    private MallRefundResultMapper mallRefundResultMapper;

    public void insert(Collection<MallRefundResult> refundResults) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(MallRefundResult.class, "id", "createTime")
                                             .mappingLiteral("id", "seq")
                                             .mappingLiteral("createTime", "unix_timestamp()*1000");
        mallRefundResultMapper.insertCollection(sqlInsert, refundResults);
    }

    public int selectCount(SqlQuery sqlQuery) {
        return mallRefundResultMapper.count(sqlQuery);
    }
}
