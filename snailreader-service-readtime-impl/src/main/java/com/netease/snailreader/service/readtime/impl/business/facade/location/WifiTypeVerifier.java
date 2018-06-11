package com.netease.snailreader.service.readtime.impl.business.facade.location;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.util.JacksonUtil;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;
import com.netease.snailreader.service.readtime.impl.util.LocationUtil;

@Service
@Order(2)
public class WifiTypeVerifier implements FreeLocationVerifier {
	
	@Autowired
	private FreeLocationOriService freeLocationService;

	@Override
	public FreeVerifyResult verify(LocationPoint point) {
		
		for(FreeLocation location : freeLocationService.getTypeLocations(FreeLocationType.WIFI.getStringValue())) {
			if(LocationUtil.isPointInCircle(point, location.getCoordinate())) {
				FreeVerifyResult result = new FreeVerifyResult(location, true, false);
				if(StringUtils.isNotBlank(point.getWifiMacAddress()) && location.getMacAddr().contains(point.getWifiMacAddress())) {
					result.setMacFlag(true);
				}
				return result;
			}
		}
		return null;
	}
	
	public FreeVerifyResult verifyWifi(LocationPoint point) {

		if(StringUtils.isNotBlank(point.getWifiMacAddress())) {//有上报mac地址，先验证wifi类型
			for(FreeLocation free : freeLocationService.getTypeLocations(FreeLocationType.WIFI.getStringValue())) {
				if(free.getMacAddr().contains(point.getWifiMacAddress())) {//wifi类型有匹配
					
					//wifi类型强制校验gps
					if(StringUtils.isNotBlank(free.getAttachInfo()) && JacksonUtil.readTree(free.getAttachInfo()).get("gpsVerify").asBoolean()) {
						if(!LocationUtil.isPointInCircle(point, free.getCoordinate())) {//不在gps范围内则不符合
							continue;
						}
					}
					return new FreeVerifyResult(free, true, true);
				}
			}
		}
		return null;
	}

}
