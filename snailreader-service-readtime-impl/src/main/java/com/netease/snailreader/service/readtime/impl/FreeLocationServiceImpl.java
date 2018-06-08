package com.netease.snailreader.service.readtime.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.FreeLocationService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.impl.business.facade.location.FreeLocationVertifier;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
public class FreeLocationServiceImpl implements FreeLocationService{

	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Autowired
	private List<FreeLocationVertifier> vertifiers;
	
	@Override
	public List<FreeLocation> getLocations() {
		return freeLocationService.getLocations();
	}

	@Override
	public Map<String, Object> vertify(String location) {
		Map<String, Object> result = new HashMap<String, Object>();
		LocationPoint point = JacksonUtil.readValue(location, LocationPoint.class);
		if(StringUtils.isNotBlank(point.getWifiMacAddress())) {//有上报mac地址，先验证wifi类型
			for(FreeLocation free : freeLocationService.getTypeLocations(FreeLocationType.WIFI.getStringValue())) {
				if(free.getMacAddr().contains(point.getWifiMacAddress())) {//wifi类型有匹配
					//注意：暂时缺少强制校验gps逻辑
					result.put("freeLocation", free);
					result.put("coordinateFlag", true);
					result.put("macFlag", true);
					return result;
				}
			}
		}
		for(FreeLocationVertifier v : vertifiers) {
			result = v.vertify(point);
			if(result.size() > 0) {
				return result;
			}
		}
		return result;
	}

}
