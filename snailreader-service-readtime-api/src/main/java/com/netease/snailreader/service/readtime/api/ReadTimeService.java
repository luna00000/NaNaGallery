package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.Map;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.pay.BuyReadTimeRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.OutBuyRequest;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface ReadTimeService {

    /**
     * 添加APP计时类型时长
     *
     * @param userId    用户id
     * @param gainTimes 获取时长时间，单位秒
     * @param gainWay   获取时长方式
     * @param nowTime   当前时间
     * @param relatedId 获取时长关联id
     * @param platform  时长使用平台
     * @param deviceId  获取时长的设备id
     * @param startTime 时长有效期-起始时间
     * @param endTime   时长有效期-截止时间
     */
    void addCountDownReadTime(long userId, int gainTimes, int gainWay, long nowTime, String relatedId, String platform,
                              String deviceId, long startTime, long endTime) throws ReadTimeServiceException;

    /**
     * 添加APP截止类型时长
     *
     * @param userId    用户id
     * @param days      获取时长时间，单位天
     * @param gainWay   获取时长方式
     * @param nowTime   当前时间
     * @param relatedId 获取时长关联id
     * @param platform  时长使用平台
     * @param deviceId  获取时长的设备id
     */
    void addDeadLineReadTime(long userId, int days, int gainWay, long nowTime, String relatedId, String platform,
                             String deviceId) throws ReadTimeServiceException;

    /**
     * 赠送APP截止类型时长
     *
     * @param userIds  用户id集合
     * @param days     获取时长时间，单位天
     * @param operator 操作者信息
     * @param remark   赠送备注
     */
    @Deprecated
    void grantDeadLineReadTime(Collection<Long> userIds, int days, String operator,
                               String remark) throws ReadTimeServiceException;

    /**
     * 后台赠送APP截止类型时长
     *
     * @param taskId   增减任务的主键id
     * @param userId   操作的用户id
     * @param days     增减的天数，负数为扣除
     * @param operator 操作人
     * @param remark   操作理由
     * @param message  私信
     */
    void grantDeadLineReadTime(long taskId, long userId, int days, String operator, String remark,
                               String message) throws ReadTimeServiceException;

    /**
     * 后台赠送计时类型时长
     *
     * @param taskId   增减任务的主键id
     * @param userId   操作的用户id
     * @param seconds  增减的秒数
     * @param operator 操作人
     * @param remark   操作理由
     * @param message  私信
     */
    void grantCountDownReadTime(long taskId, long userId, int seconds, String operator, String remark, String message);

    /**
     * 获取APP计时类型时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 获取时长的当前时间
     * @return 返回当前用户对应nowTime所在当天的所有计时类型时长，单位秒
     */
    int getCountDownReadTime(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP截止型时长的截止日期
     *
     * @param userId 获取时长的用户id
     * @return 返回当前用户截止型时长的截止时间戳，如果没有记录则返回0
     */
    long getDeadLineReadTime(long userId) throws ReadTimeServiceException;

    /**
     * 获取用户APP截止型时长的截止日期
     *
     * @param userIds 获取时长的用户id
     * @return 返回 Map(userId -> deadLineEndTime) ,其中 deadLineEndTime 是用户截止型时长的截止时间戳，如果没有记录则返回0
     */
    Map<Long, Long> getDeadLineReadTime(Collection<Long> userIds) throws ReadTimeServiceException;

    /**
     * 获取用户APP今日剩余可用阅读时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日剩余可用阅读时长（秒）
     */
    int getLeftDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP今日已读字数
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日已读字数（个）
     */
    int getDayReadWords(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP今日已读时长
     *
     * @param userId  获取时长的用户id
     * @param nowTime 当前时间
     * @return 返回用户今日已读（秒）
     */
    int getDayReadTimes(long userId, long nowTime) throws ReadTimeServiceException;

    /**
     * 获取用户APP所有产生的阅读时长（非有效阅读时长，不包含复制的时长）
     *
     * @param userId 用户id
     * @return 用户的阅读时长（秒）
     */
    int getTotalReadTimes(long userId) throws ReadTimeServiceException;

    /**
     * 获取用户所有复制的阅读时长（非有效阅读时长）
     *
     * @param userId 用户id
     * @return 用户的阅读时长（秒）
     */
    int getTotalLegacyReadTimes(long userId) throws ReadTimeServiceException;

    /**
     * 获取用户APP所有产生的阅读时长（非有效阅读时长，包含复制的时长）
     *
     * @param userId 用户id
     * @return 用户的阅读时长（秒）
     */
    int getTotalReadTimesWithLegacy(long userId) throws ReadTimeServiceException;

    /**
     * 用户阅读历史复制（只复制总的阅读时间）
     *
     * @param fromUserId 迁出的用户id
     * @param toUserId   迁入的用户id
     */
    void copyLegacyReadTimes(long fromUserId, long toUserId) throws ReadTimeServiceException;

    /**
     * 用户可用阅读时长迁移
     *
     * @param fromUserId 迁出的用户id
     * @param toUserId   迁入的用户id
     */
    void transferExpireReadTimes(long fromUserId, long toUserId) throws ReadTimeServiceException;

    /**
     * 余额购买时长
     *
     * @param userId   用户id
     * @param good     时长商品信息
     * @param platform 客户端平台
     * @param deviceId 客户端设备id
     * @param isUnlock 是否为正文内解锁时长
     * @param autoBuy  是否自动购买
     */
    void buy(long userId, ReadTimeGood good, String platform, String deviceId, boolean isUnlock,
             boolean autoBuy) throws ReadTimeServiceException;

    /**
     * 余额购买时长
     *
     * @param request 购买时长请求
     */
    String buy(BuyReadTimeRequest request) throws ReadTimeServiceException;

    /**
     * OpenApi购买时长
     *
     * @param partnerId  合作id
     * @param outTradeNo 外部订单号
     * @param userId     蜗牛用户id
     * @param money      价格
     * @param amount     数量
     * @param days       天数
     * @param goodId     商品id
     * @param payTime    支付时间
     */
    void outBuy(String partnerId, String outTradeNo, long userId, int money, int amount, int days, long goodId,
                long payTime);

    /**
     * OpenApi购买/发放时长
     * <p>
     * 延迟发放时用户id设为0
     * 对于没有固定goodId的订单，goodId的值传0，如果商品类型是时长，则amount传会员天数
     *
     * @param request 购买请求
     */
    void outBuy(OutBuyRequest request);

    /**
     * OpenApi延迟发放
     *
     * @param userId 用户id
     * @param mobile 用户手机号
     * @return 发放天数
     */
    int outBuyPostpone(long userId, String mobile);
}