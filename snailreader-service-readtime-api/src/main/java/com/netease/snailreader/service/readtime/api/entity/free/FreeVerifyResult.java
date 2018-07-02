package com.netease.snailreader.service.readtime.api.entity.free;

import java.io.Serializable;

/**
 * @author baizhichao
 */
public class FreeVerifyResult implements Serializable {

    private static final long serialVersionUID = 6234978536659022158L;

    private FreeLocation freeLocation;

    private boolean coordinateFlag;

    private boolean macFlag;

    public FreeVerifyResult(FreeLocation free, boolean coordinateFlag, boolean macFlag) {
		this.freeLocation = free;
		this.coordinateFlag = coordinateFlag;
		this.macFlag = macFlag;
	}
    
    public FreeVerifyResult() {}

	public FreeLocation getFreeLocation() {
        return freeLocation;
    }

    public void setFreeLocation(FreeLocation freeLocation) {
        this.freeLocation = freeLocation;
    }

    public boolean isCoordinateFlag() {
        return coordinateFlag;
    }

    public void setCoordinateFlag(boolean coordinateFlag) {
        this.coordinateFlag = coordinateFlag;
    }

    public boolean isMacFlag() {
        return macFlag;
    }

    public void setMacFlag(boolean macFlag) {
        this.macFlag = macFlag;
    }
}
