package com.netease.snailreader.service.readtime.impl.entity.book.catalog;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

/**
 * @author baizhichao
 */
public class BookCatalogNode implements Serializable {
    private static final long serialVersionUID = 3175192663506692446L;

    private long articleId;

    private String uuid;

    private String title;

    private int wordCount;

    private String contentKey;

    private boolean needPay;

    private List<BookCatalogNode> children = new LinkedList<BookCatalogNode>();

    public long getArticleId() {
        return articleId;
    }

    public void setArticleId(long articleId) {
        this.articleId = articleId;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }

    public String getContentKey() {
        return contentKey;
    }

    public void setContentKey(String contentKey) {
        this.contentKey = contentKey;
    }

    public boolean isNeedPay() {
        return needPay;
    }

    public void setNeedPay(boolean needPay) {
        this.needPay = needPay;
    }

    public List<BookCatalogNode> getChildren() {
        return children;
    }

    public void setChildren(List<BookCatalogNode> children) {
        this.children = children;
    }
}
