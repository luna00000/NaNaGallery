package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.sql.mapper.SelectCommonMapper;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;

/**
 * @author baizhichao
 */
public interface ReadTimeTradeMapper extends SelectCommonMapper<ReadTimeTrade> {

    int addReadTimeTrade(ReadTimeTrade trade);

    ReadTimeTrade getTradeByTradeNo(@Param("tradeNo") String tradeNo);

    int updateReadTimeTradeAsPaid(@Param("tradeId") long tradeId, @Param("payTime") long payTime);

    List<ReadTimeTrade> getByPageQuery(SqlPageQuery sqlPageQuery);

    ReadTimeTrade getBySqlQuery(SqlQuery sqlQuery);

    int updateTradeAsClosed(@Param("tradeId") long tradeId);

    ReadTimeTrade getLastPaidWithholdTrade(@Param("userId") long userId);
}
