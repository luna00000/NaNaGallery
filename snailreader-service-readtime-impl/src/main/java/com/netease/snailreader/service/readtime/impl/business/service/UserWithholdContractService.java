package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlInsert;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserWithholdContractMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserWithholdContract;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdContractService {

    @Autowired
    private UserWithholdContractMapper userWithholdContractMapper;

    public void addUserWithholdContract(UserWithholdContract contract) {
        SqlInsert sqlInsert = new SqlInsert()
                .mappingAllFields(UserWithholdContract.class, "contractId", "wxPlanId", "contractTime",
                                  "uncontractTime").mappingLiteral("id", "seq");
        userWithholdContractMapper.insertOne(sqlInsert, contract);
    }
}
