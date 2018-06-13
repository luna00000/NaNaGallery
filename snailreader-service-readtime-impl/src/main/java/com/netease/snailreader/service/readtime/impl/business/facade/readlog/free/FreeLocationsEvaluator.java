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
import com.netease.snailreader.service.readtime.impl.business.facade.FreeLocationFacade;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;
import com.netease.snailreader.service.readtime.impl.entity.ClientInfo;
import com.netease.snailreader.service.readtime.impl.entity.ReadLog;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

@Service
@Order(1)
public class FreeLocationsEvaluator extends AbstractFreeTypeEvaluator {
	
	@Autowired
	private FreeLocationFacade freeLocationFacade;
		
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

		LocationPoint point = new LocationPoint();
		point.setLatitude(log.getLatitude() == null? 0 : log.getLatitude().doubleValue());
		point.setLongitude(log.getLongitude() == null ? 0 : log.getLongitude().doubleValue());
		point.setWifiMacAddress(log.getWifiMacAddress());
		
		FreeVerifyResult verifyResult = freeLocationFacade.verifyAll(point);
		
		if(verifyResult != null && verifyResult.isCoordinateFlag() && verifyResult.isMacFlag()) {
			if(result.isSingleMode()) {//单日志上报才返回免费点
				result.setFreeVerifyResult(verifyResult);
			}
			if(logger.isDebugEnabled()) {
				logger.debug("VerifyResult in FreeLocationsEvaluator is : {}, userId : {}", JacksonUtil.toString(verifyResult), log.getUserId());
			}
			return true;
		}

		return false;
	}
	
}
