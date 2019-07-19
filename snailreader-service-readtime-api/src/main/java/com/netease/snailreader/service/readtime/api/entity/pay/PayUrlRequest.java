package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author xuqiang
 * @since 2019-07-11
 */
public class PayUrlRequest extends PayRequest implements Serializable {

    private static final long serialVersionUID = -6112573815982954001L;

    private String returnUrl;

    public String getReturnUrl() {
        return returnUrl;
    }

    public PayUrlRequest setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
        return this;
    }
}
