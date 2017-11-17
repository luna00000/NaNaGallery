package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.api.entity.pay.CoinGood;

/**
 * @author baizhichao
 */
public interface CoinGoodMapper {

    List<CoinGood> getGoods(@Param("sqlQuery") SqlQuery sqlQuery);
}
