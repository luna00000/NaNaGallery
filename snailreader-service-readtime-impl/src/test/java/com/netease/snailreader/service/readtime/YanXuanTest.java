package com.netease.snailreader.service.readtime;

import java.io.IOException;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.impl.business.service.mall.YanXuanRequestService;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
public class YanXuanTest extends BaseTest {

    @Autowired
    private YanXuanRequestService yanXuanRequestService;

    // @Test
    public void test() throws IOException {
        System.out.println(JacksonUtil.toPrettyString(yanXuanRequestService.getSkuInfo("1085000")));
    }
}
