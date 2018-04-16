package com.netease.snailreader.service.readtime.impl.entity.shareread;

import java.io.Serializable;

/**
 * Created On 03/09 2018
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class ShareReadData implements Serializable {

    private static final long serialVersionUID = 979008210362901839L;

    private long shareReadId;

    private long userId;

    private long bookId;

    private int readTimes;

    private int effectiveReadTimes;

    private int readWords;

    private int bookNoteCount;

    private int replyCount;

    private int repliedCount;

    private long createTime;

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

    public int getReadTimes() {
        return readTimes;
    }

    public void setReadTimes(int readTimes) {
        this.readTimes = readTimes;
    }

    public int getEffectiveReadTimes() {
        return effectiveReadTimes;
    }

    public void setEffectiveReadTimes(int effectiveReadTimes) {
        this.effectiveReadTimes = effectiveReadTimes;
    }

    public int getReadWords() {
        return readWords;
    }

    public void setReadWords(int readWords) {
        this.readWords = readWords;
    }

    public int getBookNoteCount() {
        return bookNoteCount;
    }

    public void setBookNoteCount(int bookNoteCount) {
        this.bookNoteCount = bookNoteCount;
    }

    public int getReplyCount() {
        return replyCount;
    }

    public void setReplyCount(int replyCount) {
        this.replyCount = replyCount;
    }

    public int getRepliedCount() {
        return repliedCount;
    }

    public void setRepliedCount(int repliedCount) {
        this.repliedCount = repliedCount;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
