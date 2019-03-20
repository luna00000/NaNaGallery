package com.netease.snailreader.service.readtime.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.FreeLocationService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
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

        if (logger.isDebugEnabled()) {
            logger.debug("request verify location is : {}", location);
        }
        LocationPoint point = JacksonUtil.readValue(location, LocationPoint.class);

        //扫码免费看
        if (point.getFreeLocationId() != null) {
            return freeLocationFacade.verifyOne(point);
        }
        //全校验
        return freeLocationFacade.verifyAll(point);
    }
}
