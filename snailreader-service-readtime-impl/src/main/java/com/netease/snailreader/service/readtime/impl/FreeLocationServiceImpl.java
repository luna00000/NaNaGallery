package com.netease.snailreader.service.readtime.impl;

import java.util.List;

import org.apache.dubbo.config.annotation.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.FreeLocationService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyRequest;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.facade.FreeLocationFacade;
import com.netease.snailreader.service.readtime.impl.business.service.freelocation.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
public class FreeLocationServiceImpl implements FreeLocationService {

    @Autowired
    private FreeLocationOriService freeLocationService;

    @Autowired
    private FreeLocationFacade freeLocationFacade;

    private static final Logger logger = LoggerFactory.getLogger(FreeLocationServiceImpl.class);

    @Override
    public List<FreeLocation> getLocations() {
        return freeLocationService.getLocations();
    }

    @Override
    public FreeVerifyResult verify(String location) {
        FreeVerifyRequest request = new FreeVerifyRequest();
        request.setLocation(location);
        return verify(request);
    }

    @Override
    public FreeVerifyResult verify(FreeVerifyRequest request) {
        if (logger.isDebugEnabled()) {
            logger.debug("request verify location is : {}", request.getLocation());
        }
        LocationPoint point = JacksonUtil.readValue(request.getLocation(), LocationPoint.class);

        //扫码免费看
        if (point.getFreeLocationId() != null) {
            return freeLocationFacade.verifyOne(point, request.getClientIp());
        }
        //全校验
        return freeLocationFacade.verifyAll(point, request.getClientIp());
    }
}
