package com.netease.shortvideo.timer.bean.scan;

import java.util.*;

/**
 * 7-19 奖励最顶尖的 K 名学生
 * 给定两个字符串数组 positive_feedback 和 negative_feedback ，分别包含表示正面的和负面的词汇。不会 有单词同时是正面的和负面的。
 * positive_feedback = ["smart","brilliant","studious"]
 * negative_feedback = ["not"]
 * 一开始，每位学生分数为 0 。每个正面的单词会给学生的分数 加 3 分，每个负面的词会给学生的分数 减  1 分。
 * 给你 n 个学生的评语，用一个下标从 0 开始的字符串数组 report 和一个下标从 0 开始的整数数组 student_id 表示，其中 student_id[i] 表示这名学生的 ID ，这名学生的评语是 report[i] 。每名学生的 ID 互不相同。
 * 给你一个整数 k ，请你返回按照得分 从高到低 最顶尖的 k 名学生。如果有多名学生分数相同，ID 越小排名越前。
 * 输入格式:
 * 五部分：正向评语数组positive_feedback，负向评价数组negative_feedback，评语数组report，学生ID数组ID，输出top几名k
 * 以-连接：
 * 输出格式:
 * 最顶尖学生的ID数组
 * 注：拼接字符串时，如果是多个学生的情况，如[1, 2, 3]，需要拼接 ‘, ‘，逗号后面要带上空格
 * 输入样例:
 * 在这里给出一组输入。例如：
 * ["smart","brilliant","studious"]-["not"]-["this student is studious","the student is smart"]-[1,2]-1
 * 输出样例:
 * 在这里给出相应的输出。例如：
 * [1]
 * 解析：
 * 两名学生都有 1 个正面词汇，都得到 3 分，学生 1 的 ID 更小所以排名更前。
 */
public class WxAppletSubscribe7_19 {
    public static void main(String[] args) {
        String[] parts = new Scanner(System.in).nextLine().split("-");
        List<String> positive_feedback = Arrays.asList(parts[0].replaceAll("[\\[\\]\"]", "").split(","));
        List<String> negative_feedback = Arrays.asList(parts[1].replaceAll("[\\[\\]\"]", "").split(","));
        String[] reports = parts[2].replaceAll("[\\[\\]\"]", "").split(",");
        String[] studentIds = parts[3].replaceAll("[\\[\\]]", "").split(",");
        List<StudentScore> studentScores = new ArrayList<>();
        for (int i = 0; i < reports.length; i++) {
            int score = 0;
            for (String word : reports[i].split("\\s+")) {
                if (positive_feedback.contains(word)) {
                    score += 3;
                } else if (negative_feedback.contains(word)) {
                    score -= 1;
                }
            }
            studentScores.add(new StudentScore(Integer.parseInt(studentIds[i]), score));
        }
        Collections.sort(studentScores);
        List<String> topKIds = new ArrayList<>();
        for (int i = 0; i < Integer.parseInt(parts[4]) && i < studentScores.size(); i++) {
            topKIds.add(String.valueOf(studentScores.get(i).id));
        }
        System.out.println("[" + String.join(", ", topKIds) + "]");
    }
    static class StudentScore implements Comparable<StudentScore> {
        int id, score;
        StudentScore(int id, int score) {
            this.id = id; this.score = score;
        }
        @Override
        public int compareTo(StudentScore other) {
            if (this.score != other.score) {
                return other.score - this.score;
            }
            return this.id - other.id;
        }
    }
}
