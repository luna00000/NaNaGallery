package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.OutTradeMapper;
import com.netease.snailreader.service.readtime.impl.entity.OutTrade;

/**
 * @author xuqiang
 */
@Service
public class OutTradeService {

    @Autowired
    private OutTradeMapper outTradeMapper;

    public int addOutTrade(OutTrade outTrade) {
        return outTradeMapper.addOutTrade(outTrade);
    }
}
