package com.netease.snailreader.service.readtime.impl.task;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.task.ScheduledTask;
import com.netease.snailreader.service.common.api.YunXinService;
import com.netease.snailreader.service.readtime.impl.business.service.IapBindService;
import com.netease.snailreader.service.readtime.impl.business.service.UserService;
import com.netease.snailreader.service.readtime.impl.business.service.withhold.UserWithholdGoodService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PayContract;
import com.netease.snailreader.service.readtime.impl.entity.IapBind;
import com.netease.snailreader.service.readtime.impl.entity.User;
import com.netease.snailreader.service.readtime.impl.entity.withhold.UserWithholdGood;

/**
 * 自动订阅扣款前提醒
 *
 * @author baizhichao
 */
@Component
public class AutoRenewNotifyTask {

    private final Logger logger = LoggerFactory.getLogger("PAY");

    private final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(getClass());

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private IapBindService iapBindService;

    @Autowired
    private UserWithholdGoodService userWithholdGoodService;

    @Autowired
    private UserService userService;

    @Autowired
    private YunXinService yunXinService;

    @ScheduledTask
    @Scheduled(cron = "0 0 * * * ?")
    public void appleIapNotify() {
        if (CommonConfig.DEV_MODE) {
            return;
        }

        DateTime now = DateTime.now();
        long fromTime = now.plusDays(5).getMillis();
        long endTime = now.plusDays(5).plusHours(2).getMillis();

        long id = 0;
        int limit = 500;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, limit);
            sqlPageQuery.setPageLimit(false);
            sqlPageQuery.whereGreaterThan("Id", id).andEquals("Status", 0).andGreaterThanEquals("expireTime", fromTime)
                        .andLessThan("expireTime", endTime).orderAsc("Id");
            List<IapBind> iapBinds = iapBindService.getByPageQuery(sqlPageQuery);
            if (iapBinds.size() == 0) {
                break;
            }

            Set<Long> userIds = iapBinds.stream().map(IapBind::getBindUserId).collect(Collectors.toSet());
            Map<Long, User> userMap = userService.getUserMap(userIds);
            for (IapBind iapBind : iapBinds) {
                try {
                    sendNotify(userMap.get(iapBind.getBindUserId()), true);
                } catch (Exception e) {
                    logger.error("send auto renew notify error, userId:{}", iapBind.getBindUserId(), e);
                }
            }

            if (iapBinds.size() < limit) {
                break;
            }
            id = iapBinds.get(iapBinds.size() - 1).getId();
        }
    }

    private void sendNotify(User user, boolean ios) throws IOException {
        String key = keyMaker.make("notifyLock", user.getUserId() + "-" + ios);
        if (!kvService.getLock(key, DateConstants.SECONDS_PER_HOUR * 2)) {
            return;
        }
        String msg = ios ? "亲爱的用户，您的自动续费还有五天到期，系统会在订阅周期到期前24小时内扣费，在此之前您可以在手机系统「设置」＞「Apple ID」＞「订阅」进行退订操作。如已退订，请忽略。"
                         : "亲爱的用户，您的自动续费还有五天到期，系统会在订阅周期到期前24小时内扣费，在此之前您可以在微信/支付宝取消自动续费服务。如已取消，请忽略。";
        yunXinService.sendMessage(CommonConfig.UserId.UUID_WXN, user.getUuid(), msg);

        logger.info("send auto renew notify, userId:{}, msg:{}", user.getUserId(), msg);
    }

    @ScheduledTask
    @Scheduled(cron = "0 0 * * * ?")
    public void withholdPayNotify() {
        if (CommonConfig.DEV_MODE) {
            return;
        }

        DateTime now = DateTime.now();
        long fromTime = now.plusDays(5).getMillis();
        long endTime = now.plusDays(5).plusHours(2).getMillis();

        long id = 0;
        int limit = 500;
        while (true) {
            SqlPageQuery sqlPageQuery = new SqlPageQuery(1, limit)
                    .whereEquals("status", PayContract.GoodStatus.VALID.getIntValue())
                    .andGreaterThanEquals("nextWithholdTime", fromTime).andLessThan("nextWithholdTime", endTime)
                    .andGreaterThan("id", id).orderAsc("id");

            Map<Long, UserWithholdGood> withholds = userWithholdGoodService.getRechargeableGoodMap(sqlPageQuery);
            if (withholds.size() <= 0) {
                break;
            }

            Set<Long> userIds = withholds.values().stream().map(UserWithholdGood::getUserId)
                                         .collect(Collectors.toSet());
            Map<Long, User> userMap = userService.getUserMap(userIds);
            for (UserWithholdGood withhold : withholds.values()) {
                try {
                    sendNotify(userMap.get(withhold.getUserId()), false);
                } catch (Exception e) {
                    logger.error("send auto renew notify error, userId:{}", withhold.getUserId(), e);
                }
            }

            id = getMaxId(withholds.values());
        }
    }

    private long getMaxId(Collection<UserWithholdGood> goods) {
        long maxId = Integer.MIN_VALUE;
        for (UserWithholdGood good : goods) {
            if (good.getId() > maxId) {
                maxId = good.getId();
            }
        }
        return maxId;
    }
}
