package com.netease.snailreader.service.readtime;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.service.readtime.api.MallService;
import com.netease.snailreader.service.readtime.impl.business.facade.MallOrderFacade;

/**
 * @author xuqiang
 * @since 2019-02-28
 */
public class MallOrderTest extends BaseTest {

    @Autowired
    private MallOrderFacade mallOrderFacade;

    @Autowired
    private MallService mallService;

    @Test
    public void test() {
        mallOrderFacade.onOrderPaid(48);
    }

    @Test
    public void test2() {
        mallService.cancelOrder("YX20190228184820480034664");
    }
}
