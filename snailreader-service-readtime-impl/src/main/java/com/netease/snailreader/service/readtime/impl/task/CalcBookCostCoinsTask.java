package com.netease.snailreader.service.readtime.impl.task;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.sql.SqlQuery;
import com.netease.snailreader.service.readtime.impl.business.service.BookService;
import com.netease.snailreader.service.readtime.impl.entity.Book;

/**
 * Created On 09/12 2017
 * 计算书籍的蜗牛壳价格
 *
 * @author hzpengjunjian@corp.netease.com
 */
@Service
public class CalcBookCostCoinsTask {

    private static final Logger logger = LoggerFactory.getLogger(CalcBookCostCoinsTask.class);

    @Autowired
    private BookService bookService;

    /**
     * 人均阅读速度(字／分钟)，用来计算书籍定价
     */
    private static final double READ_SPEED = 700.0D;

    public void execute() {
        logger.info("start CalcBookCostCoinsTask");
        long anchor = 0;
        while (true) {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.whereEquals("BookType", 0).andEquals("Status", 0).andGreaterThan("BookId", anchor);

            List<Book> books = bookService.getBookByPageQuery(sqlQuery.pageQuery(1, 1000, false));

            if (books.isEmpty()) {
                break;
            }

            // do with books
            updateCostCoins(books);
            logger.info("updateCostCoins for {} books", books.size());

            if (books.size() < 1000) {
                break;
            }
            anchor = books.get(books.size() - 1).getBookId();
        }
        logger.info("end CalcBookCostCoinsTask");
    }

    private void updateCostCoins(Collection<Book> books) {
        if (books.isEmpty()) {
            return;
        }

        Map<String, Integer> bookPrices = bookService.getBookPrices(books);

        for (Book book : books) {
            Integer price = bookPrices.get(book.getUuid());
            int costCoins = calcCostCoins(book.getWordCount(), price == null ? 0 : price);
            bookService.updateBookCostCoins(book.getBookId(), costCoins);
        }
    }

    private int calcCostCoins(int wordCount, int price) {
        return Math.max(price, (int) Math.ceil((wordCount / READ_SPEED) * 2 / 60 * 100));
    }
}
