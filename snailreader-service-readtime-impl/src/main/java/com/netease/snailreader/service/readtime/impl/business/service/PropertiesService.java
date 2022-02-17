package com.netease.snailreader.service.readtime.impl.business.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.netease.snailreader.common.component.cache.annotation.SingleCache;
import com.netease.snailreader.common.component.cache.annotation.SingleInvalidCache;
import com.netease.snailreader.service.readtime.impl.constant.CommonConfig;
import com.netease.snailreader.service.readtime.impl.constant.DateConstants;
import com.netease.snailreader.service.readtime.impl.constant.PropertyName;
import com.netease.snailreader.service.readtime.impl.dao.mapper.UserPropertiesMapper;
import com.netease.snailreader.service.readtime.impl.util.SimpleConfig;

/**
 * @author hzjinxudong
 */
@Service
public class PropertiesService {

    private static final long GLOBAL_SHARE_USER_ID = CommonConfig.UserId.USER_ID_SHARE_CONFIG;

    @Autowired
    private Delegate delegate;

    @Service
    static class Delegate {

        private static final String NS_USER_PROPERTY = "userProperty";

        @Autowired
        private UserPropertiesMapper userPropertiesMapper;

        @SingleCache(namespace = NS_USER_PROPERTY,
                     key = "#userId + '#' + #propertyName",
                     condition = CommonConfig.SPEL.PRODUCT_MODE,
                     expireSeconds = DateConstants.SECONDS_PER_MINUTE,
                     cacheNull = true)
        public String get(long userId, String propertyName) {
            String value = userPropertiesMapper.getUserProperty(userId, propertyName);
            return value;
        }

        @SingleInvalidCache(namespace = NS_USER_PROPERTY, key = "#userId + '#' + #propertyName")
        public void increment(long userId, String propertyName, int defaultValue) {
            insertIfAbsent(userId, propertyName, String.valueOf(defaultValue));
            userPropertiesMapper.incrementUserProperty(userId, propertyName);
        }

        @SingleInvalidCache(namespace = NS_USER_PROPERTY, key = "#userId + '#' + #propertyName")
        public void decrement(long userId, String propertyName, int defaultValue) {
            insertIfAbsent(userId, propertyName, String.valueOf(defaultValue));
            userPropertiesMapper.decrementUserProperty(userId, propertyName);
        }

        @SingleInvalidCache(namespace = NS_USER_PROPERTY, key = "#userId + '#' + #propertyName")
        public void insert(long userId, String propertyName, String value) {
            userPropertiesMapper.addUserProperty(userId, propertyName, value);
        }

        private void insertIfAbsent(long userId, String propertyName, String value) {
            if (get(userId, propertyName) == null) {
                insert(userId, propertyName, value);
            }
        }
    }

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
        return delegate.get(userId, propertyName.getStringValue());
    }

    public String get(long userId, String propertyName) {
        return delegate.get(userId, propertyName);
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

    @SingleCache(cacheService = "localCacheService",
                 condition = CommonConfig.SPEL.PRODUCT_MODE,
                 key = "#propertyName",
                 namespace = "SimpleConfigCache",
                 cacheNull = true,
                 expireSeconds = DateConstants.SECONDS_PER_MINUTE)
    public SimpleConfig getConfig(PropertyName propertyName) {
        return getConfig(GLOBAL_SHARE_USER_ID, propertyName);
    }

    public SimpleConfig getConfig(long userId, PropertyName propertyName) {
        return SimpleConfig.loadFromPropertiesString(get(userId, propertyName));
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
        delegate.increment(userId, propertyName.getStringValue(), defaultValue);
    }

    public void decrement(long userId, PropertyName userProperties) {
        decrement(userId, userProperties, 0);
    }

    public void decrement(long userId, PropertyName propertyName, int defaultValue) {
        delegate.decrement(userId, propertyName.getStringValue(), defaultValue);
    }

    private void insert(long userId, PropertyName propertyName, String value) {
        delegate.insert(userId, propertyName.getStringValue(), value);
    }

    public void insert(long userId, String propertyName, String value) {
        delegate.insert(userId, propertyName, value);
    }
}
