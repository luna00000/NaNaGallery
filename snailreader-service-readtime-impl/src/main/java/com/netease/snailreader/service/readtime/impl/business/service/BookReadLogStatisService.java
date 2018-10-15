package com.netease.snailreader.service.readtime.impl.business.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.service.readtime.impl.dao.mapper.readlog.BookReadLogStatisMapper;

/**
 * Created On 01/09 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class BookReadLogStatisService extends AbstractBookReadLogStatisService {

    @Autowired
    private BookReadLogStatisMapper bookReadLogStatisMapper;

    @Override
    BookReadLogStatisMapper getBookReadLogStatisMapper() {
        return bookReadLogStatisMapper;
    }
}
