package com.netease.snailreader.service.readtime.impl.business.facade;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.business.facade.location.FreeLocationVerifier;
import com.netease.snailreader.service.readtime.impl.business.service.FreeLocationOriService;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
public class FreeLocationFacade {

	@Autowired
	private FreeLocationOriService freeLocationService;
	
	@Autowired
	private List<FreeLocationVerifier> verifiers;
	
	public FreeVerifyResult verifyAll(LocationPoint point) {
		for(FreeLocation free : freeLocationService.getLocations()) {
			for(FreeLocationVerifier v : verifiers) {
				if(v.support(free)) {
					return v.verify(point, free);
				}
			}
		}
		return null;
	}
	
	public FreeVerifyResult verifyOne(LocationPoint point) {
		FreeLocation free = freeLocationService.selectValidOne(point.getFreeLocationId());
		if(free == null) {
			return null;
		}

		FreeVerifyResult result = null;
		for(FreeLocationVerifier v : verifiers) {
			if(v.support(free)) {
				result = v.verify(point, free);
				break;
			}
		}
		if(result == null) {//不符合免费看也返回地点信息
			result = new FreeVerifyResult(free, false, false);
		}
		return result;
	}
}
