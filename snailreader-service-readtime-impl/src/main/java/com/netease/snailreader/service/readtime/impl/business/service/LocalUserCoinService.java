package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinMapper;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserCoinRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.UserCoin;
import com.netease.snailreader.service.readtime.impl.entity.UserCoinRecord;

/**
 * @author baizhichao
 */
@Service
public class LocalUserCoinService {

    @Autowired
    private UserCoinMapper userCoinMapper;

    @Autowired
    private UserCoinRecordMapper userCoinRecordMapper;

    @Transactional(rollbackFor = Exception.class)
    public void addUserCoins(long userId, int gainCoins, int gainWay, String relatedId, String platform,
                             String deviceId) {
        Map<String, UserCoin> coinMap = getPlatformUserCoinMap(userId);
        UserCoin userCoin = coinMap.get(platform);
        int oldCoins = userCoin == null ? 0 : userCoin.getCoins();
        int newCoins = oldCoins + gainCoins;
        if (newCoins < 0) {
            throw new IllegalStateException("new coins can not less than 0");
        }

        if (userCoin == null) {
            userCoinMapper.addUserCoin(userId, platform, newCoins);
        } else {
            int count = userCoinMapper.updateUserCoin(userId, platform, oldCoins, newCoins);
            if (count != 1) {
                throw new IllegalStateException("update user coin error");
            }
        }

        UserCoinRecord record = new UserCoinRecord();
        record.setUserId(userId);
        record.setPlatform(platform);
        record.setDeviceId(deviceId);
        record.setGainCoins(gainCoins);
        record.setGainWay(gainWay);
        record.setRelatedId(relatedId);
        record.setOldCoins(oldCoins);
        record.setNewCoins(newCoins);
        record.setCreateTime(System.currentTimeMillis());
        userCoinRecordMapper.addRecord(record);
    }

    /**
     * 获取由阅读时长转化过来的蜗牛壳所消耗的有效阅读时长
     */
    public int getConvertedTimes(long userId) {
        Integer result = userCoinRecordMapper.getConvertedTimes(userId);
        return result == null ? 0 : result;
    }

    public Map<String, UserCoin> getPlatformUserCoinMap(long userId) {
        return userCoinMapper.getPlatformUserCoinMap(userId);
    }

    public Map<String, Integer> getPlatformCoinMap(long userId) {
        Map<String, UserCoin> userCoinMap = getPlatformUserCoinMap(userId);
        Map<String, Integer> result = new HashMap<>(userCoinMap.size());
        for (Map.Entry<String, UserCoin> entry : userCoinMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getCoins());
        }
        return result;
    }

    public int getPlatformCoin(long userId, String platform) {
        Map<String, UserCoin> userCoinMap = getPlatformUserCoinMap(userId);
        UserCoin userCoin = userCoinMap.get(platform);
        return userCoin == null ? 0 : userCoin.getCoins();
    }
}
