package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.common.ext.mybatis.annotation.SqlIgnore;
import com.netease.snailreader.service.readtime.impl.constant.ReadFreeType;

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

    private String md5;

    private String wifiMacAddress;

    //GPS位置
    private BigDecimal longitude;

    private BigDecimal latitude;

    //网络位置(android客户端会上报，用于校验是否伪造GPS位置)
    @SqlIgnore(selectIgnore = false)
    private BigDecimal netLongitude;

    @SqlIgnore(selectIgnore = false)
    private BigDecimal netLatitude;

    @JsonIgnore
    private ReadFreeType free = ReadFreeType.NON_FREE;

    private String deviceId;

    @SqlIgnore
    @JsonIgnore
    private long freeLocationId;

    @SqlIgnore
    private long shareReadId = 0L;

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

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public String getMd5() {
        if (StringUtils.isBlank(md5)) {
            md5 = calcMd5();
        }
        return md5;
    }

    public String getWifiMacAddress() {
        return wifiMacAddress;
    }

    public void setWifiMacAddress(String wifiMacAddress) {
        this.wifiMacAddress = wifiMacAddress;
    }

    public BigDecimal getLongitude() {
        if (longitude == null && getNetLongitude() != null) {
            return getNetLongitude();
        }
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getLatitude() {
        if (latitude == null && getNetLatitude() != null) {
            return getNetLatitude();
        }
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getNetLongitude() {
        return netLongitude;
    }

    public void setNetLongitude(BigDecimal netLongitude) {
        this.netLongitude = netLongitude;
    }

    public BigDecimal getNetLatitude() {
        return netLatitude;
    }

    public void setNetLatitude(BigDecimal netLatitude) {
        this.netLatitude = netLatitude;
    }

    public ReadFreeType getFree() {
        return free;
    }

    public void setFree(ReadFreeType free) {
        this.free = free;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public long getFreeLocationId() {
        return freeLocationId;
    }

    public void setFreeLocationId(long freeLocationId) {
        this.freeLocationId = freeLocationId;
    }

    public long getShareReadId() {
        return shareReadId;
    }

    public void setShareReadId(long shareReadId) {
        this.shareReadId = shareReadId;
    }

    /**
     * 将记录的相关信息（不可随意调整）进行拼装，然后计算md5值做为阅读记录的唯一标识，防止同个账号下重复提交记录
     * 同时可以防止通过重放客户端请求来达到刷阅读时长的目的
     */
    private String calcMd5() {
        StringBuilder builder = new StringBuilder();
        builder.append(bookId).append(articleId).append(String.format("%.2f", percent)).append(readTimes)
               .append(effectiveReadTimes).append(readWords).append(startTime).append(endTime);
        return DigestUtils.md5Hex(builder.toString());
    }

    public boolean validate() {
        boolean result = getBookId() > 0 && getReadTimes() >= 0 && getReadWords() >= 0 && getFree() != null;
        if (result) {
            result = getEffectiveReadTimes() == null || getEffectiveReadTimes() >= 0;
        }
        return result;
    }
}
