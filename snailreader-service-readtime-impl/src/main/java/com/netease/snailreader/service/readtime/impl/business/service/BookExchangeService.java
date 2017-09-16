package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.dao.mapper.BookExchangeRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
@Service
public class BookExchangeService {

    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(BookExchangeService.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private BookExchangeRecordMapper bookExchangeRecordMapper;

    public void addRecord(BookExchangeRecord record) {
        bookExchangeRecordMapper.addRecord(record);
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

    public Map<Long, BookExchangeRecord> getRecordMap(long userId, Collection<Long> bookIds) {
        if (CollectionUtils.isEmpty(bookIds)) {
            return new HashMap<>();
        }

        List<String> keys = new ArrayList<>(bookIds.size());
        String namespace = "bookExchangeRecord#" + userId;
        for (Long bookId : bookIds) {
            keys.add(keyMaker.make(namespace, bookId));
        }
        List<Object> objs = nkvService.getMulti(keys);

        Map<Long, BookExchangeRecord> result = new HashMap<>(bookIds.size());
        for (Object obj : objs) {
            BookExchangeRecord record = (BookExchangeRecord) obj;
            result.put(record.getBookId(), record);
        }

        Set<Long> noCachedBookIds = new HashSet<>(bookIds);
        noCachedBookIds.removeAll(result.keySet());
        if (!noCachedBookIds.isEmpty()) {
            Map<Long, BookExchangeRecord> noCachedRecords = bookExchangeRecordMapper.getRecordMap(userId, bookIds);
            for (Map.Entry<Long, BookExchangeRecord> entry : noCachedRecords.entrySet()) {
                String key = keyMaker.make(namespace, entry.getKey());
                nkvService.set(key, entry.getValue(), DateConstants.SECONDS_FIVE_MINUTES);
            }
            result.putAll(noCachedRecords);
        }
        return result;
    }
}
