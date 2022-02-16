package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.GrantCoinRequest;
import com.netease.snailreader.service.readtime.api.entity.UserCoinExpireInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.BookExchangeInfo;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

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
     * 获取用户某一平台的蜗牛壳信息
     *
     * @param userId   用户id
     * @param platform 平台信息
     * @return 蜗牛壳类型 : 蜗牛壳数量
     */
    Map<Integer, Integer> getPlatformCoinMap(long userId, String platform) throws ReadTimeServiceException;

    /**
     * 获取用户的蜗牛壳信息并根据平台分组
     *
     * @param userId 用户id
     * @return 该用户的平台跟蜗牛壳的映射
     */
    Map<String, Integer> getPlatformCoinMap(long userId) throws ReadTimeServiceException;

    /**
     * 普通蜗牛壳兑换书籍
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
     * 普通蜗牛壳兑换书籍
     *
     * @param userId           用户id
     * @param bookId           待兑换书籍
     * @param originalUseCoins 使用蜗牛壳数（原价）
     * @param finalUseCoins    最终使用蜗牛壳数（剔除折扣后的价格）
     * @param platform         客户端平台
     * @param deviceId         客户端设备id
     */
    @Deprecated
    void exchangeBook(long userId, long bookId, int originalUseCoins, int finalUseCoins, String platform,
                      String deviceId) throws ReadTimeServiceException;

    /**
     * 普通蜗牛壳兑换书籍
     *
     * @param userId            用户id
     * @param bookExchangeInfos 待兑换书籍信息
     * @param platform          客户端平台
     * @param deviceId          客户端设备id
     */
    void exchangeBook(long userId, List<BookExchangeInfo> bookExchangeInfos, String platform,
                      String deviceId) throws ReadTimeServiceException;

    /**
     * 蜗牛壳兑换或赠送书籍(赠送书籍时，bookExchangeInfo.finalUseCoins为0，此时platform可为null)
     *
     * @param userId            用户id
     * @param bookExchangeInfos 待兑换书籍信息
     * @param platform          客户端平台
     * @param deviceId          客户端设备id
     * @param exchangeType      兑换类型 see BookExchangeType
     */
    void exchangeBook(long userId, List<BookExchangeInfo> bookExchangeInfos, String platform, String deviceId,
                      int exchangeType) throws ReadTimeServiceException;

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
     * @param platform           客户端平台
     * @param deviceId           客户端设备id
     */
    @Deprecated
    void exchangeBookOfGivingAway(String activityCode, Integer days, Integer money, String tradeNo, Integer buyType,
                                  Integer userActivityStatus, Long userId, List<Long> bookIds, Integer exchangeType,
                                  String platform, String deviceId) throws ReadTimeServiceException;

    /**
     * 活动兑换电子书
     *
     * @param userId                用户id
     * @param bookExchangeInfos     待兑换书籍信息
     * @param platform              客户端平台
     * @param deviceId              客户端设备id
     * @param exchangeType          兑换类型 see BookExchangeType
     * @param activityCode          活动号
     * @param activityExtraInfo     用户活动记录的额外信息，会持久化到用户活动记录表
     * @param userActivityRelatedId 用户活动记录的关联id
     * @param userActivityStatus    用户活动记录状态
     */
    void exchangeBookOfActivity(Long userId, List<BookExchangeInfo> bookExchangeInfos, String platform, String deviceId,
                                Integer exchangeType, String activityCode, Map<String, Object> activityExtraInfo,
                                String userActivityRelatedId,
                                Integer userActivityStatus) throws ReadTimeServiceException;

    /**
     * 获取所有的蜗牛壳商品（当前时间段有效），客户端需根据场景过滤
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
     * 获取商品列表
     *
     * @param goodIds 商品id列表
     * @return 商品信息列表
     */
    Map<Long, CoinGood> getGoodMap(Collection<Long> goodIds);

    /**
     * 余额购买蜗牛壳
     *
     * @param userId   用户id
     * @param good     蜗牛壳商品信息
     * @param platform 客户端平台
     * @param deviceId 客户端设备id
     */
    void buy(long userId, CoinGood good, String platform, String deviceId) throws ReadTimeServiceException;

    /**
     * 共读赠送蜗牛壳
     *
     * @param userId      用户id
     * @param shareReadId 共读id
     * @param gainCoins   赠送蜗牛壳
     * @param platform    平台
     * @param deviceId    设备id
     */
    void addShareReadUserCoin(long userId, long shareReadId, int gainCoins, String platform,
                              String deviceId) throws ReadTimeServiceException;

    /**
     * 首次共读结束免费赠送电子书
     *
     * @param userId      用户id
     * @param shareReadId 共读id
     * @param bookId      赠送的bookId
     * @param platform    平台
     * @param deviceId    设备id
     */
    void addShareReadFreeBook(long userId, long shareReadId, long bookId, String platform,
                              String deviceId) throws ReadTimeServiceException;

    /**
     * 用户蜗牛壳迁移
     *
     * @param fromUserId 迁出的用户id
     * @param toUserId   迁入的用户id
     */
    void transferCoin(long fromUserId, long toUserId) throws ReadTimeServiceException;

    /**
     * 用户兑换书籍复制
     *
     * @param fromUserId 迁出的用户id
     * @param toUserId   迁入的用户id
     * @param platform   平台
     */
    void copyExchange(long fromUserId, long toUserId, String platform) throws ReadTimeServiceException;

    /**
     * 后台增减用户蜗牛壳
     *
     * @param taskId     增减任务的主键id
     * @param userId     操作的用户id
     * @param grantCoins 增减的蜗牛壳数量，负数为扣除
     * @param operator   操作人
     * @param remark     操作理由
     */
    void grantFreeCoins(long taskId, long userId, int grantCoins, String operator, String remark,
                        String message) throws ReadTimeServiceException;

    /**
     * 后台增减用户蜗牛壳
     */
    void grantFreeCoins(GrantCoinRequest request) throws ReadTimeServiceException;

    /**
     * 获取用户即将过期的蜗牛壳信息
     *
     * @param userId   用户id
     * @param platform 蜗牛壳平台
     */
    UserCoinExpireInfo getUserCoinExpireInfo(long userId, String platform);
}
