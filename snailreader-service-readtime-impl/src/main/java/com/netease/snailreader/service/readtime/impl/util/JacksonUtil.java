package com.netease.snailreader.service.readtime.impl.util;

import java.io.IOException;
import java.text.SimpleDateFormat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @author baizhichao
 */
public class JacksonUtil {
    public static ObjectMapper getInstance() {
        return SingletonHolder.INSTANCE;
    }

    private static class SingletonHolder {
        private final static ObjectMapper INSTANCE = new ObjectMapper();

        private final static String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

        static {
            // 设置输出包含的属性
            // INSTANCE.setSerializationInclusion(Include.NON_NULL);
            // 设置输入时忽略JSON字符串中存在而Java对象实际没有的属性
            INSTANCE.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            INSTANCE.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
            INSTANCE.setDateFormat(new SimpleDateFormat(DEFAULT_DATE_FORMAT));
        }
    }

    public static String toString(Object obj) {
        return toString(getInstance(), obj);
    }

    public static String toString(ObjectMapper objectMapper, Object obj) {
        if (obj == null) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T> T readValue(String content, Class<T> valueType) {
        return readValue(getInstance(), content, valueType);
    }

    public static <T> T readValue(ObjectMapper objectMapper, String content, Class<T> valueType) {
        try {
            return objectMapper.readValue(content, valueType);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T treeToValue(TreeNode treeNode, Class<T> valueType) {
        return treeToValue(getInstance(), treeNode, valueType);
    }

    public static <T> T treeToValue(ObjectMapper objectMapper, TreeNode treeNode, Class<T> valueType) {
        try {
            return objectMapper.treeToValue(treeNode, valueType);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T extends JsonNode> T valueToTree(Object fromObject) {
        return valueToTree(getInstance(), fromObject);
    }

    public static <T extends JsonNode> T valueToTree(ObjectMapper objectMapper, Object fromObject) {
        return objectMapper.valueToTree(fromObject);
    }

    public static JsonNode readTree(String content) {
        return readTree(getInstance(), content);
    }

    public static JsonNode readTree(ObjectMapper objectMapper, String content) {
        try {
            return objectMapper.readTree(content);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T convertValue(Object fromObject, Class<T> toValueType) {
        return convertValue(getInstance(), fromObject, toValueType);
    }

    public static <T> T convertValue(ObjectMapper objectMapper, Object fromObject, Class<T> toValueType) {
        return objectMapper.convertValue(fromObject, toValueType);
    }
}
