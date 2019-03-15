package com.netease.snailreader.service.readtime.impl.util;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.BaseYanXuanResponse;
import com.netease.snailreader.service.readtime.api.exception.MallException;
import com.netease.snailreader.service.readtime.api.exception.MallInvalidAddressException;
import com.netease.snailreader.service.readtime.api.exception.MallNetworkException;
import com.netease.snailreader.service.readtime.api.exception.MallResourceNotFoundException;
import com.netease.snailreader.service.readtime.api.exception.MallSkuNotFoundException;
import com.netease.snailreader.service.readtime.api.exception.MallSkuOutOfStockException;

/**
 * @author xuqiang
 * @since 2019-03-01
 */
public class MallUtil {

    public static void handleYanXuanResponse(BaseYanXuanResponse response) throws MallException {
        if (response.isSuccess()) {
            return;
        }
        int code = response.getCode();
        String msg = getErrorMsg(response);
        if (code >= 400 && code <= 500) {
            throw new MallNetworkException(msg);
        } else if (code == 10016 || code == 19999 || (code >= 20001 && code <= 20005)) {
            throw new MallNetworkException(msg);
        } else if (code == 20103 || code == 20104) {
            throw new MallSkuNotFoundException(msg);
        } else if (code == 20108 || code == 10501) {
            throw new MallResourceNotFoundException(msg);
        } else if (code == 20109 || code == 20115) {
            throw new MallInvalidAddressException(msg);
        } else if (code == 20203) {
            throw new MallSkuOutOfStockException(msg);
        } else {
            throw new MallException(msg);
        }
    }

    public static String getErrorMsg(BaseYanXuanResponse response) {
        return "YanXuanResponse(code:" + response.getCode() + ", msg" + response.getMsg() + ", subErrCode: " +
               response.getSubErrCode() + ", subErrorParam: " + JacksonUtil.toString(response.getSubErrParam()) + ")";
    }
}
