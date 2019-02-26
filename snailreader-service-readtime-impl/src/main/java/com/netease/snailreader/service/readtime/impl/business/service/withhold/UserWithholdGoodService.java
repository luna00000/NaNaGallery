package com.netease.snailreader.service.readtime.impl.business.service.withhold;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.page.SqlPageQuery;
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

    protected static final Logger logger = LoggerFactory.getLogger("PAY");

    @Autowired
    private UserWithholdGoodMapper userWithholdGoodMapper;

    public UserWithholdGood getUserWithholdGood(long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId)
                                          .andEquals("status", PayContract.GoodStatus.VALID.getIntValue());
        return userWithholdGoodMapper.selectOne(sqlQuery);
    }

    public Map<Long, UserWithholdGood> getRechargeableGoodMap(SqlPageQuery sqlPageQuery) {
        List<UserWithholdGood> userWithholdGoods = userWithholdGoodMapper.selectList(sqlPageQuery);
        Map<Long, UserWithholdGood> userWithholdGoodMap = new HashMap<>(userWithholdGoods.size());
        for (UserWithholdGood userWithholdGood : userWithholdGoods) {
            userWithholdGoodMap.put(userWithholdGood.getContractId(), userWithholdGood);
        }
        return userWithholdGoodMap;
    }

    public int addUserWithholdGood(UserWithholdGood good) {
        SqlInsert sqlInsert = new SqlInsert().mappingAllFields(UserWithholdGood.class).mappingLiteral("id", "seq");
        return userWithholdGoodMapper.insertOne(sqlInsert, good);
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateContractGood(long userId, long contractId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("status", PayContract.GoodStatus.INVALID.getIntValue())
                                             .whereEquals("userId", userId)
                                             .andEquals("status", PayContract.GoodStatus.VALID.getIntValue());
        userWithholdGoodMapper.update(sqlUpdate, null);
        SqlUpdate sqlUpdate1 = new SqlUpdate().setLiteral("status", PayContract.GoodStatus.VALID.getIntValue())
                                              .whereEquals("contractId", contractId).andEquals("userId", userId)
                                              .andEquals("status", PayContract.GoodStatus.CREATE.getIntValue());
        return userWithholdGoodMapper.update(sqlUpdate1, null);
    }

    public UserWithholdGood getNextWithholdTime(long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId)
                                          .andNotEquals("status", PayContract.GoodStatus.INVALID.getIntValue())
                                          .orderDesc("status").orderDesc("createTime");
        return userWithholdGoodMapper.selectOne(sqlQuery);
    }

    public int updateNextWithholdTime(long userId, long nextWithholdTime) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("nextWithholdTime", nextWithholdTime)
                                             .whereEquals("userId", userId)
                                             .andNotEquals("status", PayContract.GoodStatus.INVALID.getIntValue());
        return userWithholdGoodMapper.update(sqlUpdate, null);
    }

    public int updateContractCancel(long userId, long contractId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setLiteral("status", PayContract.GoodStatus.INVALID.getIntValue())
                                             .whereEquals("contractId", contractId).andEquals("userId", userId)
                                             .andEquals("status", PayContract.GoodStatus.VALID.getIntValue());
        return userWithholdGoodMapper.update(sqlUpdate, null);
    }
}
