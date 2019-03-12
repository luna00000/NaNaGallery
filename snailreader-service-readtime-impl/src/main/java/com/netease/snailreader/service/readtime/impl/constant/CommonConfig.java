package com.netease.snailreader.service.readtime.impl.constant;

import java.time.Duration;

public class CommonConfig {

    public static boolean DEV_MODE = ENV.DEV_ENV || ENV.TEST_ENV;

    public static boolean PRODUCT_MODE = ENV.PRE_ENV || ENV.ONLINE_ENV;

    public interface ENV {
        boolean DEV_ENV = "dev".equalsIgnoreCase(CommonConstants.MODE);

        boolean TEST_ENV = "test".equalsIgnoreCase(CommonConstants.MODE);

        boolean PRE_ENV = "pre".equalsIgnoreCase(CommonConstants.MODE);

        boolean ONLINE_ENV = "online".equalsIgnoreCase(CommonConstants.MODE);
    }

    public interface Key {
        /**
         * 客户端默认加密向量
         */
        byte[] DEFAULT_IV = new byte[]{ 8, 0, 6, 8, 5, 0, 0, 7, 7, 8, 9, 9, 9, 3, 2, 1 };

        /**
         * 客户端默认加密密钥
         */
        byte[] DEFAULT_KEY = new byte[]{ 0x6e, 0x69, 0x64, 0x5f, 0x61, 0x61, 0x05, 0x02, 0x32, 0x3f, 0x32, 0x40, 0x5e,
                                         0x7e, 0x61, 0x13 };

        /**
         * 平台的私钥信息，用于RSA加密
         */
        String PRIVATE_KEY = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAN+nkDY3uA2EaSoVxdSxZ3+WIeiehDIGmGSr9jhAQRKMiuLfekxxIL9qsFYXFzn5JPcnA6cZpn/gNzhV+N8HQ72wpFOAcs1yrMvN/kc1o2a2pl8AUr4Y+voztdFgg1oDIhQHd4TB6JJq90BZQasn9HPbhnfAM3puCmjI8Y0y7EuLAgMBAAECgYAJmmpIya+vdOYHFpQ+A7gL9GhUUqoec8YLXI7f73Jb14kHIM1hhuH/FheoOqmWpan+qsAvZpyNlRUJ6DcdbHRuFh9L4DHMpxFscK1pobxNB/vu7oeMd3fQV9DGlxFCjoaoYoA5GJUeViI/jEqQ7W2XmKt9It7oh9xwvIhs5FvE8QJBAPW1A5Ncd/bHs4cN5zG82OZ2uDpUuPhV1i4hO2Da1+U/7AVcU8WbYPQjrAyBcve49AEpQ0sKGpOyeNgS0IsGdQ0CQQDpBg5KF4fN8j1im73Lr1qo+s2rBTURsyr4MkwkbN0cIqotWrpIVgZpIJJuZpcqXOJx09ot1Y0WetEabinvV8z3AkA6SqN6hml/hok09TtwNVlP88JpNEhdwh95+jBYHhMyNCQOcYT+UIqD4SKkJOHdm2doDx4D43XCrIi22l/XW8TRAkAhPcjqDuNDoMva9kaj+NbhBi4yuGJyrPFzSJGOHK2KJvPJ1oh+ay8s7gWVlDL6SxfOjx8vrKgczdZog9CdoRPPAkBRGK3X6KnwalSyuRBWVNyUGXFScFbtw7VTTlDAgrkeH+brGs4ppO/SMfsvTqIMSPTMj1FZZYDnNZHqqCWHBIyQ";

        /**
         * 平台的公钥信息，用于RSA加密，随客户端发布，不可随意变动
         */
        String PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDfp5A2N7gNhGkqFcXUsWd/liHonoQyBphkq/Y4QEESjIri33pMcSC/arBWFxc5+ST3JwOnGaZ/4Dc4VfjfB0O9sKRTgHLNcqzLzf5HNaNmtqZfAFK+GPr6M7XRYINaAyIUB3eEweiSavdAWUGrJ/Rz24Z3wDN6bgpoyPGNMuxLiwIDAQAB";
    }

