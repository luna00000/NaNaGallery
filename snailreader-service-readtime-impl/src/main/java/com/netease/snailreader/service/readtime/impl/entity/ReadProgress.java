package com.netease.snailreader.service.readtime.impl.entity;

/**
 * Created On 03/08 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class ReadProgress {

    private long userId;

    private long bookId;

    private long uploadTime;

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

    public long getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(long uploadTime) {
        this.uploadTime = uploadTime;
    }
}
