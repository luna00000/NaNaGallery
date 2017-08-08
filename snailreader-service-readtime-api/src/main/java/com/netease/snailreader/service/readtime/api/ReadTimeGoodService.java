package com.netease.snailreader.service.readtime.api;

import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * @author baizhichao
 */
@DubboService
public interface ReadTimeGoodService {

    /**
     * 获取所有的时长商品，客户端需根据场景过滤
     *
     * @return 时长商品列表
     */
    List<ReadTimeGood> getGoods() throws ReadTimeServiceException;

    /**
     * 获取指定商品id的商品信息
     *
     * @param goodId 商品id
     * @return 商品信息
     */
    ReadTimeGood getGood(long goodId) throws ReadTimeServiceException;
}
