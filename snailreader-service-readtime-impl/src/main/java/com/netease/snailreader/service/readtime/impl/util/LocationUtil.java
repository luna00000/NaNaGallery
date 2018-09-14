package com.netease.snailreader.service.readtime.impl.util;

import java.util.ArrayList;
import java.util.List;

import com.netease.snailreader.service.readtime.impl.entity.free.Point;

/**
 * 计算坐标点与免费阅读地点关系的工具类
 *
 * @author hzwangxinmeng
 */
public class LocationUtil {

    public static final double EARTH_RADIUS = 6370996.81;// 地球半径

    /**
     * 判断点是否在圆内
     *
     * @param point
     * @param coordinate
     * @return
     */
    public static boolean isPointInCircle(Point point, String coordinate) {
        Circle circle = new Circle(coordinate);
        double distance = getDistance(point, circle.getPoint());
        if (distance <= circle.getRadius()) {
            return true;
        }
        return false;
    }

    /**
     * 判断当前位置是否在多边形区域内
     *
     * @param point      当前点
     * @param coordinate 区域顶点
     * @return
     */
    public static boolean isPointInPolygon(Point point, String coordinate) {

        List<Point> pointList = new ArrayList<Point>();

        for (String str : coordinate.split(";")) {
            String[] points = str.split(",");
            Point p = new Point(Double.parseDouble(points[0]), Double.parseDouble(points[1]));
            pointList.add(p);
        }
        return IsPtInPoly(point, pointList);
    }

    /**
     * 判断点是否在多边形内，如果点位于多边形的顶点或边上，也算做点在多边形内，直接返回true
     *
     * @param point 检测点
     * @param pts   多边形的顶点
     * @return 点在多边形内返回true, 否则返回false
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
            if (p.getLatitude() < Math.min(p1.getLatitude(), p2.getLatitude()) ||
                p.getLatitude() > Math.max(p1.getLatitude(), p2.getLatitude())) {// ray is outside of our interests
                p1 = p2;
                continue;// next ray left point
            }

            if (p.getLatitude() > Math.min(p1.getLatitude(), p2.getLatitude()) &&
                p.getLatitude() < Math.max(p1.getLatitude(), p2.getLatitude())) {// ray is outside of our interests
                if (p.getLongitude() <= Math.max(p1.getLongitude(), p2.getLongitude())) {// x is before of ray
                    if (p1.getLatitude() == p2.getLatitude() && p.getLongitude() >= Math.min(p1.getLongitude(),
                                                                                             p2.getLongitude())) {// overlies on a horizontal ray
                        return boundOrVertex;
                    }

                    if (p1.getLongitude() == p2.getLongitude()) {// ray is vertical
                        if (p1.getLongitude() == p.getLongitude()) {// overlies on a vertical ray
                            return boundOrVertex;
                        } else {// before ray
                            ++intersectCount;
                        }
                    } else {// cross point on the left side
                        double xinters =
                                (p.getLatitude() - p1.getLatitude()) * (p2.getLongitude() - p1.getLongitude()) /
                                (p2.getLatitude() - p1.getLatitude()) + p1.getLongitude();// cross point of y
                        if (Math.abs(p.getLongitude() - xinters) < precision) {// overlies on a ray
                            return boundOrVertex;
                        }

                        if (p.getLongitude() < xinters) {// before ray
                            ++intersectCount;
                        }
                    }
                }
            } else {// special case when ray is crossing through the vertex
                if (p.getLatitude() == p2.getLatitude() && p.getLongitude() <= p2.getLongitude()) {// p crossing over p2
                    Point p3 = pts.get((i + 1) % N); // next vertex
                    if (p.getLatitude() >= Math.min(p1.getLatitude(), p3.getLatitude()) && p.getLatitude() <=
                                                                                           Math.max(p1.getLatitude(),
                                                                                                    p3.getLatitude())) {// p.x lies between p1.x & p3.x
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
        point1.setLongitude(getLoop(point1.getLongitude(), -180, 180));
        point2.setLongitude(getLoop(point2.getLongitude(), -180, 180));
        point1.setLatitude(getRange(point1.getLatitude(), -74, 74));
        point2.setLatitude(getRange(point2.getLatitude(), -74, 74));
        // 度转化为弧度
        double x1 = Math.PI * point1.getLongitude() / 180;
        double y1 = Math.PI * point1.getLatitude() / 180;
        double x2 = Math.PI * point2.getLongitude() / 180;
        double y2 = Math.PI * point2.getLatitude() / 180;
        return EARTH_RADIUS *
               Math.acos((Math.sin(y1) * Math.sin(y2) + Math.cos(y1) * Math.cos(y2) * Math.cos(x2 - x1)));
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
        Point p = new Point(120.189860, 30.191773);

        // 商业区域（百度多边形区域经纬度集合）
        String partitionLocation = "120.18763425608805,30.193129029918328;120.1907196438807,30.193431062120617;120.19114360352968,30.191361595908397;120.18791730268323,30.191201938645488";
        System.out.println(isPointInPolygon(p, partitionLocation));

        String paString = "120.220909,30.296275;300";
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