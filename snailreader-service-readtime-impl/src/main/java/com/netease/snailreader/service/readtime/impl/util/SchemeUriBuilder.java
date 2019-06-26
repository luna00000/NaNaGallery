package com.netease.snailreader.service.readtime.impl.util;

import com.netease.snailreader.common.component.uri.UriBuilder;
import com.netease.snailreader.service.readtime.impl.constant.CommonConstants;

/**
 * @author xuqiang
 */
public class SchemeUriBuilder extends UriBuilder {

    private static final long serialVersionUID = -4301873050513504085L;

    public SchemeUriBuilder(String path) {
        super(CommonConstants.APP_SCHEME + path);
    }

    public SchemeUriBuilder(String path, String charset) {
        super(CommonConstants.APP_SCHEME + path, charset);
    }

    public SchemeUriBuilder(String path, boolean ignoreEmptyParam) {
        super(CommonConstants.APP_SCHEME + path, "UTF-8", ignoreEmptyParam);
    }

    public SchemeUriBuilder(String path, String charset, boolean ignoreEmptyParam) {
        super(CommonConstants.APP_SCHEME + path, charset, ignoreEmptyParam);
    }

    /**
     * 书籍详情
     */
    public static String bookDetail(long bookId) {
        return new SchemeUriBuilder("bookdetail").add("bookId", bookId).toUri();
    }

    /**
     * webview页，url不需要encode
     */
    public static String webview(String url, boolean inside) {
        return new SchemeUriBuilder("webview").add("url", url).add("inside", inside).toUri();
    }

    /**
     * 用户个人主页
     */
    public static String userInfo(String uuid) {
        return new SchemeUriBuilder("userinfo").add("uuid", uuid).toUri();
    }

    /**
     * 共读广场页
     */
    public static String shareReadSquare(long bookId) {
        return new SchemeUriBuilder("shareReadSquare").add("bookId", bookId).toUri();
    }

    /**
     * 礼品卡页
     */
    public static String giftCard() {
        return new SchemeUriBuilder("giftCard").toUri();
    }

    /**
     * 书城分类
     */
    public static String category(long moduleId, long entryId, boolean hideHeader) {
        return new SchemeUriBuilder("category").add("moduleId", moduleId).add("entryId", entryId)
                                               .add("hideHeader", hideHeader).toUri();
    }

    /**
     * 书籍正文
     */
    public static String bookContent(Long bookId) {
        return new SchemeUriBuilder("bookcontent").add("bookId", bookId).toUri();
    }

    /**
     * 共读消息
     */
    public static String messageShareRead() {
        return new SchemeUriBuilder("messageShareRead").toUri();
    }

    /**
     * 商品详情
     */
    public static String productDetail(long productId, String skuId) {
        return new SchemeUriBuilder("product").add("productId", productId).add("skuId", skuId).toUri();
    }
}
