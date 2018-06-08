package com.netease.snailreader.service.readtime.impl.entity.free;

import java.io.Serializable;

public class Point implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2215722435124058633L;
	private double lng;//经度
	private double lat;//纬度
	public Point(double lng, double lat) {
		this.lng = lng;
		this.lat = lat;
	}
	public Point() {}
	public double getLng() {
		return lng;
	}
	public void setLng(double lng) {
		this.lng = lng;
	}
	public double getLat() {
		return lat;
	}
	public void setLat(double lat) {
		this.lat = lat;
	}
}
