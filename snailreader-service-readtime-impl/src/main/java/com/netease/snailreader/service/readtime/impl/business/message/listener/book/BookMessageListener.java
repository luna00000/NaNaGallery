package com.netease.snailreader.service.readtime.impl.business.message.listener.book;

import com.netease.snailreader.service.readtime.impl.entity.Book;

/**
 * @author baizhichao
 */
public interface BookMessageListener {

    void onBookPublish(Book book);
}
