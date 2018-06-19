package com.netease.snailreader.service.readtime;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.FreeLocationServiceImpl;

/**
 * @author baizhichao
 */
public class FreeLocationTest extends BaseTest {

    @Autowired
    private FreeLocationServiceImpl freeLocationService;

    @Test
    public void verify() {
        FreeVerifyResult result = freeLocationService
                .verify("{\"longitude\":120.21174,\"latitude\":30.189991666666668,\"wifiMacAddress\":\"02:00:00:00:01:00\"}");
        System.out.println(result);
    }
}
