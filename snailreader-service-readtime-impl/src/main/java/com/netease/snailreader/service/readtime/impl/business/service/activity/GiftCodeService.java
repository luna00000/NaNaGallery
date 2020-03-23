package com.netease.snailreader.service.readtime.impl.business.service.activity;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.activity.GiftCodeMapper;

/**
 * Created On 08/09 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class GiftCodeService {
    private static final KeyMaker keymaker = KeyMakerFactory.getKeyMaker(GiftCodeService.class);

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private GiftCodeMapper giftCodeMapper;

    public void updateUsedCount(String code, int by) {
        SqlUpdate sqlUpdate = new SqlUpdate();
        sqlUpdate.whereEquals("Code", code).setLiteral("UsedCount", "UsedCount + " + by)
                 .setLiteral("UpdateTime", "unix_timestamp()*1000");
        giftCodeMapper.update(sqlUpdate, null);
    }

    public String newGiftCode(String activityCode) {
        for (int i = 0; i < 10; i++) {
            String giftCode = RandomStringUtils
                    .random(10, "1234567890abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ");
            if (kvService.getLock(keymaker.make("giftCodeLock", giftCode), DateConstants.SECONDS_PER_MINUTE)) {
                int count = addGiftCode(activityCode, giftCode);
                if (count == 1) {
                    return giftCode;
                }
            }
        }
        return null;
    }

    private int addGiftCode(String activityCode, String code) {
        return giftCodeMapper.addGiftCode(activityCode, code);
    }
}
