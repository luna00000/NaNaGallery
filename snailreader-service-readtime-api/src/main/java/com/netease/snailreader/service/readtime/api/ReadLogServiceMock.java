package com.netease.snailreader.service.readtime.api;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.netease.snailreader.service.readtime.api.entity.ReadLogResult;
import com.netease.snailreader.service.readtime.api.exception.ReadTimeServiceException;

/**
 * Created On 03/14 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class ReadLogServiceMock implements ReadLogService {
    @Override
    public void addReadLog(long userId, String readLogs) throws ReadTimeServiceException {
        throw new ReadTimeServiceException("service down!");
    }

    @Override
    public void addReadLogV2(long userId, String readLogs,
                             Map<String, Object> extraMap) throws ReadTimeServiceException {
        throw new ReadTimeServiceException("service down!");
    }

    @Override
    public ReadLogResult addReadLogV3(long userId, String readLogs,
                                      Map<String, Object> extraMap) throws ReadTimeServiceException {
        throw new ReadTimeServiceException("service down!");
    }

    @Override
    public long getLastReadTime(long bookId, long userId) throws ReadTimeServiceException {
        return 0;
    }

    @Override
    public Map<Long, Long> getLastReadTime(long bookId, Collection<Long> userIds) throws ReadTimeServiceException {
        Map<Long, Long> result = new HashMap<>();
        for (Long userId : userIds) {
            result.put(userId, 0L);
        }
        return result;
    }
}
