package com.netease.snailreader.service.readtime.impl.business.facade.location;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;
import com.netease.yaolu.service.tiny.api.IpLocationApiService;
import com.netease.yaolu.service.tiny.api.LocationResult;

@Service
@Order(1)
public class GpsTypeVerifier implements FreeLocationVerifier {

    @Autowired
    private IpLocationApiService ipLocationApiService;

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

            if (StringUtils.isNotBlank(location.getAttachInfo()) &&
                !JacksonUtil.readTree(location.getAttachInfo()).get("ipVerify").asBoolean()) {
                return new FreeVerifyResult(location, true, true);
            }

            LocationResult locationResult = ipLocationApiService.getLocByIp(clientIp);
            if (locationResult != null) {
                if (StringUtils.startsWith(locationResult.getAdministrativeCode(), location.getCityNativeCode())) {
                    return new FreeVerifyResult(location, true, true);
                }
            }
        }
        return null;
    }
}
