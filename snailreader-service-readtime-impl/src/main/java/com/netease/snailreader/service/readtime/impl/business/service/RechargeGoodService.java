package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RechargeGoodMapper;

/**
 * @author baizhichao
 */
@Service
public class RechargeGoodService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(RechargeGoodService.class);

    @Autowired
    private RechargeGoodMapper rechargeGoodMapper;

    @Autowired
    private NkvService nkvService;

    @SuppressWarnings("unchecked")
    public List<RechargeGood> getGoods() {
        String key = keyMaker.make("goods");
        Object obj = nkvService.get(key);
        if (obj instanceof List) {
            return (List<RechargeGood>) obj;
        }

        SqlQuery sqlQuery = new SqlQuery().orderDesc("OrderIndex");
        List<RechargeGood> goods = rechargeGoodMapper.getGoods(sqlQuery);
        if (!goods.isEmpty()) {
            int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? 1 : DateConstants.SECONDS_PER_MINUTE;
            nkvService.set(key, goods, cacheSeconds);
        }
        return goods;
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
