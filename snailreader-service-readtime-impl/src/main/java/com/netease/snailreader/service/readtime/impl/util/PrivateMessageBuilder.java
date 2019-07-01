package com.netease.snailreader.service.readtime.impl.util;

import java.util.HashMap;
import java.util.Map;

import com.netease.snailreader.common.util.JacksonUtil;

/**
 * @author baizhichao
 */
public class PrivateMessageBuilder {

    public static TextLinkBuilder newTextLinkBuilder() {
        return new TextLinkBuilder();
    }

    public static TextLinkBuilder newTextLinkBuilder(String text) {
        return new TextLinkBuilder().text(text);
    }

    public static ResourceLinkBuilder newBookBuilder(long bookId) {
        return new ResourceLinkBuilder("book", String.valueOf(bookId));
    }

    public static ResourceLinkBuilder newBookReviewBuilder(long bookReviewId) {
        return new ResourceLinkBuilder("bookReview", String.valueOf(bookReviewId));
    }

    public static ResourceLinkBuilder newQuestionBuilder(long questionId) {
        return new ResourceLinkBuilder("question", String.valueOf(questionId));
    }

    public static class TextLinkBuilder {

        private StringBuilder builder = new StringBuilder();

        public TextLinkBuilder text(String text) {
            builder.append(text);
            return this;
        }

        public TextLinkBuilder newLine() {
            builder.append('\n');
            return this;
        }

        public TextLinkBuilder link(String text, String link) {
            builder.append('[').append(text).append(']').append('(').append(link).append(')');
            return this;
        }

        public String build() {
            return builder.toString();
        }
    }

    public static class ResourceLinkBuilder {
        private Map<String, Object> map = new HashMap<>();

        public ResourceLinkBuilder(String type, String id) {
            type(type, id);
        }

        public ResourceLinkBuilder type(String type, String id) {
            map.put("snailMessageType", type);
            map.put("id", id);
            return this;
        }

        public ResourceLinkBuilder desc(String desc) {
            map.put("desc", desc);
            return this;
        }

        public ResourceLinkBuilder title(String title) {
            map.put("title", title);
            return this;
        }

        public ResourceLinkBuilder author(String author) {
            map.put("author", author);
            return this;
        }

        public ResourceLinkBuilder imageUrl(String imageUrl) {
            map.put("imageUrl", imageUrl);
            return this;
        }

        public String build() {
            return JacksonUtil.toString(map);
        }
    }
}
