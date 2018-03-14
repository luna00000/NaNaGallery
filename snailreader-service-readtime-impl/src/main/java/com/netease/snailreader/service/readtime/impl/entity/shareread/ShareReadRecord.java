package com.netease.snailreader.service.readtime.impl.entity.shareread;

import java.io.Serializable;

/**
 * Created On 03/09 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class ShareReadRecord implements Serializable {

    private static final long serialVersionUID = -1453000834738556188L;

    private long id;

    private long shareReadId;

    private long userId;

    private long bookId;

    /**
     * 开始参与共读的时间
     */
    private long startTime;

    /**
     * 退出共读的时间（正在进行的共读为0）
     */
    private long endTime;

    private long createTime;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getShareReadId() {
        return shareReadId;
    }

    public void setShareReadId(long shareReadId) {
        this.shareReadId = shareReadId;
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
}
