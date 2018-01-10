package com.netease.snailreader.service.readtime.api;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

import java.util.List;
import java.util.Map;

/**
 * @author baizhichao
 */
@DubboService
public interface UserCoinService {

    /**
     * 获取用户某一平台的蜗牛壳信息
     *
     * @param userId   用户id
     * @param platform 平台信息
     * @return 蜗牛壳数量
     */
    int getPlatformCoin(long userId, String platform) throws ReadTimeServiceException;

    /**
     * 获取用户的蜗牛壳信息并根据平台分组
     *
     * @param userId 用户id
     * @return 该用户的平台跟蜗牛壳的映射
     */
    Map<String, Integer> getPlatformCoinMap(long userId) throws ReadTimeServiceException;

    /**
     * 蜗牛壳兑换书籍
     *
     * @param userId   用户id
     * @param bookId   待兑换书籍
     * @param useCoins 使用蜗牛壳数
     * @param platform 客户端平台
     * @param deviceId 客户端设备id
     */
    @Deprecated
    void exchangeBook(long userId, long bookId, int useCoins, String platform,
                      String deviceId) throws ReadTimeServiceException;

    /**
     * 蜗牛壳兑换书籍
     *
     * @param userId           用户id
     * @param bookId           待兑换书籍
     * @param originalUseCoins 使用蜗牛壳数（原价）
     * @param finalUseCoins    最终使用蜗牛壳数（剔除折扣后的价格）
     * @param platform         客户端平台
     * @param deviceId         客户端设备id
     */
    void exchangeBook(long userId, long bookId, int originalUseCoins, int finalUseCoins, String platform,
                      String deviceId) throws ReadTimeServiceException;

    /**
     * 买时长赠送电子书的兑换电子书
     *
     * @param activityCode       活动号
     * @param days               购买时长的天数
     * @param money              购买时长花费的金额
     * @param tradeNo            订单号
     * @param buyType            购买类型 1 ：人民币直接购买   ,  2:钱包余额购买
     * @param userActivityStatus 用户活动状态
     * @param userId             用户id
     * @param bookIds            待兑换书籍Id列表
     * @param exchangeType       兑换类型 see BookExchangeType
     * @param useCostCoins       使用成本的蜗牛壳数量
     * @param finalUseCoins      最终使用蜗牛壳数（剔除折扣后的价格）
     * @param platform           客户端平台
     * @param deviceId           客户端设备id
     */
    void exchangeBookOfGivingAway(String activityCode, Integer days, Integer money, String tradeNo, Integer buyType, Integer userActivityStatus,
                                  Long userId, List<Long> bookIds, Integer exchangeType, Integer useCostCoins, Integer finalUseCoins, String platform,
                                  String deviceId) throws ReadTimeServiceException;

    /**
     * 获取所有的蜗牛壳商品，客户端需根据场景过滤
     *
     * @return 蜗牛壳商品列表
     */
    List<CoinGood> getGoods() throws ReadTimeServiceException;

    /**
     * 获取指定商品id的商品信息
     *
     * @param goodId 商品id
     * @return 商品信息
     */
    CoinGood getGood(long goodId) throws ReadTimeServiceException;

    /**
     * 余额购买蜗牛壳
     *
     * @param userId   用户id
     * @param good     蜗牛壳商品信息
     * @param platform 客户端平台
     * @param deviceId 客户端设备id
     */
    void buy(long userId, CoinGood good, String platform, String deviceId) throws ReadTimeServiceException;
}
