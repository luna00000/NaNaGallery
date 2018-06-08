package com.netease.snailreader.service.readtime.impl.business.facade.location;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;

@Service
@Order(1)
public class GpsTypeVertifier implements FreeLocationVertifier {
	
	@Autowired
	private FreeLocationOriService freeLocationService;

	@Override
	public Map<String, Object> vertify(LocationPoint point) {
		
		Map<String, Object> result = new HashMap<String, Object>();
		
		for(FreeLocation location : freeLocationService.getTypeLocations(FreeLocationType.GPS.getStringValue())) {
			if(LocationUtil.isPointInPolygon(point, location.getCoordinate())) {
				result.put("freeLocation", location);
				result.put("coordinateFlag", true);
				result.put("macFlag", true);
				return result;
			}
		}
		return result;
	}

}
