package com.netease.snailreader.service.readtime;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public class MallOrderTest extends BaseTest {

    @Autowired
    private MallOrderFacade mallOrderFacade;

    // @Test
    public void test() {
        mallOrderFacade.onOrderPaid(47);
    }
}
