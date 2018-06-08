package com.netease.snailreader.service.readtime.impl.util;

import java.math.BigDecimal;

import com.netease.snailreader.service.readtime.impl.entity.free.Point;

/**
 * 计算坐标点与免费阅读地点关系的工具类
 * @author hzwangxinmeng
 *
 */
public class LocationUtil {

	public static boolean isPointInCircle(Point point, String coordinate) {
		Circle circle = new Circle(coordinate);
		
		return false;
	}
	
	public static Integer getDistance(Point point1, Point point2) {
		point1.setLng(getLoop(point1.getLng()));
	}
	
	public static void changeLng(Point point) {
		
	}
	
	private double getLoop(double v, double a, double b) {
		while( v > b) {
			v -= b - a;
		}
		while(v < a) {
			v += b - a;
		}
		return v;
	}
}

class Circle {
	
	private Point point;//圆心
	private Integer radius;//半径，单位米
	public Circle(String coordinate) {
		String[] location = coordinate.split(";");
		String[] ll = location[0].split(",");
		this.point.setLng(Double.parseDouble(ll[0]));
		this.point.setLat(Double.parseDouble(ll[1]));
		this.radius = Integer.parseInt(location[1]);
	}
	public Point getPoint() {
		return point;
	}
	public void setPoint(Point point) {
		this.point = point;
	}
	public Integer getRadius() {
		return radius;
	}
	public void setRadius(Integer radius) {
		this.radius = radius;
	}
}