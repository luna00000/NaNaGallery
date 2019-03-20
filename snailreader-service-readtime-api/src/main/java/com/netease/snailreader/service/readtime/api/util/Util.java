package com.netease.snailreader.service.readtime.api.util;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author baizhichao
 */
public class Util {

    public static long parseTime(String time, String format) {
        if (time == null || "".equals(time)) {
            return 0;
        }
        try {
            return new SimpleDateFormat(format).parse(time).getTime();
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public static String formatTime(long time, String format) {
        return new SimpleDateFormat(format).format(new Date((time)));
    }

    public static BigDecimal centsToYuan(int cents) {
        return BigDecimal.valueOf(cents).divide(BigDecimal.valueOf(100));
    }

    public static int yuanToCents(BigDecimal yuan) {
        return yuan.multiply(BigDecimal.valueOf(100)).intValue();
    }
}
