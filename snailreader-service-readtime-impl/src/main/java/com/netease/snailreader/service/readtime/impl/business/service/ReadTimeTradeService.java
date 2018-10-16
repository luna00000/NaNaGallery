package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.TradeStatus;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadTimeTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.Payment;
import com.netease.snailreader.service.readtime.impl.entity.ReadTimeTrade;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeTradeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(ReadTimeTradeService.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private ReadTimeTradeMapper readTimeTradeMapper;

    public void addReadTimeTrade(ReadTimeTrade trade) {
        String key = keyMaker.make("uniqueTradeNo", trade.getTradeNo());
        if (!nkvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
            throw new IllegalStateException("tradeNo exists, tradeNo:" + trade.getTradeNo());
        }
        readTimeTradeMapper.addReadTimeTrade(trade);
    }

    public ReadTimeTrade getTradeByTradeNo(String tradeNo) {
        return readTimeTradeMapper.getTradeByTradeNo(tradeNo);
    }

    /**
     * 不建议直接调用，因为有一些额外的工作需要完成<br>
     * 完整的过程参考 {@link com.netease.snailreader.service.readtime.impl.business.facade.ReadTimeFacade#updateReadTimeTradeAsPaid(ReadTimeTrade, Payment, long)}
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

    public ReadTimeTrade getLastWithholdTrade(long userId) {
        return readTimeTradeMapper.getLastWithholdTrade(userId);
    }
}
