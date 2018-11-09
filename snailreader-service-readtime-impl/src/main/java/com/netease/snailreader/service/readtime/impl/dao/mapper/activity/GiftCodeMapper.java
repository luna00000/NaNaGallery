package com.netease.snailreader.service.readtime.impl.dao.mapper.activity;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.sql.mapper.UpdateCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.activity.GiftCode;

/**
 * Created On 08/09 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
public interface GiftCodeMapper extends UpdateCommonMapper<GiftCode> {

    int addGiftCode(@Param("activityCode") String activityCode, @Param("code") String code);
}
