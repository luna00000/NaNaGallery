package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.RechargeGood;

/**
 * @author baizhichao
 */
public interface RechargeGoodMapper {

    List<RechargeGood> getGoods(SqlQuery sqlQuery);
}
