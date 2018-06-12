package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.facade.location.GpsTypeVerifier;
import com.netease.snailreader.service.readtime.impl.business.facade.location.WifiTypeVerifier;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
@Order(1)
public class FreeLocationsEvaluator extends AbstractFreeTypeEvaluator {
	
	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Autowired
	private GpsTypeVerifier gpsTypeVerifier;
	
	@Autowired
	private WifiTypeVerifier wifiTypeVerifier;
	
	private static final Logger logger = LoggerFactory.getLogger(FreeLocationsEvaluator.class);

	@Override
	protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, ReadLogResult result) {
		
		for(ReadLog log : readLogs) {
			if(isFree(log, result)) {
				log.setFree(ReadFreeType.LOCATION_FREE);
			}
		}

	}
	
	private boolean isFree(ReadLog log, ReadLogResult result) {
		//首先校验wifi类型
		LocationPoint point = new LocationPoint();
		point.setLatitude(log.getLatitude() == null? 0 : log.getLatitude().doubleValue());
		point.setLongitude(log.getLongitude() == null ? 0 : log.getLongitude().doubleValue());
		point.setWifiMacAddress(log.getWifiMacAddress());
		FreeVerifyResult verifyResult = wifiTypeVerifier.verifyWifi(point);
		if(verifyResult != null) {
			if(result.isSingleMode()) {
				result.setFreeVerifyResult(verifyResult);
			}
			if(logger.isDebugEnabled()) {
				logger.debug("WifiVerifyResult in FreeLocationsEvaluator is : {}, userId : {}", JacksonUtil.toString(verifyResult), log.getUserId());
			}
			return true;
		}
		//校验gps类型
		if(log.getLatitude() == null || log.getLongitude() == null) {
			return false;
		}
		verifyResult = gpsTypeVerifier.verify(point);
		if(verifyResult != null) {
			if(result.isSingleMode()) {
				result.setFreeVerifyResult(verifyResult);
			}
			if(logger.isDebugEnabled()) {
				logger.debug("gpsVerifyResult in FreeLocationsEvaluator is : {}, userId : {}", JacksonUtil.toString(verifyResult), log.getUserId());
			}
			return true;
		}
		return false;
	}
	
}
