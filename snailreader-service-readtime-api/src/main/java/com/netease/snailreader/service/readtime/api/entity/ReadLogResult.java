package com.netease.snailreader.service.readtime.api.entity;

import java.io.Serializable;

import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;

/**
 * @author baizhichao
 */
public class ReadLogResult implements Serializable {
    private static final long serialVersionUID = -4301858891310383764L;

    private FreeVerifyResult freeVerifyResult;

    public FreeVerifyResult getFreeVerifyResult() {
        return freeVerifyResult;
    }

    public void setFreeVerifyResult(FreeVerifyResult freeVerifyResult) {
        this.freeVerifyResult = freeVerifyResult;
    }
}
