package com.netease.snailreader.service.readtime.impl.business.facade.location;

import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;
import com.netease.snailreader.service.readtime.impl.constant.FreeLocationType;
import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

/**
 * 根据客户端上报gps校验商户
 *
 * @author hzwangxinmeng
 */
public interface FreeLocationVerifier {

    FreeLocationType supportFreeType();

    FreeVerifyResult verify(LocationPoint point, String clientIp, FreeLocation location);
}
