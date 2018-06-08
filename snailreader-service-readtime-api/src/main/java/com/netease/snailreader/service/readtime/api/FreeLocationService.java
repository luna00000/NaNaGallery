package com.netease.snailreader.service.readtime.api;

import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;

@DubboService
public interface FreeLocationService {

	/**
	 * 获取全部有效免费看地址列表
	 * 
	 * @return 免费看地址列表
	 */
	List<FreeLocation> getLocations();
}
