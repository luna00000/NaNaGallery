package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeGoodMapper;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;

/**
 * @author baizhichao
 */
@Service
public class LocalReadTimeGoodService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(LocalReadTimeGoodService.class);

    @Autowired
    private ReadTimeGoodMapper readTimeGoodMapper;

    @Autowired
    private NkvService nkvService;

    @SuppressWarnings("unchecked")
    public List<ReadTimeGood> getGoods() {
        String key = keyMaker.make("goods");
        Object obj = nkvService.get(key);
        if (obj instanceof List) {
            return (List<ReadTimeGood>) obj;
        }

        SqlQuery sqlQuery = new SqlQuery().orderDesc("OrderIndex");
        List<ReadTimeGood> goods = readTimeGoodMapper.getGoods(sqlQuery);
        if (!goods.isEmpty()) {
            int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? 1 : DateConstants.SECONDS_PER_MINUTE;
            nkvService.set(key, goods, cacheSeconds);
        }
        return goods;
    }

    public ReadTimeGood getGood(long goodId) {
        List<ReadTimeGood> goods = getGoods();
        for (ReadTimeGood good : goods) {
            if (good.getGoodId() == goodId) {
                return good;
            }
        }
        return null;
    }

    public ReadTimeGood getGood(String itunesId) {
        List<ReadTimeGood> goods = getGoods();
        for (ReadTimeGood good : goods) {
            if (StringUtils.equals(good.getItunesId(), itunesId)) {
                return good;
            }
        }
        return null;
    }
}
