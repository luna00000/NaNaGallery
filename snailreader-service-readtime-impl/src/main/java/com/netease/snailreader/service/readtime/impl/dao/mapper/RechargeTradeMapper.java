package com.netease.snailreader.service.readtime.impl.dao.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.entity.trade.RechargeTrade;

/**
 * @author baizhichao
 */
public interface RechargeTradeMapper {

    int addRechargeTrade(RechargeTrade trade);

    RechargeTrade getTradeByRechargeId(@Param("rechargeId") long rechargeId);

    RechargeTrade getTradeByRechargeNo(@Param("rechargeNo") String rechargeNo);

    int updateRechargeTradeAsPaid(@Param("rechargeId") long rechargeId, @Param("payTime") long payTime);

    int updateRechargeTradeAsRefund(@Param("rechargeId") long rechargeId);

    List<RechargeTrade> getByPageQuery(SqlPageQuery sqlPageQuery);

    int updateTradeAsClosed(@Param("rechargeId") long rechargeId);
}
