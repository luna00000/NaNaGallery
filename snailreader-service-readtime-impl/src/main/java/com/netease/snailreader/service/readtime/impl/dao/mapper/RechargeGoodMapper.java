package com.netease.snailreader.service.readtime.impl.dao.mapper;

import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.common.ext.mybatis.annotation.Table;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;

/**
 * @author baizhichao
 */
@Table("RechargeGood")
public interface RechargeGoodMapper extends SelectCommonMapper<RechargeGood> {
}
