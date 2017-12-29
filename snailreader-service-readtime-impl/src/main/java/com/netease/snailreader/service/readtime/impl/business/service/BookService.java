package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.common.ext.spring.jdbc.datasource.DataSource;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.impl.dao.mapper.BookMapper;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.KeyValueEntry;

@Service
public class BookService {

    @Autowired
    private BookMapper bookMapper;

    public List<Book> getBookByPageQuery(SqlPageQuery sqlPageQuery) {
        return bookMapper.getBookByPageQuery(sqlPageQuery);
    }

    public Book getBook(long bookId) {
        return getBookMap(CollectionUtil.createSet(bookId)).get(bookId);
    }

    public List<Book> getBooks(Collection<Long> bookIds) {
        if (CollectionUtils.isEmpty(bookIds)) {
            return new ArrayList<Book>();
        }

        Map<Long, Book> map = getBookMap(bookIds);
        List<Book> result = new ArrayList<Book>(bookIds.size());
        for (Long bookId : bookIds) {
            Book book = map.get(bookId);
            if (book != null) {
                result.add(book);
            }
        }
        return result;
    }

    public Map<Long, Book> getBookMap(Collection<Long> bookIds) {
        if (CollectionUtils.isEmpty(bookIds)) {
            return new HashMap<Long, Book>();
        }
        return bookMapper.getBooks(bookIds);
    }

    @DataSource("mirrorDataSourceYuedu")
    public Map<String, Integer> getBookPrices(Collection<Book> books) {
        Map<String, Book> uuidToBook = new HashMap<>();
        for (Book book : books) {
            uuidToBook.put(book.getUuid(), book);
        }

        Map<String, Integer> bookPrices = new HashMap<>();
        for (KeyValueEntry<String, Integer> kv : bookMapper.getBookPrices(uuidToBook.keySet())) {
            bookPrices.put(kv.getKey(), kv.getValue());
        }
        return bookPrices;
    }

    public int updateBookCostCoins(long bookId, int costCoins) {
        SqlUpdate sqlUpdate = new SqlUpdate();
        sqlUpdate.setLiteral("CostCoins", costCoins).whereEquals("BookId", bookId);
        return bookMapper.update(sqlUpdate, null);
    }
}
