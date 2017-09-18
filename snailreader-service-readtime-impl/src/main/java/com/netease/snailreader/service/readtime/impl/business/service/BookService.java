package com.netease.snailreader.service.readtime.impl.business.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTimeConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.common.component.nos.NosService;
import com.netease.snailreader.common.component.page.SqlPageQuery;
import com.netease.snailreader.common.component.sql.SqlUpdate;
import com.netease.snailreader.common.ext.spring.jdbc.datasource.DataSource;
import com.netease.snailreader.common.util.CollectionUtil;
import com.netease.snailreader.service.readtime.impl.dao.mapper.BookMapper;
import com.netease.snailreader.service.readtime.impl.entity.Book;
import com.netease.snailreader.service.readtime.impl.entity.KeyValueEntry;
import com.netease.snailreader.service.readtime.impl.entity.book.catalog.BookCatalogNode;
import com.netease.snailreader.service.readtime.impl.entity.book.catalog.BookCatalogRoot;
import com.netease.snailreader.service.readtime.impl.util.JacksonUtil;

@Service
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private static final KeyMaker keymaker = KeyMakerFactory.getKeyMaker(BookService.class);

    @Autowired
    private NkvService nkvService;

    @Autowired
    private NosService nosService;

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

    public BookCatalogRoot getBookCatalog(Book book) {
        String catalogKey = book.getCatalogKey();
        if (StringUtils.isBlank(catalogKey)) {
            return new BookCatalogRoot();
        }

        String key = keymaker.make("catalog", catalogKey);
        Object obj = nkvService.get(key);
        if (obj != null) {
            return (BookCatalogRoot) obj;
        }

        BookCatalogRoot catalogRoot = null;
        try {
            String text = nosService.getNotNullText(catalogKey, "UTF-8");
            BookCatalogNode[] nodes = JacksonUtil.readValue(text, BookCatalogNode[].class);
            catalogRoot = new BookCatalogRoot(Arrays.asList(nodes));
            nkvService.set(key, catalogRoot, DateTimeConstants.SECONDS_PER_HOUR);
        } catch (Exception e) {
            logger.error("error fetching catalog of book " + book.getBookId(), e);
        }

        return catalogRoot;
    }
}
