package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.UserWithholdRecordMapper;

/**
 * @author xuqiang
 */
@Service
public class UserWithholdRecordService {

    @Autowired
    private UserWithholdRecordMapper userWithholdRecordMapper;

}
