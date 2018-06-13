package com.netease.snailreader.service.readtime.impl.business.facade.location;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;

@Service
@Order(1)
public class GpsTypeVerifier implements FreeLocationVerifier {
	
	@Override
	public boolean support(FreeLocation location) {
		
		return location.getType().equalsIgnoreCase(FreeLocationType.GPS.getStringValue());
	}

	@Override
	public FreeVerifyResult verify(LocationPoint point, FreeLocation location) {
		
		if(LocationUtil.isPointInPolygon(point, location.getCoordinate())) {
			return new FreeVerifyResult(location, true, true);
		}
		return null;
	}

}
