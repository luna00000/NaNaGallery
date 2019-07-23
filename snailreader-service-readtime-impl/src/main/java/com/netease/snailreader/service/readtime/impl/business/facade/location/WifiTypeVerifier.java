package com.netease.snailreader.service.readtime.impl.business.facade.location;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;

@Service
@Order(2)
public class WifiTypeVerifier implements FreeLocationVerifier {

    @Override
    public FreeLocationType supportFreeType() {
        return FreeLocationType.WIFI;
    }

    @Override
    public FreeVerifyResult verify(LocationPoint point, String clientIp, FreeLocation location) {
        if (location.getMacSet().contains(point.getWifiMacAddress())) {//mac地址匹配
            //是否需要强制校验gps
            if (StringUtils.isNotBlank(location.getAttachInfo()) &&
                JacksonUtil.readTree(location.getAttachInfo()).get("gpsVerify").asBoolean()) {
                if (!LocationUtil.isPointInCircle(point, location.getCoordinate())) {//不在圈定范围内则不符合
                    return null;
                }
            }
            return new FreeVerifyResult(location, true, true);
        } else {//mac地址不匹配，则退一步校验是否在圈定gps范围内，返回前端提示连接wifi
            if (LocationUtil.isPointInCircle(point, location.getCoordinate())) {
                return new FreeVerifyResult(location, true, false);
            }
        }
        return null;
    }
}
