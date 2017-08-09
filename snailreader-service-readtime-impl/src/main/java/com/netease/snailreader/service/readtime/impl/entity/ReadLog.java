package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class ReadLog implements Serializable {

    private static final long serialVersionUID = -8578540771841642377L;

    private long id;

    private long userId;

    private long bookId;

    private long articleId;

    private float percent;

    private int readTimes;

    private Integer effectiveReadTimes;

    private int readWords;

    private long startTime;

    private long endTime;

    private long createTime;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public long getArticleId() {
        return articleId;
    }

    public void setArticleId(long articleId) {
        this.articleId = articleId;
    }

    public float getPercent() {
        return percent;
    }

    public void setPercent(float percent) {
        this.percent = percent;
    }

    public int getReadTimes() {
        return readTimes;
    }

    public void setReadTimes(int readTimes) {
        this.readTimes = readTimes;
    }

    public Integer getEffectiveReadTimes() {
        return effectiveReadTimes;
    }

    public void setEffectiveReadTimes(Integer effectiveReadTimes) {
        this.effectiveReadTimes = effectiveReadTimes;
    }

    public int getReadWords() {
        return readWords;
    }

    public void setReadWords(int readWords) {
        this.readWords = readWords;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public boolean validate() {
        boolean result = getBookId() > 0 && getReadTimes() >= 0 && getReadWords() >= 0;
        if (!result) {
            return false;
        }

        if (getEffectiveReadTimes() != null && getEffectiveReadTimes() < 0) {
            return false;
        }
        return true;
    }
}
