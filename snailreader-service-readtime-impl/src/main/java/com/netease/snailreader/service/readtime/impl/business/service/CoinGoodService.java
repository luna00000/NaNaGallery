package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.base.Function;
import com.google.common.collect.FluentIterable;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.netease.snailreader.common.component.cache.annotation.CacheKeys;
import com.netease.snailreader.common.component.cache.annotation.MultiCache;
import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.CoinGoodMapper;

/**
 * @author baizhichao
 */
@Service
public class CoinGoodService {

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        @Autowired
        private CoinGoodMapper coinGoodMapper;

        @SingleCache(namespace = "goods",
                     key = "'v1'",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public List<CoinGood> getGoods() {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("Status", 0).orderDesc("OrderIndex");
            return coinGoodMapper.selectListNoLimit(sqlQuery);
        }
  
        @MultiCache(namespace = "goods_v2",
                    condition = CommonConfig.SPEL.PRODUCT_MODE,
                    expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public Map<Long, CoinGood> getGoodMap(@CacheKeys Collection<Long> goodIds) {
            SqlQuery sqlQuery = new SqlQuery().whereIn("CoinGoodId", goodIds, true);
            return FluentIterable.from(coinGoodMapper.selectListNoLimit(sqlQuery)).uniqueIndex(new Function<CoinGood, Long>() {
                @Override
                public Long apply(CoinGood input) {
                    return input.getCoinGoodId();
                }
            });
        }
    }

    public List<CoinGood> getAvailableGoods() {
        return delegate.getGoods();
    }

    public CoinGood getGood(long goodId) {
        if (goodId <= 0) {
            return null;
        }
        return getGoodMap(Sets.newHashSet(goodId)).get(goodId);
    }

    public Map<Long, CoinGood> getGoodMap(Collection<Long> goodIds) {
        if(CollectionUtils.isEmpty(goodIds)) {
            return new HashMap<Long, CoinGood>();
        }
        return Maps.newHashMap(delegate.getGoodMap(goodIds));
    }
}
