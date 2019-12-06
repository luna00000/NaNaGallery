package com.netease.snailreader.service.readtime.api;

import java.io.IOException;
import java.util.List;

import com.netease.comic.commons.dubbo.annotation.DubboService;
import com.netease.snailreader.service.readtime.api.entity.reward.CashOutRequest;
import com.netease.snailreader.service.readtime.api.entity.reward.RewardRequest;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

@DubboService
public interface UserRewardService {

    /**
     * 获取用户分销收益余额
     *
     * @param userId 用户id
     * @return 分销收益余额
     */
    int getBalance(long userId) throws ReadTimeServiceException;

    /**
     * 添加用户共读收益
     *
     * @param rewardRequest 请求参数
     * @return 是否添加成功
     */
    boolean addShareReadReward(RewardRequest rewardRequest);

    /**
     * 同时发放多份收益（同一个事物）
     *
     * @return 是否添加成功
     */
    boolean addRewards(List<RewardRequest> requests);

    /**
     * 统一发放用户当日荐书收益
     *
     * @param userId  用户id
     * @param dayTime 日期
     * @return 是否添加成功
     */
    boolean addBookReward(long userId, int dayTime);

    /**
     * 获取用户提现已到账金额
     *
     * @param userId 用户id
     */
    int cashOutMoney(long userId);

    /**
     * 获取用户提现审核中金额
     *
     * @param userId 用户id
     */
    int pendingMoney(long userId);

    /**
     * 发起提现申请，调用方需控制好发起频率与条件
     *
     * @param request 请求参数
     */
    long applyCashOut(CashOutRequest request);

    /**
     * 通过提现申请
     *
     * @param cashOutId 提现id
     * @param realName  真实姓名
     * @param operator  操作人
     */
    boolean passCashOut(long cashOutId, String realName, String operator);

    /**
     * 驳回提现申请
     *
     * @param cashOutId 提现id
     * @param operator  操作人
     * @param remark    驳回理由
     * @param message   私信通知文案
     */
    boolean rejectCashOut(long cashOutId, String operator, String remark, String message) throws IOException;

    /**
     * 发放嫌疑违规收益
     *
     * @param id       违规记录id
     * @param operator 操作人
     * @param remark   操作记录
     */
    boolean passCheat(long id, String operator, String remark);

    /**
     * 清空违规收益
     *
     * @param id       违规记录id
     * @param operator 操作人
     * @param remark   操作记录
     */
    void clearCheat(long id, String operator, String remark);

    /**
     * 撤销违规判定重新发放收益
     *
     * @param id       违规记录id
     * @param operator 操作人
     * @param remark   操作记录
     * @param message  复核私信
     */
    boolean revertCheat(long id, String operator, String remark, String message) throws IOException;

    /**
     * 撤销违规判定-维持原判
     *
     * @param id       违规记录id
     * @param operator 操作人
     * @param remark   操作记录
     * @param message  复核私信
     */
    void keepCheat(long id, String operator, String remark, String message) throws IOException;

    /**
     * 人工线下汇款结算
     *
     * @param cashOutId 提现id
     * @param operator  操作人
     */
    void settleCashOut(long cashOutId, String operator);
}
