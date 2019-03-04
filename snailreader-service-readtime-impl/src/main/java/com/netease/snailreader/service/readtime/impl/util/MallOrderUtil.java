package com.netease.snailreader.service.readtime.impl.util;

import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.exception.MallOrderException;

/**
 * @author xuqiang
 * @since 2019-03-01
 */
public class MallOrderUtil {

    public static void handleYanXuanError(BaseYanXuanResponse response) throws MallOrderException {
        int code = response.getCode();
        if (code == 403) {
            throw new MallOrderException();
        } else if (code == 429) {

        } else if (code == 500) {
        }
    }
}
