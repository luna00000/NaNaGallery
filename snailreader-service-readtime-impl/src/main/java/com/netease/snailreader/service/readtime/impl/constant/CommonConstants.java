package com.netease.snailreader.service.readtime.impl.constant;

import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Preconditions;
import com.netease.snailreader.common.component.constant.ConstantBinder;

public class CommonConstants {

    static {
        ConstantBinder.bind(CommonConstants.class, "UTF-8", "/constants.properties", "/services.properties");
    }

    public static String NOS_BASE_URL;

    /**
     * mode环境：online/pre/test/dev
     */
    public static String MODE;

    public static final AppEnvironment CURRENT_ENV = AppEnvironment.parse(MODE);

    public static String getNosUrl(String nosKey) {
        StringBuilder builder = new StringBuilder(NOS_BASE_URL);
        if (!NOS_BASE_URL.endsWith("/")) {
            builder.append('/');
        }
        builder.append(nosKey);
        return builder.toString();
    }

    public static String parseNosKey(String nosUrl) {
        Preconditions.checkArgument(StringUtils.startsWith(nosUrl, NOS_BASE_URL), "nosUrl invalid");
        return StringUtils.removeStart(StringUtils.removeStart(nosUrl, NOS_BASE_URL), "/");
    }
}
