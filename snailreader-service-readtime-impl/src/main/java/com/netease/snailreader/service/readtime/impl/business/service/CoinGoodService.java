package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

        @SingleCache(namespace = "good",
                     key = "#goodId",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE)
        public CoinGood getGood(long goodId) {
            SqlQuery sqlQuery = new SqlQuery().whereEquals("CoinGoodId", goodId);
            return coinGoodMapper.selectOne(sqlQuery);
        }
    }

    public List<CoinGood> getAvailableGoods() {
        return delegate.getGoods();
    }

    public CoinGood getGood(long goodId) {
        if (goodId <= 0) {
            return null;
        }
        return delegate.getGood(goodId);
    }
}
