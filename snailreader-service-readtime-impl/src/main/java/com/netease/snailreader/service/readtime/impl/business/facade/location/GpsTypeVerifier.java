package com.netease.snailreader.service.readtime.impl.business.facade.location;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;

@Service
@Order(1)
public class GpsTypeVerifier implements FreeLocationVerifier {

    @Override
    public FreeLocationType supportFreeType() {
        return FreeLocationType.GPS;
    }

    @Override
    public FreeVerifyResult verify(LocationPoint point, String clientIp, FreeLocation location) {
        if (LocationUtil.isPointInPolygon(point, location.getCoordinate())) {
            if (clientIp == null || StringUtils.isBlank(location.getCityNativeCode())) {
                return new FreeVerifyResult(location, true, true);
            }
            return new FreeVerifyResult(location, true, true);

            //todo verify ip
            // String cityNativeCode = "";
            // if (StringUtils.startsWith(cityNativeCode, location.getCityNativeCode())) {
            //     return new FreeVerifyResult(location, true, true);
            // }
        }
        return null;
    }
}
