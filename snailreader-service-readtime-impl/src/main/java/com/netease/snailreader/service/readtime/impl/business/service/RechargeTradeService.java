package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RechargeTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.RechargePayment;
import com.netease.snailreader.service.readtime.impl.entity.RechargeTrade;

/**
 * @author baizhichao
 */
@Service
public class RechargeTradeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(RechargeTradeService.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private RechargeTradeMapper rechargeTradeMapper;

    public void addRechargeTrade(RechargeTrade trade) {
        String key = keyMaker.make("uniqueRechargeNo", trade.getRechargeNo());
        if (!nkvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
            throw new IllegalStateException("tradeNo exists, rechargeNo:" + trade.getRechargeNo());
        }
        rechargeTradeMapper.addRechargeTrade(trade);
    }

    public RechargeTrade getTradeByRechargeNo(String rechargeNo) {
        return rechargeTradeMapper.getTradeByRechargeNo(rechargeNo);
    }

    /**
     * 不建议直接调用，因为有一些额外的工作需要完成<br>
     * 完整的过程参考 {@link com.netease.snailreader.service.readtime.impl.business.facade.RechargeFacade#updateRechargeTradeAsPaid(RechargeTrade, RechargePayment, long)}
     */
    @Deprecated
    public void updateRechargeTradeAsPaid(long rechargeId, long payTime) {
        int count = rechargeTradeMapper.updateRechargeTradeAsPaid(rechargeId, payTime);
        if (count != 1) {
            throw new IllegalStateException("update trade as paid error, rechargeId:" + rechargeId);
        }
    }

    public List<RechargeTrade> getByPageQuery(SqlPageQuery sqlPageQuery) {
        return rechargeTradeMapper.getByPageQuery(sqlPageQuery);
    }

    public int updateTradeAsClosed(long rechargeId) {
        return rechargeTradeMapper.updateTradeAsClosed(rechargeId);
    }
}
