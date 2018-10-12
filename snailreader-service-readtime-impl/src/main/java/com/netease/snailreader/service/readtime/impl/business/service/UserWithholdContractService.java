package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.UserWithholdContractMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserWithholdContract;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdContractService {

    @Autowired
    private UserWithholdContractMapper userWithholdContractMapper;

    public long addUserWithholdContract(UserWithholdContract contract) {
        return userWithholdContractMapper.addUserWithholdContract(contract);
    }
}
