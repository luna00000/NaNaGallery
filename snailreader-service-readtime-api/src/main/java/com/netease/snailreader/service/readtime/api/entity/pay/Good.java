package com.netease.snailreader.service.readtime.api.entity.pay;

/**
 * @author xuqiang
 * <p>
 * Good marker interface(为了不影响序列化，这里抽象成接口)
 */
public interface Good {

    String getItunesId();

    void setItunesId(String itunesId);

    String getTitle();

    void setTitle(String title);

    String getImageUrl();

    void setImageUrl(String imageUrl);

    int getMoney();

    void setMoney(int money);

    int getOrderIndex();

    void setOrderIndex(int orderIndex);

    int getStatus();

    void setStatus(int status);

    String getClientPlatform();

    void setClientPlatform(String clientPlatform);

    String getClientVersions();

    void setClientVersions(String clientVersions);

    String getChannelId();

    void setChannelId(String channelId);

    long getStartTime();

    void setStartTime(long startTime);

    long getEndTime();

    void setEndTime(long endTime);
}
