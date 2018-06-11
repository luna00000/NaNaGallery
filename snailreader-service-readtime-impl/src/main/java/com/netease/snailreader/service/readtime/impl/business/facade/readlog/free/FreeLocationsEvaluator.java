package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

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
@Order(20)
public class FreeLocationsEvaluator extends AbstractFreeTypeEvaluator {
	
	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Autowired
	private GpsTypeVerifier gpsTypeVerifier;
	
	@Autowired
	private WifiTypeVerifier wifiTypeVerifier;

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
			result.setFreeVerifyResult(verifyResult);
			return true;
		}
		//校验gps类型
		if(log.getLatitude() == null || log.getLongitude() == null) {
			return false;
		}
		verifyResult = gpsTypeVerifier.verify(point);
		if(verifyResult != null) {
			result.setFreeVerifyResult(verifyResult);
			return true;
		}
		return false;
	}
	
}
