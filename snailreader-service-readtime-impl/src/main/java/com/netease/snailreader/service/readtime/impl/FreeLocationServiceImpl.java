package com.netease.snailreader.service.readtime.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.FreeLocationService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.impl.business.facade.location.FreeLocationVertifier;
import com.netease.snailreader.service.readtime.impl.business.facade.location.WifiTypeVertifier;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
public class FreeLocationServiceImpl implements FreeLocationService{

	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Autowired
	private List<FreeLocationVertifier> vertifiers;
	
	@Autowired
	private WifiTypeVertifier wifiTypeVertifier;
	
	@Override
	public List<FreeLocation> getLocations() {
		return freeLocationService.getLocations();
	}

	@Override
	public Map<String, Object> vertify(String location) {
		Map<String, Object> result = new HashMap<String, Object>();
		LocationPoint point = JacksonUtil.readValue(location, LocationPoint.class);
		/**
		 * 首先校验wifi类型免费看商家
		 */
		wifiTypeVertifier.vertifyWifi(point, result);
		if(result.size() > 0) {
			return result;
		}
		/**
		 * 若wifi类型没有符合，再根据gps信息校验
		 */
		for(FreeLocationVertifier v : vertifiers) {
			v.vertify(point, result);
			if(result.size() > 0) {
				return result;
			}
		}
		return result;
	}

}
