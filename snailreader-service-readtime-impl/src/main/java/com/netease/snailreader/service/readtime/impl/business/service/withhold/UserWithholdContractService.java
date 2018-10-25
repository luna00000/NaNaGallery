package com.netease.snailreader.service.readtime.impl.business.service.withhold;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.dao.mapper.withhold.UserWithholdContractMapper;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdContract;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdContractService {

    @Autowired
    private UserWithholdContractMapper userWithholdContractMapper;

    public long count(SqlQuery sqlQuery) {
        return userWithholdContractMapper.count(sqlQuery);
    }

    public Map<Long, UserWithholdContract> getContractMap(SqlPageQuery sqlPageQuery) {
        List<UserWithholdContract> contracts = userWithholdContractMapper.selectList(sqlPageQuery);
        Map<Long, UserWithholdContract> contractMap = new HashMap<>(contracts.size());
        for (UserWithholdContract contract : contracts) {
            contractMap.put(contract.getUserId(), contract);
        }
        return contractMap;
    }

    public Map<Long, UserWithholdContract> getValidContracts(Collection<Long> contractIds) {
        if (CollectionUtils.isEmpty(contractIds)) {
            return Collections.emptyMap();
        }
        SqlQuery sqlQuery = new SqlQuery().whereIn("id", contractIds)
                                          .andEquals("status", PayContract.Status.VALID.getIntValue());
        List<UserWithholdContract> userWithholdContracts = userWithholdContractMapper.selectListNoLimit(sqlQuery);
        Map<Long, UserWithholdContract> contractMap = new HashMap<>(userWithholdContracts.size());
        for (UserWithholdContract contract : userWithholdContracts) {
            contractMap.put(contract.getId(), contract);
        }
        return contractMap;
    }

    public UserWithholdContract getContractById(long id) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("id", id);
        return userWithholdContractMapper.selectOne(sqlQuery);
    }

    public UserWithholdContract getUserContract(long userId) {
        SqlQuery sqlQuery = new SqlQuery().whereEquals("userId", userId).andEquals("status", PayContract.Status.VALID);
        return userWithholdContractMapper.selectOne(sqlQuery);
    }

    public int addUserWithholdContract(UserWithholdContract contract) {
        SqlInsert sqlInsert = new SqlInsert()
                .mappingAllFields(UserWithholdContract.class, "contractId", "wxPlanId", "contractTime",
                                  "uncontractTime").mappingLiteral("id", "seq");
        return userWithholdContractMapper.insertOne(sqlInsert, contract);
    }

    public int updateSignContract(long id, String contractId, String wxPlanId, String alipayId) {
        SqlUpdate sqlUpdate = new SqlUpdate().setFields("contractId", "wxPlanId", "status", "contractTime", "alipayId")
                                             .whereEquals("id", id);
        UserWithholdContract contract = new UserWithholdContract();
        contract.setId(id);
        contract.setContractId(contractId);
        contract.setWxPlanId(wxPlanId);
        contract.setAlipayId(alipayId);
        contract.setStatus(PayContract.Status.VALID.getIntValue());
        contract.setContractTime(System.currentTimeMillis());
        return userWithholdContractMapper.update(sqlUpdate, contract);
    }

    public int updateCancelContract(String contractId) {
        SqlUpdate sqlUpdate = new SqlUpdate();
        sqlUpdate.setLiteral("status", PayContract.Status.INVALID.getIntValue())
                 .setLiteral("uncontractTime", System.currentTimeMillis()).whereEquals("contractId", contractId);
        return userWithholdContractMapper.update(sqlUpdate, null);
    }
}
