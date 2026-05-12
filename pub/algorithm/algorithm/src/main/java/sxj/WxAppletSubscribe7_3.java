package com.netease.shortvideo.timer.bean.scan;

import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/**
 * 7-3 大山的数目
 * Drizzle 前往山地统计大山的数目，现在收到这片区域的地图，地图中用0（平地）和1（山峰）绘制而成，请你帮忙计算其中的大山数目。
 * 山总是被平地四面包围着，每一座山只能在水平或垂直方向上连接相邻的山峰而形成。一座山峰四面被平地包围，这个山峰也算一个大山。
 * 另外，你可以假设地图的四面都被平地包围着。
 * 输入格式:
 * 第一行输入M,N分别表示地图的行列，接下来M行每行输入N个数字表示地图。
 * 范围:
 * 对于 5% 的数据：M，N ≤ 10
 * 对于 100% 的数据：M，N ≤ 2000
 * 输出格式:
 * 输出一个整数表示大山的数目。
 * 输入样例:
 * 在这里给出一组输入。例如：
 * 4 5
 * 1 1 0 0 0
 * 1 1 0 0 0
 * 0 0 1 0 0
 * 0 0 0 1 1
 * 输出样例:
 * 在这里给出相应的输出。例如：
 * 3
 */
public class WxAppletSubscribe7_3 {

    public static void main(String[] args) {
        String s = "4 5\n" +
                "1 1 0 0 0\n" +
                "1 1 0 0 0\n" +
                "0 0 1 0 0\n" +
                "0 0 0 1 1";
        Scanner sc = new Scanner(s);
        String[] mn = sc.nextLine().split(" ");
        int m = Integer.parseInt(mn[0]);
        int n = Integer.parseInt(mn[1]);
        String[][] grid = new String[m][n];
        for (int i = 0; i < m; i++) {
            String[] link = sc.nextLine().split(" ");
            for (int j = 0; j < n; j++) {
                grid[i][j] = link[j];
            }
        }
        int count = 0;
        Set<Integer> remove = new HashSet<>();
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if ("1".equals(grid[i][j])) {
                    count++;
                    // 右
                    if (j + 1 < n) {
                        if ("1".equals(grid[i][j + 1])) {
                            if (!remove.contains(i * n + j + 1)) {
                                count--;
                                remove.add(i * n + j + 1);
                            }
                        }
                    }
                    // 下
                    if (i + 1 < m) {
                        if ("1".equals(grid[i + 1][j])) {
                            if (!remove.contains((i + 1) * n + j)) {
                                count--;
                                remove.add((i + 1) * n + j);
                            }
                        }
                    }
                }
            }
        }
        System.out.println(count);
    }

}
