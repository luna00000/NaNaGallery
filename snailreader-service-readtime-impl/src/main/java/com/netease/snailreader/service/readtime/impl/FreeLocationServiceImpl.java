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
import com.netease.snailreader.service.readtime.impl.business.facade.location.FreeLocationVerifier;
import com.netease.snailreader.service.readtime.impl.business.facade.location.WifiTypeVerifier;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
public class FreeLocationServiceImpl implements FreeLocationService{

	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Autowired
	private List<FreeLocationVerifier> verifiers;
	
	@Autowired
	private WifiTypeVerifier wifiTypeVerifier;
	
	private static final Logger logger = LoggerFactory.getLogger(FreeLocationServiceImpl.class);
	
	@Override
	public List<FreeLocation> getLocations() {
		return freeLocationService.getLocations();
	}

	@Override
	public FreeVerifyResult verify(String location) {
		
		if(logger.isDebugEnabled()) {
			logger.debug("request verify location is : {}", location);
		}
		LocationPoint point = JacksonUtil.readValue(location, LocationPoint.class);
		/**
		 * 首先校验wifi类型免费看商家
		 */
		FreeVerifyResult result = wifiTypeVerifier.verifyWifi(point);
		if(result != null) {
			return result;
		}
		/**
		 * 若wifi类型没有符合，再根据gps信息校验
		 */
		for(FreeLocationVerifier v : verifiers) {
			result = v.verify(point);
			if(result != null) {
				return result;
			}
		}
		return result;
	}

}
