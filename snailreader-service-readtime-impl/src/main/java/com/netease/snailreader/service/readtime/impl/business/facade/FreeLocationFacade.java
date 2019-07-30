package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.facade.location.FreeLocationVerifier;
import com.netease.snailreader.service.readtime.impl.business.service.freelocation.FreeLocationOriService;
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

    public List<FreeVerifyResult> verifyAll(List<LocationPoint> points, String clientIp) {
        List<FreeVerifyResult> results = Lists.newLinkedList();
        List<FreeLocation> locations = freeLocationService.getLocations();
        for (LocationPoint point : points) {
            results.add(verify(point, clientIp, locations));
        }
        return results;
    }

    public FreeVerifyResult verifyAll(LocationPoint point, String clientIp) {
        return verify(point, clientIp, freeLocationService.getLocations());
    }

    public FreeVerifyResult verifyOne(LocationPoint point, String clientIp) {
        Preconditions.checkArgument(point.getFreeLocationId() != null, "freeLocationId required");

        FreeLocation free = freeLocationService.selectById(point.getFreeLocationId());
        if (free == null) {
            return null;
        }
        if (free.getStatus() != 0) {
            return new FreeVerifyResult(free, false, false);
        }

        FreeVerifyResult result = verify(point, clientIp, Lists.newArrayList(free));
        if (result == null) {//不符合免费看也返回地点信息
            result = new FreeVerifyResult(free, false, false);
        }
        return result;
    }

    private FreeVerifyResult verify(LocationPoint point, String clientIp, List<FreeLocation> locations) {
        FreeVerifyResult result = null;
        for (FreeLocation location : locations) {
            FreeLocationType freeType = FreeLocationType.parse(location.getType());
            if (freeType == null) {
                continue;
            }

            FreeLocationVerifier verifier = verifierMap.get(freeType);
            if (verifier != null) {
                result = verifier.verify(point, clientIp, location);
                if (result != null) {
                    break;
                }
            }
        }
        return result;
    }
}
