package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Maps;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.facade.location.FreeLocationVerifier;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
public class FreeLocationFacade {

    @Autowired
    private FreeLocationOriService freeLocationService;

    private Map<FreeLocationType, FreeLocationVerifier> verifierMap = Maps.newHashMap();

    @Autowired
    private void setFreeLocationVerifiers(List<FreeLocationVerifier> verifierList) {
        for (FreeLocationVerifier verifier : verifierList) {
            verifierMap.put(verifier.supportFreeType(), verifier);
        }
    }

    public FreeVerifyResult verifyAll(LocationPoint point) {
        FreeVerifyResult result = null;
        for (FreeLocation free : freeLocationService.getLocations()) {
            FreeLocationType freeType = FreeLocationType.parse(free.getType());
            if (freeType == null) {
                continue;
            }

            FreeLocationVerifier verifier = verifierMap.get(freeType);
            if (verifier != null) {
                result = verifier.verify(point, free);
                if (result != null) {
                    break;
                }
            }
        }
        return result;
    }

    public FreeVerifyResult verifyOne(LocationPoint point) {
        FreeLocation free = freeLocationService.selectValidOne(point.getFreeLocationId());
        if (free == null) {
            return null;
        }

        FreeLocationType type = FreeLocationType.parse(free.getType());
        if (type == null) {
            return null;
        }

        FreeLocationVerifier verifier = verifierMap.get(type);
        if (verifier == null) {
            return null;
        }

        FreeVerifyResult result = verifier.verify(point, free);
        if (result == null) {//不符合免费看也返回地点信息
            result = new FreeVerifyResult(free, false, false);
        }
        return result;
    }
}
