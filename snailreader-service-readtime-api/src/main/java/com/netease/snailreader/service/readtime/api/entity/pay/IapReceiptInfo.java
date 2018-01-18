package com.netease.snailreader.service.readtime.api.entity.pay;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author baizhichao
 */
public class IapReceiptInfo implements Serializable {
    private static final long serialVersionUID = -2220440182177145180L;

    //凭据包含的所有transactionId
    private List<String> transactionIds = new ArrayList<>();

    //正在享受的试用商品id
    private String inTrialProductId;

    //正在享受的促销商品id
    private String inIntroductoryProductId;

    public List<String> getTransactionIds() {
        return transactionIds;
    }

    public void setTransactionIds(List<String> transactionIds) {
        this.transactionIds = transactionIds;
    }

    public void addTransactionId(String transactionId) {
        this.transactionIds.add(transactionId);
    }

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
