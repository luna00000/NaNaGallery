package com.netease.snailreader.service.readtime.api.entity;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.netease.snailreader.service.readtime.api.entity.free.FreeVerifyResult;

/**
 * @author baizhichao
 */
public class ReadLogResult implements Serializable {
    private static final long serialVersionUID = -4301858891310383764L;

    @JsonIgnore
    private boolean singleMode;

    private FreeVerifyResult freeVerifyResult;

    public ReadLogResult(boolean singleMode) {
        this.singleMode = singleMode;
    }

    public boolean isSingleMode() {
        return singleMode;
    }

    public void setSingleMode(boolean singleMode) {
        this.singleMode = singleMode;
    }

    public FreeVerifyResult getFreeVerifyResult() {
        return freeVerifyResult;
    }

    public void setFreeVerifyResult(FreeVerifyResult freeVerifyResult) {
        this.freeVerifyResult = freeVerifyResult;
    }
}
