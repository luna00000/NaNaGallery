package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.business.facade.location.GpsTypeVertifier;
import com.netease.snailreader.service.readtime.impl.business.facade.location.WifiTypeVertifier;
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
	private GpsTypeVertifier gpsTypeVertifier;
	
	@Autowired
	private WifiTypeVertifier wifiTypeVertifier;

	@Override
	protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, Map<String, Object> result) {
		
		for(ReadLog log : readLogs) {
			if(isFree(log, result)) {
				log.setFree(ReadFreeType.LOCATION_FREE);
			}
		}

	}
	
	private boolean isFree(ReadLog log, Map<String, Object> result) {
		//首先校验wifi类型
		LocationPoint point = new LocationPoint();
		point.setLatitude(log.getLatitude() == null? 0 : log.getLatitude().doubleValue());
		point.setLongitude(log.getLongitude() == null ? 0 : log.getLongitude().doubleValue());
		point.setWifiMacAddress(log.getWifiMacAddress());
		wifiTypeVertifier.vertifyWifi(point, result);
		if(result.size() > 0) {
			return true;
		}
		//校验gps类型
		if(log.getLatitude() == null || log.getLongitude() == null) {
			return false;
		}
		gpsTypeVertifier.vertify(point, result);
		if(result.size() > 0) {
			return true;
		}
		return false;
	}
	
}
