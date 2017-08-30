package com.netease.snailreader.service.readtime.impl.constant;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.netease.snailreader.common.component.enumeration.StringEnum;

/**
 * @author baizhichao
 */
public enum ResourceType implements StringEnum {
    //书籍
    BOOK("Book"),

    //书评
    BOOK_REVIEW("BookReview"),

    //用户
    USER("User"),

    //问题
    QUESTION("Question"),

    //回答
    ANSWER("Answer"),;

    private String stringValue;

    ResourceType(String stringValue) {
        this.stringValue = stringValue;
    }

    @Override
    @JsonValue
    public String getStringValue() {
        return stringValue;
    }

    @Override
    public boolean isNull() {
        return false;
    }

    @JsonCreator
    public static ResourceType parse(String stringValue) {
        for (ResourceType value : values()) {
            if (StringUtils.equals(value.getStringValue(), stringValue)) {
                return value;
            }
        }
        return null;
    }

    public static boolean contains(String stringValue) {
        return parse(stringValue) != null;
    }

    public static List<String> getValues(Collection<ResourceType> resourceTypes) {
        List<String> result = new ArrayList<String>(resourceTypes.size());
        for (ResourceType resourceType : resourceTypes) {
            result.add(resourceType.getStringValue());
        }
        return result;
    }
}
