package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.mall.MallOrderRequest;
import com.netease.snailreader.service.readtime.api.exception.MallOrderException;

/**
 * @author xuqiang
 * @since 2019-02-25
 * <p>
 * 商城相关接口
 */
@DubboService
public interface MallService {

    /**
     * 生成新订单
     *
     * <p>
     * 此接口不会检查商品和sku的有效性，也不会验证商品的价格和邮费，请在调用端做好验证
     * @return 内部订单号（非orderNo）
     */
    long createOrder(MallOrderRequest request) throws MallOrderException;
}
