package com.netease.snailreader.service.readtime.impl.util;

import java.math.BigInteger;

import com.netease.snailreader.service.readtime.impl.entity.Book;

/**
 * @author xuqiang
 */
public class BookUtil {

    public static BigInteger IMAGE_VIEW = BigInteger.valueOf(1);

    public static BigInteger NEW_RANK_FILTER = BigInteger.valueOf(1 << 1);

    public static BigInteger NO_SHARE_READ = BigInteger.valueOf(1 << 2);

    public static BigInteger HAS_FAST_READ = BigInteger.valueOf(1 << 3);

    public static BigInteger IS_VIP_BOOK = BigInteger.valueOf(1 << 4);

    public static boolean hasFeature(Book book, BigInteger feature) {
        BigInteger features = getFeatures(book);
        features = features.and(feature);
        return feature.equals(features);
    }

    public static void setFeature(Book book, BigInteger feature) {
        BigInteger features = getFeatures(book);
        features = features.or(feature);
        book.setFeature(features);
    }

    public static void clearFeature(Book book, BigInteger feature) {
        BigInteger features = getFeatures(book);
        features = features.and(feature.not());
        book.setFeature(features);
    }

    private static BigInteger getFeatures(Book book) {
        BigInteger features = book.getFeature();
        if (features == null) {
            features = BigInteger.valueOf(0);
        }
        return features;
    }
}

