package com.netease.snailreader.service.readtime.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.api.ReadTimeGoodService;
import com.netease.snailreader.service.readtime.api.entity.pay.ReadTimeGood;
import com.netease.snailreader.service.readtime.impl.business.service.LocalReadTimeGoodService;

/**
 * @author baizhichao
 */
@Service
public class ReadTimeGoodServiceImpl implements ReadTimeGoodService {

    @Autowired
    private LocalReadTimeGoodService localReadTimeGoodService;

    @Override
    public List<ReadTimeGood> getReadTimeGoods() {
        return localReadTimeGoodService.getGoods();
    }

    @Override
    public ReadTimeGood getGood(long goodId) {
        return localReadTimeGoodService.getGood(goodId);
    }
}
