package com.netease.snailreader.service.readtime.impl.business.facade.location;

import java.util.Map;

import com.netease.snailreader.service.readtime.impl.entity.free.LocationPoint;

/**
 * 根据客户端上报gps校验商户
 * @author hzwangxinmeng
 *
 */
public interface FreeLocationVertifier {

	void vertify(LocationPoint point, Map<String, Object> result);
}