    public interface Limit {
        /**
         * 最大允许关注数
         */
        int MAX_FOLLOW_COUNT = DEV_MODE ? 1000 : 1000;

        /**
         * 允许拥有最大书单数
         */
        int MAX_SUB_BOOK_LIST = DEV_MODE ? 1000 : 1000;

        /**
         * 书单允许添加书籍数
         */
        int MAX_BOOK_LIST_ITEM = DEV_MODE ? 1000 : 1000;

        /**
         * 书评最多允许书籍数
         */
        int MAX_BOOK_REVIEW_BOOK_ITEM = 1000;

        /**
         * 问题最大长度
         */
        int QUESTION_MAX_LENGTH = 100;

        /**
         * 问题最多邀请的人数
         */
        int QUESTION_MAX_INVITE_USER = 20;

        /**
         * 回答最大长度
         */
        int ANSWER_MAX_LENGTH = 10000;

        /**
         * 回答摘要最大长度
         */
        int ANSWER_SUMMARY_MAX_LENGTH = 250;
    }

    public interface UserId {
        /**
         * 蜗小牛账号ID，有实体账号对应
         */
        long USER_ID_WXN = DEV_MODE ? 6039L : 1167L;

        /**
         * 蜗小牛账号UUID，有实体账号对应
         */
        String UUID_WXN = DEV_MODE ? "479bcf687d0e4f369072c60681c0a2a6" : "ea692b2fe1da4eb0a295f8f4ab5b992e";

        /**
         * 蜗牛福利号ID，有实体账号对应
         */
        long USER_ID_WELFARE = DEV_MODE ? 19262L : 1428644L;

        /**
         * 蜗牛福利号UUID，有实体账号对应
         */
        String UUID_WELFARE = DEV_MODE ? "3c7983603b1f456395fa18da27201ed0" : "e99d7aa7c5094f2daa1575847ef10353";

        /**
         * 蜗牛活动账号UUID
         */
        String UUID_WNHD = DEV_MODE ? "97a7e571b30c42deb12a48607446f256" : "daedf833b9704b238aec1f7342b36f7c";

        /**
         * 全局通用配置项划分到该用户下，虚拟账号，没有实体账号对应
         */
        long USER_ID_SHARE_CONFIG = 0;
    }

    public interface Ip {
        /**
         * 杭州办公网ip
         */
        String OFFICIAL_IPS = "114.113.197.131, 114.113.197.132, 223.252.194.101, 223.252.194.102, 59.111.3.100, 59.111.198.100, 59.111.198.101, 59.111.198.102, 123.58.160.131, 123.58.160.138";

        /**
         * 杭州official vpn ip
         */
        String OFFICIAL_VPN = "106.2.124.164, 223.252.202.68";
    }

    public interface MQ {
        /**
         * 消息默认交换器
         */
        String DEFAULT_EXCHANGE = "snailreader_protocol";

        /**
         * 用于aso idfa上报的交换器
         */
        String ASO_EXCHANGE = "comic.aso.idfa";
    }

    public interface SPEL {
        /**
         * 用于判断当前是否处于开发环境的spel表达式
         */
        String DEV_MODE = "T(com.netease.snailreader.service.readtime.impl.constant.CommonConfig).DEV_MODE";

        /**
         * 用于判断当前是否处于生产环境的spel表达式
         */
        String PRODUCT_MODE = "T(com.netease.snailreader.service.readtime.impl.constant.CommonConfig).PRODUCT_MODE";

        String DEV_ENV = "T(com.netease.snailreader.service.readtime.impl.constant.CommonConfig.ENV).DEV_ENV";

        String TEST_ENV = "T(com.netease.snailreader.service.readtime.impl.constant.CommonConfig.ENV).TEST_ENV";

        String PRE_ENV = "T(com.netease.snailreader.service.readtime.impl.constant.CommonConfig.ENV).PRE_ENV";

        String ONLINE_ENV = "T(com.netease.snailreader.service.readtime.impl.constant.CommonConfig.ENV).ONLINE_ENV";
    }

    public interface Mall {

        // 支付过期时间间隔
        long PAY_EXPIRE_INTERVAL = Duration.ofHours(2).toMillis();
    }
}
