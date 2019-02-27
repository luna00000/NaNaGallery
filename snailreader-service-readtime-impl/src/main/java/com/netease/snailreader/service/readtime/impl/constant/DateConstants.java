package com.netease.snailreader.service.readtime.impl.constant;

public interface DateConstants {

    int SECONDS_PER_MINUTE = 60;

    int SECONDS_FIVE_MINUTES = 5 * SECONDS_PER_MINUTE;

    int SECONDS_TEN_MINUTES = 10 * SECONDS_PER_MINUTE;

    int SECONDS_HALF_HOUR = 30 * SECONDS_PER_MINUTE;

    int SECONDS_PER_HOUR = 60 * SECONDS_PER_MINUTE;

    int SECONDS_PER_DAY = 24 * SECONDS_PER_HOUR;

    int SECONDS_PER_WEEK = 7 * SECONDS_PER_DAY;

    int SECONDS_OF_TWO_WEEKS = 14 * SECONDS_PER_DAY;

    int SECONDS_PER_YEAR = 365 * SECONDS_PER_DAY;

    int MILLS_PER_HOUR = SECONDS_PER_HOUR * 1000;
}
