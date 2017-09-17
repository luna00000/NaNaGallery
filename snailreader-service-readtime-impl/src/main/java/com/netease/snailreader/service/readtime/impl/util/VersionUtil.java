package com.netease.snailreader.service.readtime.impl.util;

import org.apache.commons.lang3.StringUtils;

/**
 * Created On 07/26 2017
 *
 * @author hzpengjunjian@corp.netease.com
 */
public abstract class VersionUtil {

    public static boolean isVersion(String currentVersion, String targetVersion) {
        return compareTo(currentVersion, targetVersion) == 0;
    }

    public static boolean isLtVersion(String currentVersion, String targetVersion) {
        return compareTo(currentVersion, targetVersion) < 0;
    }

    public static boolean isLteVersion(String currentVersion, String targetVersion) {
        return compareTo(currentVersion, targetVersion) <= 0;
    }

    public static boolean isGtVersion(String currentVersion, String targetVersion) {
        return compareTo(currentVersion, targetVersion) > 0;
    }

    public static boolean isGteVersion(String currentVersion, String targetVersion) {
        return compareTo(currentVersion, targetVersion) >= 0;
    }

    /**
     * 将字符串版本号转为long类型，最多支持长度为4的版本号
     * <p>
     * Examples:
     * getLongVersion("1.0.3") = 0x0001000000030000L
     * getLongVersion("1.0.3.0") = 0x0001000000030000L
     * getLongVersion("1.0.3.1") = 0x0001000000030001L
     */
    public static long getLongVersion(String version) {
        if (StringUtils.isBlank(version)) {
            return 0;
        }
        String[] v = StringUtils.split(version, '.');
        int length = v.length;
        if (length > 4) {
            throw new IllegalArgumentException("unsupported version length > 4");
        }
        long longVersion = 0;
        for (int i = 0; i < 4; i++) {
            int number = i < length ? Integer.parseInt(v[i]) : 0;
            if (number < 0 || number > 0x7FFF) {
                throw new IllegalArgumentException("unsupported version number, valid range [0, 0x7FFF]");
            }
            longVersion <<= 16;
            longVersion += number;
        }
        return longVersion;
    }

    public static String getStringVersion(long version) {
        return getStringVersion(version, 3);
    }

    /**
     * 将通过方法{@link #getLongVersion}得到的long型版本号转回字符串类型
     * <p>
     * Examples:
     * getVersion(0x4d2007b007b0000L, 3) = "1234.123.123"
     * getVersion(0x0001000000000000L, 2) = "1.0"
     * getVersion(0x0001000000000000L, 4) = "1.0.0.0"
     * getVersion(0x0001000000030000L, 3) = "1.0.3"
     * getVersion(0x0001000000030000L, 2) = "1.0"
     *
     * @param length 返回的字符串版本号长度
     */
    public static String getStringVersion(long version, int length) {
        if (length < 1 || length > 4) {
            throw new IllegalArgumentException("unsupported version length, valid range [1, 4]");
        }
        int[] v = new int[4];
        for (int i = 0; i < 4; i++) {
            v[3 - i] = (int) ((version >> (16 * i)) & 0x7FFF);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(v[0]);
        for (int i = 1; i < length; i++) {
            sb.append('.');
            sb.append(v[i]);
        }
        return sb.toString();
    }

    /**
     * 比较两个版本号
     *
     * @return -1 小于；0，等于；1，大于
     */
    public static int compareTo(String ver1, String ver2) {
        long longVer1 = getLongVersion(ver1);
        long longVer2 = getLongVersion(ver2);
        return Long.compare(longVer1, longVer2);
    }
}
