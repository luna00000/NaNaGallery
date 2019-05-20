package com.netease.snailreader.service.readtime.impl.helper.pay.oppo;

import java.util.Map;

import com.netease.snailreader.common.component.pay.oppo.AbstractOppoPayNotify;

/**
 * @author xuqiang
 * @since 2019-05-20
 */
public class OppoPayNotify extends AbstractOppoPayNotify {
    public OppoPayNotify(Map<String, String> params) {
        super(params);
    }

    @Override
    public String getPublicKey() {
        return OppoPayConstants.PUBLIC_KEY;
    }
}
