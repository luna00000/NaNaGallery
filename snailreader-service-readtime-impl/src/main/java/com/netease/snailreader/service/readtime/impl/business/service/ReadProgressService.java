package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.dao.mapper.ReadProgressMapper;
import com.netease.snailreader.service.readtime.impl.entity.ReadProgress;

/**
 * Created On 03/08 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class ReadProgressService {

    @Autowired
    private ReadProgressMapper readProgressMapper;

    /**
     * 查询最近一次阅读进度的时间(ReadProgress.UploadTime)，没有记录不返回
     */
    public Map<Long, Long> getLastReadProgressTime(long bookId, Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.whereEquals("BookId", bookId).andIn("UserId", userIds, true);
        List<ReadProgress> readProgresses = readProgressMapper.partiallySelectListNoLimit(sqlQuery);
        Map<Long, Long> result = new HashMap<>();
        for (ReadProgress readProgress : readProgresses) {
            result.put(readProgress.getUserId(), readProgress.getUploadTime());
        }
        return result;
    }
}
