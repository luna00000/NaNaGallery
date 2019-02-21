package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderRequest;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanOrderResponse;
import com.netease.snailreader.service.readtime.api.entity.mall.yanxuan.YanXuanSku;

/**
 * @author baizhichao
 */
@DubboService
public interface YanXuanService {

    YanXuanSku getSkuInfo(String skuId);

    YanXuanOrderResponse addOrder(YanXuanOrderRequest request);
}
