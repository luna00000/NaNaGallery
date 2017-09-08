package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.BookExchangeRecordMapper;
import com.netease.snailreader.service.readtime.impl.entity.BookExchangeRecord;

/**
 * @author baizhichao
 */
@Service
public class BookExchangeService {

    @Autowired
    private BookExchangeRecordMapper bookExchangeRecordMapper;

    public void addRecord(BookExchangeRecord record) {
        bookExchangeRecordMapper.addRecord(record);
    }
}
