package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.common.util.DateUtil;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadLogStatisMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadLogStatis;

/**
 * @author baizhichao
 */
@Service
public class ReadLogStatisService {

    @Autowired
    private ReadLogStatisMapper readLogStatisMapper;

    @Transactional(rollbackFor = Exception.class)
    public void addStatis(List<ReadLogStatis> statises) {
        readLogStatisMapper.addStatis(statises);
    }

    public int sumReadTimes(SqlQuery sqlQuery) {
        Integer result = readLogStatisMapper.sumReadTimes(sqlQuery);
        return result == null ? 0 : result;
    }

    public void transferReadLogStatis(long fromUserId, long toUserId, long beforeTime) {
        int beforeDayTime = DateUtil.getIntDate(beforeTime);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("UserId", fromUserId).andLessThan("DayTime", beforeDayTime).orderAsc("DayTime");
        for (int page = 1; ; page++) {
            List<ReadLogStatis> statisList = readLogStatisMapper.selectList(sqlQuery.pageQuery(page, 1000, false));
            if (statisList.isEmpty()) {
                break;
            }

            for (ReadLogStatis statis : statisList) {
                statis.setUserId(toUserId);
            }
            readLogStatisMapper.addStatis(statisList);

            if (statisList.size() < 1000) {
                break;
            }
        }
    }
}
