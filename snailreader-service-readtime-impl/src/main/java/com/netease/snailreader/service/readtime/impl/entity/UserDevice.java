package com.netease.snailreader.service.readtime.impl.entity;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.impl.constant.ClientPlatform;
import lombok.Data;

@Data
public class UserDevice implements Serializable {
    private static final long serialVersionUID = -358760991579239338L;

    private long userId;

    private String deviceId;

    private ClientPlatform clientPlatform;

    private long createTime;

    private long lastTime;

    private long lastLogoutTime;
}
