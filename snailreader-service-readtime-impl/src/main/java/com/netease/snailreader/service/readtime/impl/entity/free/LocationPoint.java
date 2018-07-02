package com.netease.snailreader.service.readtime.impl.entity.free;

public class LocationPoint extends Point {

	/**
	 * 
	 */
	private static final long serialVersionUID = 197791748302734483L;
	private String wifiMacAddress;// mac地址
	private Long freeLocationId;//扫码免费看特定id
	public String getWifiMacAddress() {
		return wifiMacAddress;
	}
	public void setWifiMacAddress(String wifiMacAddress) {
		this.wifiMacAddress = wifiMacAddress;
	}
	public Long getFreeLocationId() {
		return freeLocationId;
	}
	public void setFreeLocationId(Long freeLocationId) {
		this.freeLocationId = freeLocationId;
	}
}
