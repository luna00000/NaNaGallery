package com.netease.snailreader.service.readtime.impl.business.service.mall;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.mall.MallSkuMapper;

/**
 * @author xuqiang
 * @since 2019-02-27
 */
@Service
public class MallSkuService {

    @Autowired
    private MallSkuMapper mallSkuMapper;

    public void incInventory(String skuId, int count) {
        if (count <= 0) {
            throw new IllegalStateException("inc inventory count less than 0");
        }
        int updateCount = mallSkuMapper.incInventory(skuId, count);
        if (updateCount != 1) {
            throw new IllegalStateException("inc inventory error");
        }
    }

    public int decInventory(String skuId, int count) {
        if (count <= 0) {
            throw new IllegalStateException("dec inventory count less than 0");
        }
        return mallSkuMapper.decInventory(skuId, count);
    }

    public void syncInventory(String skuId, int count) {
        mallSkuMapper.syncInventory(skuId, count);
    }
}
