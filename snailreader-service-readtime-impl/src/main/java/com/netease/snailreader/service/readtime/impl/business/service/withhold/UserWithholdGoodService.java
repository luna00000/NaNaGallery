package com.netease.snailreader.service.readtime.impl.business.service.withhold;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.dao.mapper.withhold.UserWithholdGoodMapper;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdGoodService {

    @Autowired
    private UserWithholdGoodMapper userWithholdGoodMapper;

    public UserWithholdGood getUserWithholdGood(long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("status", 1);
        return userWithholdGoodMapper.selectOne(sqlQuery);
    }

    public int addUserWithholdGood(UserWithholdGood good) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(UserWithholdGood.class);
        return userWithholdGoodMapper.insertOne(sqlInsert, good);
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateContractGood(long userId, long contractId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("status", PayContract.GoodStatus.INVALID.getIntValue())
                                             .whereEquals("userId", userId)
                                             .andEquals("status", PayContract.GoodStatus.VALID.getIntValue());
        userWithholdGoodMapper.update(sqlUpdate, null);
        SqlUpdate sqlUpdate1 = new SqlUpdate().setLiteral("status", PayContract.GoodStatus.VALID.getIntValue())
                                              .whereEquals("id", contractId).andEquals("userId", userId)
                                              .andEquals("status", PayContract.GoodStatus.CREATE.getIntValue());
        return userWithholdGoodMapper.update(sqlUpdate1, null);
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateContractCancel(long userId, long contractId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("status", PayContract.GoodStatus.INVALID.getIntValue())
                                             .whereEquals("id", contractId).andEquals("userId", userId)
                                             .andEquals("status", PayContract.GoodStatus.VALID.getIntValue());
        return userWithholdGoodMapper.update(sqlUpdate, null);
    }
}
