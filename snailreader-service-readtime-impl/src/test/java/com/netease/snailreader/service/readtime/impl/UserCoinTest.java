package com.netease.snailreader.service.readtime.impl;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.BaseTest;
import com.netease.snailreader.service.readtime.api.UserCoinService;
import com.netease.snailreader.service.readtime.api.entity.UserCoinExpireInfo;

/**
 * @author baizhichao
 */
public class UserCoinTest extends BaseTest {

    @Autowired
    private UserCoinService userCoinService;

    @Test
    public void testExpireInfo() {
        UserCoinExpireInfo expireInfo = userCoinService.getUserCoinExpireInfo(1017, "iphone");
        System.out.println(expireInfo);
    }
}
