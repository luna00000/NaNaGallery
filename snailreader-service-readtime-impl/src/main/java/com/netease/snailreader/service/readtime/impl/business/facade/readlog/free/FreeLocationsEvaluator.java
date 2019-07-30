package com.netease.snailreader.service.readtime.impl.business.facade.readlog.free;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;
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
    protected void evaluateInternal(long userId, List<ReadLog> readLogs, ClientInfo clientInfo, String clientIp,
                                    ReadLogResult result) {
        if (!result.isSingleMode()) {
            //不是单条上报模式，不进行ip校验
            clientIp = null;
        }
        List<FreeVerifyResult> results = verifyFree(readLogs, clientIp);
        for (int i = 0; i < readLogs.size(); i++) {
            FreeVerifyResult verifyResult = results.get(i);
            if (verifyResult != null && verifyResult.isCoordinateFlag() && verifyResult.isMacFlag()) {
                if (logger.isDebugEnabled()) {
                    logger.debug("VerifyResult in FreeLocationsEvaluator is : {}, userId : {}",
                                 JacksonUtil.toString(verifyResult), userId);
                }
                readLogs.get(i).setFree(ReadFreeType.LOCATION_FREE);
                readLogs.get(i).setFreeLocationId(verifyResult.getFreeLocation().getId());
            }
        }

        if (result.isSingleMode()) {//单日志上报才返回免费点
            FreeVerifyResult verifyResult = results.get(0);
            if (verifyResult != null && verifyResult.isCoordinateFlag() && verifyResult.isMacFlag()) {
                result.setFreeVerifyResult(verifyResult);
            }
        }
    }

    private List<FreeVerifyResult> verifyFree(List<ReadLog> readLogs, String clientIp) {
        List<LocationPoint> points = Lists.newLinkedList();
        for (ReadLog readLog : readLogs) {
            LocationPoint point = new LocationPoint();
            point.setLatitude(readLog.getLatitude() == null ? 0 : readLog.getLatitude().doubleValue());
            point.setLongitude(readLog.getLongitude() == null ? 0 : readLog.getLongitude().doubleValue());
            point.setWifiMacAddress(readLog.getWifiMacAddress());

            points.add(point);
        }
        return freeLocationFacade.verifyAll(points, clientIp);
    }
}
