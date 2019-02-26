package com.netease.snailreader.service.readtime.impl.helper.mall.yanxuan;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.google.common.collect.Sets;

/**
 * @author baizhichao
 */
@Service
public class YanXuanRefundExpressConfirmCallbackHandler implements YanXuanCallbackHandler {

    @Override
    public Set<String> getSupportMethods() {
        return Sets.newHashSet("yanxuan.notification.order.refund.express.confirm");
    }

    @Override
    public void handle(String method, Map<String, String> map) {
        System.out.println(map);
    }
}
