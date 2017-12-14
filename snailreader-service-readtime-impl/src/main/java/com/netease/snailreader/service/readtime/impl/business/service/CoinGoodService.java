package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.CoinGoodMapper;

/**
 * @author baizhichao
 */
@Service
public class CoinGoodService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(CoinGoodService.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private CoinGoodMapper coinGoodMapper;

    @SuppressWarnings("unchecked")
    public List<CoinGood> getGoods() {
        String key = keyMaker.make("goods");
        Object obj = nkvService.get(key);
        if (obj instanceof List) {
            return (List<CoinGood>) obj;
        }

        SqlQuery sqlQuery = new SqlQuery().orderDesc("OrderIndex");
        List<CoinGood> goods = coinGoodMapper.getGoods(sqlQuery);
        if (!goods.isEmpty()) {
            int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? 1 : DateConstants.SECONDS_PER_MINUTE;
            nkvService.set(key, goods, cacheSeconds);
        }
        return goods;
    }

    public CoinGood getGood(long goodId) {
        List<CoinGood> goods = getGoods();
        for (CoinGood good : goods) {
            if (good.getCoinGoodId() == goodId) {
                return good;
            }
        }
        return null;
    }
}
