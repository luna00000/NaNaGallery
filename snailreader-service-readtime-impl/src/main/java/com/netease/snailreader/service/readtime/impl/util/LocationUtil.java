package com.netease.snailreader.service.readtime.impl.util;

import java.util.ArrayList;
import java.util.List;

import com.netease.snailreader.service.readtime.impl.entity.free.Point;

/**
 * 计算坐标点与免费阅读地点关系的工具类
 * 
 * @author hzwangxinmeng
 *
 */
public class LocationUtil {
	
	public static final double EARTHRADIUS = 6370996.81;// 地球半径

	/**
	 * 判断点是否在圆内
	 * 
	 * @param point
	 * @param coordinate
	 * @return
	 */
	public static boolean isPointInCircle(Point point, String coordinate) {
		Circle circle = new Circle(coordinate);
		double distince = getDistance(point, circle.getPoint());
		if (distince <= circle.getRadius()) {
			return true;
		}
		return false;
	}

	/**
	 * 判断当前位置是否在多边形区域内
	 * 
	 * @param orderLocation
	 *            当前点
	 * @param partitionLocation
	 *            区域顶点
	 * @return
	 */
	public static boolean isPointInPolygon(Point point, String coordinate) {

		List<Point> pointList = new ArrayList<Point>();

		for (String str : coordinate.split(";")) {
			String[] points = str.split(",");
			Point p = new Point(Double.parseDouble(points[0]),Double.parseDouble(points[1]));
			pointList.add(p);
		}
		return IsPtInPoly(point, pointList);
	}

	/**
	 * 判断点是否在多边形内，如果点位于多边形的顶点或边上，也算做点在多边形内，直接返回true
	 * 
	 * @param point
	 *            检测点
	 * @param pts
	 *            多边形的顶点
	 * @return 点在多边形内返回true,否则返回false
	 */
	public static boolean IsPtInPoly(Point point, List<Point> pts) {

		int N = pts.size();
		boolean boundOrVertex = true; // 如果点位于多边形的顶点或边上，也算做点在多边形内，直接返回true
		int intersectCount = 0;// cross points count of x
		double precision = 2e-10; // 浮点类型计算时候与0比较时候的容差
		Point p1, p2;// neighbour bound vertices
		Point p = point; // 当前点

		p1 = pts.get(0);// left vertex
		for (int i = 1; i <= N; ++i) {// check all rays
			if (p.equals(p1)) {
				return boundOrVertex;// p is an vertex
			}

			p2 = pts.get(i % N);// right vertex
			if (p.getLat() < Math.min(p1.getLat(), p2.getLat())
					|| p.getLat() > Math.max(p1.getLat(), p2.getLat())) {// ray is outside of our interests
				p1 = p2;
				continue;// next ray left point
			}

			if (p.getLat() > Math.min(p1.getLat(), p2.getLat())
					&& p.getLat() < Math.max(p1.getLat(), p2.getLat())) {// ray is outside of our interests
				if (p.getLng() <= Math.max(p1.getLng(), p2.getLng())) {// x is before of ray
					if (p1.getLat() == p2.getLat()
							&& p.getLng() >= Math.min(p1.getLng(), p2.getLng())) {// overlies on a horizontal ray
						return boundOrVertex;
					}

					if (p1.getLng() == p2.getLng()) {// ray is vertical
						if (p1.getLng() == p.getLng()) {// overlies on a vertical ray
							return boundOrVertex;
						} else {// before ray
							++intersectCount;
						}
					} else {// cross point on the left side
						double xinters = (p.getLat() - p1.getLat())
								* (p2.getLng() - p1.getLng())
								/ (p2.getLat() - p1.getLat()) + p1.getLng();// cross point of y
						if (Math.abs(p.getLng() - xinters) < precision) {// overlies on a ray
							return boundOrVertex;
						}

						if (p.getLng() < xinters) {// before ray
							++intersectCount;
						}
					}
				}
			} else {// special case when ray is crossing through the vertex
				if (p.getLat() == p2.getLat() && p.getLng() <= p2.getLng()) {// p crossing over p2
					Point p3 = pts.get((i + 1) % N); // next vertex
					if (p.getLat() >= Math.min(p1.getLat(), p3.getLat())
							&& p.getLat() <= Math.max(p1.getLat(), p3.getLat())) {// p.x lies between p1.x & p3.x
						++intersectCount;
					} else {
						intersectCount += 2;
					}
				}
			}
			p1 = p2;// next ray left point
		}

		if (intersectCount % 2 == 0) {// 偶数在多边形外
			return false;
		} else { // 奇数在多边形内
			return true;
		}
	}

	public static double getDistance(Point point1, Point point2) {
		point1.setLng(getLoop(point1.getLng(), -180, 180));
		point2.setLng(getLoop(point2.getLng(), -180, 180));
		point1.setLat(getRange(point1.getLat(), -74, 74));
		point2.setLat(getRange(point2.getLat(), -74, 74));
		// 度转化为弧度
		double x1 = Math.PI * point1.getLng() / 180;
		double y1 = Math.PI * point1.getLat() / 180;
		double x2 = Math.PI * point2.getLng() / 180;
		double y2 = Math.PI * point2.getLat() / 180;
		return EARTHRADIUS
				* Math.acos((Math.sin(y1) * Math.sin(y2) + Math.cos(y1)
						* Math.cos(y2) * Math.cos(x2 - x1)));
	}

	// 限制经度范围
	public static double getLoop(double v, double a, double b) {
		while (v > b) {
			v -= b - a;
		}
		while (v < a) {
			v += b - a;
		}
		return v;
	}

	// 限制纬度范围
	public static double getRange(double v, double a, double b) {
		v = Math.max(v, a);
		v = Math.min(v, b);
		return v;
	}
	
    public static void main(String[] args) {  
        Point p = new Point();
        p.setLng(118.228117);
        p.setLat(31.830429);

        // 商业区域（百度多边形区域经纬度集合）  
        String partitionLocation = "30.1965208207,120.2002843175;30.1968499839,120.2016642857;30.1949164371,120.2021363545;30.1957001097,120.2003916058";  
        System.out.println(isPointInPolygon(p, partitionLocation));  
        
        String paString = "118.229117,31.830429;500";
        System.out.println(isPointInCircle(p, paString));
    }
}

class Circle {

	private Point point;// 圆心
	private Integer radius;// 半径，单位米

	public Circle(String coordinate) {
		String[] location = coordinate.split(";");
		String[] ll = location[0].split(",");
		this.point = new Point(Double.parseDouble(ll[0]), Double.parseDouble(ll[1]));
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