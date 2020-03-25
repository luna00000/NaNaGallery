package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.component.util.Pair;
import com.netease.snailreader.common.component.util.Pairs;
import com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeTradeLongLongPairMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.trade.ReadTimeTrade;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeTradeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadTimeTradeService.class);

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private ReadTimeTradeMapper readTimeTradeMapper;

    @Autowired
    private ReadTimeTradeLongLongPairMapper readTimeTradeLongLongPairMapper;

    public void addReadTimeTrade(ReadTimeTrade trade) {
        String key = keyMaker.make("uniqueTradeNo", trade.getTradeNo());
        if (!kvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
            throw new IllegalStateException("tradeNo exists, tradeNo:" + trade.getTradeNo());
        }
        readTimeTradeMapper.addReadTimeTrade(trade);
    }

    public ReadTimeTrade getTradeByTradeNo(String tradeNo) {
        return readTimeTradeMapper.getTradeByTradeNo(tradeNo);
    }

    /**
     * 不建议直接调用，因为有一些额外的工作需要完成<br>
     * 完整的过程参考 {@link ReadTimeFacade#updateReadTimeTradeAsPaid(ReadTimeTrade, Payment, long)}
     */
    @Deprecated
    public void updateReadTimeTradeAsPaid(long tradeId, long payTime) {
        int count = readTimeTradeMapper.updateReadTimeTradeAsPaid(tradeId, payTime);
        if (count != 1) {
            throw new IllegalStateException("update trade as paid error, tradeId:" + tradeId);
        }
    }

    public List<ReadTimeTrade> getByPageQuery(SqlPageQuery sqlPageQuery) {
        return readTimeTradeMapper.getByPageQuery(sqlPageQuery);
    }

    public int updateTradeAsClosed(long tradeId) {
        return readTimeTradeMapper.updateTradeAsClosed(tradeId);
    }

    public Map<Long, Long> getUnconfirmedWithholdTradeMap(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        SqlQuery sqlQuery = new SqlQuery().columns("UserId as First", "max(CreateTime) as Second")
                                          .whereEquals("TradeStatus", TradeStatus.UNPAID.getIntValue())
                                          .andEquals("Withhold", 1).andIn("UserId", userIds).groupBy("UserId");
        List<Pair<Long, Long>> readTimeTrades = readTimeTradeLongLongPairMapper.partiallySelectListNoLimit(sqlQuery);
        return Pairs.toHashMap(readTimeTrades);
    }
}
