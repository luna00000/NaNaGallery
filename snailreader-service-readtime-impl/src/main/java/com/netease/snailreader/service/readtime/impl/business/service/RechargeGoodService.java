package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
            SqlQuery sqlQuery = new SqlQuery().orderDesc("OrderIndex");
            return rechargeGoodMapper.getGoods(sqlQuery);
        }
    }

    public List<RechargeGood> getGoods() {
        return delegate.getGoods();
    }

    public RechargeGood getGood(long goodId) {
        List<RechargeGood> goods = getGoods();
        for (RechargeGood good : goods) {
            if (good.getRechargeGoodId() == goodId) {
                return good;
            }
        }
        return null;
    }

    public RechargeGood getGood(String itunesId) {
        List<RechargeGood> goods = getGoods();
        for (RechargeGood good : goods) {
            if (StringUtils.equals(good.getItunesId(), itunesId)) {
                return good;
            }
        }
        return null;
    }
}
