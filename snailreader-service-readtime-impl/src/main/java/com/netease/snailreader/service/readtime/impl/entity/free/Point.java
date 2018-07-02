package com.netease.snailreader.service.readtime.impl.entity.free;

import java.io.Serializable;

public class Point implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2215722435124058633L;
	private double longitude;//经度
	private double latitude;//纬度
	public Point(double lng, double lat) {
		this.longitude = lng;
		this.latitude = lat;
	}
	public Point() {}
	public double getLongitude() {
		return longitude;
	}
	public void setLongitude(double longitude) {
		this.longitude = longitude;
	}
	public double getLatitude() {
		return latitude;
	}
	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}
}
