package com.netease.snailreader.service.readtime.impl.util;

import java.io.StringReader;
import java.util.LinkedHashMap;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;

/**
 * Created On 11/30 2017
 * 简单的配置类，用于做一些简单的类型转换
 *
 * @author hzpengjunjian@corp.netease.com
 */
public class SimpleConfig extends LinkedHashMap<String, String> {

    private static final long serialVersionUID = 8235447068429598467L;

    public static SimpleConfig loadFromPropertiesString(String propertiesString) {
        SimpleConfig config = new SimpleConfig();
        if (StringUtils.isBlank(propertiesString)) {
            return config;
        }
        try {
            Properties properties = new Properties();
            properties.load(new StringReader(propertiesString));
            for (String name : properties.stringPropertyNames()) {
                config.put(name, properties.getProperty(name));
            }
        } catch (Exception ignore) {
        }
        return config;
    }

    public String get(String key, String defaultValue) {
        String val = get(key);
        return val == null ? defaultValue : val;
    }

    public String getFormatString(String key, Object... values) {
        String val = get(key);
        if (val == null) {
            return null;
        }
        return String.format(val, values);
    }

    public String getFormatStringWithDefault(String key, String defaultValue, Object... values) {
        String val = get(key, defaultValue);
        return String.format(val, values);
    }

    public int getInt(String key, int defaultValue) {
        String val = get(key);
        if (val == null) {
            return defaultValue;
        } else {
            try {
                return Integer.parseInt(val);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
    }

    public int getInt(String key) {
        return getInt(key, 0);
    }

    public long getLong(String key, long defaultValue) {
        String val = get(key);
        if (val == null) {
            return defaultValue;
        } else {
            try {
                return Long.parseLong(val);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
    }

    public long getLong(String key) {
        return getLong(key, 0L);
    }

    public float getFloat(String key, float defaultValue) {
        String val = get(key);
        if (val == null) {
            return defaultValue;
        } else {
            try {
                return Float.parseFloat(val);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
    }

    public float getFloat(String key) {
        return getFloat(key, 0.0F);
    }

    public double getDouble(String key, double defaultValue) {
        String val = get(key);
        if (val == null) {
            return defaultValue;
        } else {
            try {
                return Double.parseDouble(val);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
    }

    public double getDouble(String key) {
        return getDouble(key, 0.0D);
    }
}
