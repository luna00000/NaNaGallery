package com.netease.snailreader.service.readtime.impl.business.service.activity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.service.readtime.impl.dao.mapper.activity.GiftCodeMapper;

/**
 * Created On 08/09 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class GiftCodeService {

    @Autowired
    private GiftCodeMapper giftCodeMapper;

    public void updateUsedCount(String code, int by) {
        SqlUpdate sqlUpdate = new SqlUpdate();
        sqlUpdate.whereEquals("Code", code).setLiteral("UsedCount", "UsedCount + " + by)
                 .setLiteral("UpdateTime", "unix_timestamp()*1000");
        giftCodeMapper.update(sqlUpdate, null);
    }
}
