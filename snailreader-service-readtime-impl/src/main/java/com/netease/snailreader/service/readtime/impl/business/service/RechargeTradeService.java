package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.kv.KvService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.RechargeServiceImpl;
import com.netease.snailreader.service.readtime.impl.business.facade.RechargeFacade;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.RechargeTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.RechargePayment;
import com.netease.snailreader.service.readtime.impl.entity.trade.RechargeTrade;

/**
 * @author baizhichao
 */
@Service
public class RechargeTradeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(RechargeTradeService.class);

    @Autowired
    @Qualifier("redisKvService")
    private KvService kvService;

    @Autowired
    private RechargeTradeMapper rechargeTradeMapper;

    public void addRechargeTrade(RechargeTrade trade) {
        String key = keyMaker.make("uniqueRechargeNo", trade.getRechargeNo());
        if (!kvService.getLock(key, DateConstants.SECONDS_FIVE_MINUTES)) {
            throw new IllegalStateException("tradeNo exists, rechargeNo:" + trade.getRechargeNo());
        }
        rechargeTradeMapper.addRechargeTrade(trade);
    }

    public RechargeTrade getTradeByRechargeId(long rechargeId) {
        return rechargeTradeMapper.getTradeByRechargeId(rechargeId);
    }

    public RechargeTrade getTradeByRechargeNo(String rechargeNo) {
        return rechargeTradeMapper.getTradeByRechargeNo(rechargeNo);
    }

    /**
     * 不建议直接调用，因为有一些额外的工作需要完成<br>
     * 完整的过程参考 {@link RechargeFacade#updateRechargeTradeAsPaid(RechargeTrade, RechargePayment, long)}
     */
    @Deprecated
    public void updateRechargeTradeAsPaid(long rechargeId, long payTime) {
        int count = rechargeTradeMapper.updateRechargeTradeAsPaid(rechargeId, payTime);
        if (count != 1) {
            throw new IllegalStateException("update trade as paid error, rechargeId:" + rechargeId);
        }
    }

    /**
     * 不建议直接调用，因为有一些额外的工作需要完成<br>
     * 完整的过程参考 {@link RechargeServiceImpl#confirmRefund(long, long, long)}
     */
    @Deprecated
    public void updateRechargeTradeAsRefund(long rechargeId) {
        int count = rechargeTradeMapper.updateRechargeTradeAsRefund(rechargeId);
        if (count != 1) {
            throw new IllegalStateException("update trade as refund error, rechargeId:" + rechargeId);
        }
    }

    public List<RechargeTrade> getByPageQuery(SqlPageQuery sqlPageQuery) {
        return rechargeTradeMapper.getByPageQuery(sqlPageQuery);
    }

    public int updateTradeAsClosed(long rechargeId) {
        return rechargeTradeMapper.updateTradeAsClosed(rechargeId);
    }
}
