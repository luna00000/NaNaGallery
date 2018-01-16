package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class IapReceiptInfo implements Serializable {
    private static final long serialVersionUID = -2220440182177145180L;

    //正在享受的试用商品id
    private String inTrialProductId;

    //正在享受的促销商品id
    private String inIntroductoryProductId;

    public String getInTrialProductId() {
        return inTrialProductId;
    }

    public void setInTrialProductId(String inTrialProductId) {
        this.inTrialProductId = inTrialProductId;
    }

    public String getInIntroductoryProductId() {
        return inIntroductoryProductId;
    }

    public void setInIntroductoryProductId(String inIntroductoryProductId) {
        this.inIntroductoryProductId = inIntroductoryProductId;
    }
}
