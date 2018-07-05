package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.base.Predicate;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.Lists;
import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RechargeGoodMapper;

/**
 * @author baizhichao
 */
@Service
public class RechargeGoodService {

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        @Autowired
        private RechargeGoodMapper rechargeGoodMapper;

        @SingleCache(namespace = "goods",
                     key = "'v1'",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public List<RechargeGood> getGoods() {
            long time = System.currentTimeMillis();
            SqlQuery sqlQuery = new SqlQuery().whereEquals("Status", 0).and().leftBracket()
                                              .whereLessThanEquals("EndTime", 0).orGreaterThan("EndTime", time)
                                              .rightBracket().orderDesc("OrderIndex");
            return rechargeGoodMapper.selectListNoLimit(sqlQuery);
        }

        @SingleCache(namespace = "good",
                     key = "#goodId",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public RechargeGood getGood(long goodId) {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("RechargeGoodId", goodId);
            return rechargeGoodMapper.selectOne(sqlQuery);
        }

        @SingleCache(namespace = "goods",
                     key = "#itunesId",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public List<RechargeGood> getGoods(String itunesId) {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("ItunesId", itunesId).orderDesc("OrderIndex")
                                              .orderDesc("CreateTime");
            return rechargeGoodMapper.selectListNoLimit(sqlQuery);
        }
    }

    public List<RechargeGood> getAvailableGoods() {
        final long time = System.currentTimeMillis();
        return Lists.newArrayList(FluentIterable.from(delegate.getGoods()).filter(new Predicate<RechargeGood>() {
            @Override
            public boolean apply(RechargeGood input) {
                return input.getStartTime() <= time && (input.getEndTime() <= 0 || input.getEndTime() > time);
            }
        }));
    }

    public RechargeGood getGood(long goodId) {
        if (goodId <= 0) {
            return null;
        }
        return delegate.getGood(goodId);
    }

    public RechargeGood getGood(ItunesService.PurchaseInfo purchaseInfo) {
        if (!purchaseInfo.isRechargeTrade()) {
            return null;
        }

        String itunesId = purchaseInfo.getProductId();
        List<RechargeGood> goods = delegate.getGoods(itunesId);
        if (goods.isEmpty()) {
            return null;
        } else if (goods.size() == 1) {
            return goods.get(0);
        }

        long payTime = purchaseInfo.getPayTime();
        for (RechargeGood good : goods) {
            if (isEffective(good, payTime)) {
                return good;
            }
        }
        return goods.get(0);
    }

    private boolean isEffective(RechargeGood good, long time) {
        return good.getStartTime() < time && (good.getEndTime() <= 0 || good.getEndTime() > time);
    }
}
