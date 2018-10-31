package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.UserGiftCodeMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.UserGiftCode;

@Service
public class LocalUserGiftCodeService {
    @Autowired
    private UserGiftCodeMapper userGiftCodeMapper;

    public void add(UserGiftCode userGiftCode) {
        userGiftCode.setCreateTime(System.currentTimeMillis());
        userGiftCodeMapper.addCoupon(userGiftCode);
    }
}
