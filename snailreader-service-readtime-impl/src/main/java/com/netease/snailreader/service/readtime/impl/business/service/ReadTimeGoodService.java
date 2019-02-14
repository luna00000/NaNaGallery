package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.FluentIterable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.netease.snailreader.common.component.cache.annotation.CacheKeys;
import com.netease.snailreader.common.component.cache.annotation.MultiCache;
import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeGoodMapper;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeGoodService {

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        @Autowired
        private ReadTimeGoodMapper readTimeGoodMapper;

        @SingleCache(namespace = "goods",
                     key = "'v1'",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public List<ReadTimeGood> getGoods() {
            long time = System.currentTimeMillis();
            SqlQuery sqlQuery = new SqlQuery().whereEquals("Status", 0).and().leftBracket()
                                              .whereLessThanEquals("EndTime", 0).orGreaterThan("EndTime", time)
                                              .rightBracket().orderDesc("OrderIndex");
            return readTimeGoodMapper.selectListNoLimit(sqlQuery);
        }

        @SingleCache(namespace = "goods",
                     key = "#itunesId",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public List<ReadTimeGood> getGoods(String itunesId) {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("ItunesId", itunesId).orderDesc("OrderIndex")
                                              .orderDesc("CreateTime");
            return readTimeGoodMapper.selectListNoLimit(sqlQuery);
        }

        @MultiCache(namespace = "goods_v2",
                    condition = CommonConfig.SPEL.PRODUCT_MODE,
                    expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public Map<Long, ReadTimeGood> getGoodMap(@CacheKeys Collection<Long> goodIds) {
            SqlQuery sqlQuery = new SqlQuery().whereIn("GoodId", goodIds, true);
            return FluentIterable.from(readTimeGoodMapper.selectListNoLimit(sqlQuery))
                                 .uniqueIndex(ReadTimeGood::getGoodId);
        }
    }

    public List<ReadTimeGood> getAvailableGoods() {
        final long time = System.currentTimeMillis();
        return Lists.newArrayList(delegate.getGoods().stream().filter(input -> input.getStartTime() <= time &&
                                                                               (input.getEndTime() <= 0 ||
                                                                                input.getEndTime() > time))
                                          .collect(Collectors.toList()));
    }

    public List<ReadTimeGood> getAvailableGoods(String itunesId) {
        final long time = System.currentTimeMillis();
        return Lists.newArrayList(delegate.getGoods(itunesId).stream().filter(input -> input.getStartTime() <= time &&
                                                                                       (input.getEndTime() <= 0 ||
                                                                                        input.getEndTime() > time))
                                          .collect(Collectors.toList()));
    }

    public ReadTimeGood getGood(long goodId) {
        if (goodId <= 0) {
            return null;
        }
        return getGoodMap(Sets.newHashSet(goodId)).get(goodId);
    }

    public ReadTimeGood getGood(ItunesService.PurchaseInfo purchaseInfo) {
        if (!purchaseInfo.isReadTimeTrade()) {
            return null;
        }

        String itunesId = purchaseInfo.getProductId();
        List<ReadTimeGood> goods = delegate.getGoods(itunesId);
        if (goods.isEmpty()) {
            return null;
        } else if (goods.size() == 1) {
            return goods.get(0);
        }

        long payTime = purchaseInfo.getPayTime();
        for (ReadTimeGood good : goods) {
            if (isEffective(good, payTime)) {
                return good;
            }
        }
        return goods.get(0);
    }

    private boolean isEffective(ReadTimeGood good, long time) {
        return good.getStartTime() < time && (good.getEndTime() <= 0 || good.getEndTime() > time);
    }

    public Map<Long, ReadTimeGood> getGoodMap(Collection<Long> goodIds) {
        if (CollectionUtils.isEmpty(goodIds)) {
            return new HashMap<Long, ReadTimeGood>();
        }
        return Maps.newHashMap(delegate.getGoodMap(goodIds));
    }
}
