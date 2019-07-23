package com.netease.snailreader.service.readtime.api;

import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.free.FreeLocation;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyRequest;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;

@DubboService
public interface FreeLocationService {

    /**
     * 获取全部有效免费看地址列表
     *
     * @return 免费看地址列表
     */
    List<FreeLocation> getLocations();

    /**
     * 根据客户端上报坐标及mac地址，判断是否能够免费阅读
     */
    FreeVerifyResult verify(String location);

    /**
     * 根据客户端上报坐标及mac地址，判断是否能够免费阅读
     *
     * @param request 验证请求
     */
    FreeVerifyResult verify(FreeVerifyRequest request);
}
