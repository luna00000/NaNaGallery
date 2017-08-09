package com.netease.snailreader.service.readtime.impl.business.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.keymaker.KeyMaker;
import com.netease.snailreader.common.component.keymaker.KeyMakerFactory;
import com.netease.snailreader.common.component.nkv.NkvService;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserPropertiesMapper;

/**
 * @author hzjinxudong
 */
@Service
public class PropertiesService {
    private static final KeyMaker keyMaker = KeyMakerFactory.getKeyMaker(PropertiesService.class);

    private static final long GLOBAL_SHARE_USER_ID = CommonConfig.UserId.USER_ID_SHARE_CONFIG;

    @Autowired
    private UserPropertiesMapper userPropertiesMapper;

    @Autowired
    private NkvService nkvService;

    /**
     * 获取全局共用配置项
     */
    public String get(PropertyName propertyName) {
        return get(GLOBAL_SHARE_USER_ID, propertyName);
    }

    /**
     * 获取全局共用配置项
     */
    public String get(PropertyName propertyName, String defaultValue) {
        String value = get(GLOBAL_SHARE_USER_ID, propertyName);
        return value == null ? defaultValue : value;
    }

    /**
     * 获取指定用户配置项
     */
    public String get(long userId, PropertyName propertyName) {
        String name = propertyName.getStringValue();
        String localKey = keyMaker.make(name, userId);
        Object obj = nkvService.get(localKey);
        if (obj instanceof String) {
            return (String) obj;
        } else if (obj != null) {
            return null;
        }

        String value = userPropertiesMapper.getUserProperty(userId, propertyName);

        int cacheSeconds = CommonConstants.CURRENT_ENV.isDevMode() ? 1 : DateConstants.SECONDS_PER_MINUTE;
        nkvService.set(localKey, value == null ? 1 : value, cacheSeconds);

        return value;
    }

    /**
     * 获取全局共用配置项转成int
     */
    public int getInt(PropertyName propertyName) {
        return getInt(GLOBAL_SHARE_USER_ID, propertyName);
    }

    /**
     * 获取指定用户配置项转成int
     */
    public int getInt(long userId, PropertyName propertyName) {
        String value = get(userId, propertyName);
        if (StringUtils.isBlank(value)) {
            return 0;
        }

        try {
            return Integer.parseInt(value);
        } catch (Exception ignore) {
        }
        return 0;
    }

    /**
     * 获取全局共用配置项转成long
     */
    public long getLong(PropertyName propertyName) {
        return getLong(GLOBAL_SHARE_USER_ID, propertyName);
    }

    /**
     * 获取指定用户配置项转成long
     */
    public long getLong(long userId, PropertyName propertyName) {
        String value = get(userId, propertyName);
        if (StringUtils.isBlank(value)) {
            return 0;
        }

        try {
            return Long.parseLong(value);
        } catch (Exception ignore) {
        }
        return 0;
    }

    /**
     * 获取全局共用配置项转成boolean
     */
    public boolean getBoolean(PropertyName propertyName, boolean defaultValue) {
        return getBoolean(GLOBAL_SHARE_USER_ID, propertyName, defaultValue);
    }

    /**
     * 获取指定用户配置项转成boolean
     */
    public boolean getBoolean(long userId, PropertyName propertyName, boolean defaultValue) {
        String value = get(userId, propertyName);
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }

        try {
            return Boolean.parseBoolean(value);
        } catch (Exception ignore) {
        }
        return defaultValue;
    }

    public void set(long userId, PropertyName propertyName, Object value) {
        set(userId, propertyName, value.toString());
    }

    public void set(long userId, PropertyName propertyName, String value) {
        insert(userId, propertyName, value);
    }

    public void increment(long userId, PropertyName propertyName) {
        increment(userId, propertyName, 0);
    }

    public void increment(long userId, PropertyName propertyName, int defaultValue) {
        insertIfAbsent(userId, propertyName, String.valueOf(defaultValue));
        userPropertiesMapper.incrementUserProperty(userId, propertyName);
        clearNkvCache(userId, propertyName);
    }

    public void decrement(long userId, PropertyName userProperties) {
        decrement(userId, userProperties, 0);
    }

    public void decrement(long userId, PropertyName propertyName, int defaultValue) {
        insertIfAbsent(userId, propertyName, String.valueOf(defaultValue));
        userPropertiesMapper.decrementUserProperty(userId, propertyName);
        clearNkvCache(userId, propertyName);
    }

    private void insert(long userId, PropertyName propertyName, String value) {
        userPropertiesMapper.addUserProperty(userId, propertyName, value);
        clearNkvCache(userId, propertyName);
    }

    private void insertIfAbsent(long userId, PropertyName propertyName, String value) {
        if (get(userId, propertyName) == null) {
            insert(userId, propertyName, value);
        }
    }

    private void clearNkvCache(long userId, PropertyName propertyName) {
        nkvService.remove(keyMaker.make(propertyName.getStringValue(), userId));
    }
}
