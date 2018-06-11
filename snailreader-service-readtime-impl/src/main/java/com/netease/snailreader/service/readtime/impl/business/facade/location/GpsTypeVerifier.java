package com.netease.snailreader.service.readtime.impl.business.facade.location;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;

@Service
@Order(1)
public class GpsTypeVerifier implements FreeLocationVerifier {
	
	@Autowired
	private FreeLocationOriService freeLocationService;

	@Override
	public FreeVerifyResult verify(LocationPoint point) {
		
		for(FreeLocation location : freeLocationService.getTypeLocations(FreeLocationType.GPS.getStringValue())) {
			if(LocationUtil.isPointInPolygon(point, location.getCoordinate())) {
				return new FreeVerifyResult(location, true, true);
			}
		}
		return null;
	}

}
