package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.CacheKeys;
import com.netease.snailreader.common.component.cache.annotation.MultiCache;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.BookExchangeRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
@Service
public class BookExchangeService {

    @Autowired
    private BookExchangeRecordMapper bookExchangeRecordMapper;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {
        @Autowired
        private BookExchangeRecordMapper bookExchangeRecordMapper;

        @MultiCache(namespace = "'bookExchangeRecord#' + #userId",
                    namespaceExpression = true,
                    expireSeconds = DateConstants.SECONDS_FIVE_MINUTES)
        public Map<Long, BookExchangeRecord> getRecordMap(long userId, @CacheKeys Collection<Long> bookIds) {
            if (CollectionUtils.isEmpty(bookIds)) {
                return new HashMap<>();
            }
            return bookExchangeRecordMapper.getRecordMap(userId, bookIds);
        }
    }

    public int addRecord(BookExchangeRecord record) {
        return bookExchangeRecordMapper.addRecord(record);
    }

    public List<BookExchangeRecord> getRecords(long userId, Collection<Long> bookIds) {
        Map<Long, BookExchangeRecord> map = getRecordMap(userId, bookIds);
        List<BookExchangeRecord> result = new ArrayList<>(bookIds.size());
        for (Long bookId : bookIds) {
            BookExchangeRecord record = map.get(bookId);
            if (record != null) {
                result.add(record);
            }
        }
        return result;
    }

    public Map<Long, BookExchangeRecord> getRecordMap(long userId, @CacheKeys Collection<Long> bookIds) {
        if (CollectionUtils.isEmpty(bookIds)) {
            return new HashMap<>();
        }
        return delegate.getRecordMap(userId, bookIds);
    }

    public List<BookExchangeRecord> getRecords(SqlPageQuery sqlPageQuery) {
        return bookExchangeRecordMapper.selectList(sqlPageQuery);
    }
}
