package com.zjwl.packagetool.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 任务耗时统计工具
 * 使用方式：
 * 1. TimeTracker.start("任务1");  // 开始计时
 * 2. TimeTracker.end("任务1");    // 结束计时
 * 3. System.out.println(TimeTracker.getDuration("任务1")); // 输出耗时
 */
public class TimeTracker {
    private static final ConcurrentHashMap<String, Long> startTimes = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> endTimes = new ConcurrentHashMap<>();

    /**
     * 开始计时
     * @param taskName 任务名称
     */
    public static void start(String taskName) {
        startTimes.put(taskName, System.currentTimeMillis());
        endTimes.remove(taskName); // 清除旧的结束时间
    }

    /**
     * 结束计时
     * @param taskName 任务名称
     */
    public static void end(String taskName) {
        if (startTimes.containsKey(taskName)) {
            endTimes.put(taskName, System.currentTimeMillis());
        }
    }

    /**
     * 获取任务耗时（格式：X分Y秒）
     * @param taskName 任务名称
     * @return 格式化后的耗时字符串
     */
    public static String getDuration(String taskName) {
        if (!startTimes.containsKey(taskName) || !endTimes.containsKey(taskName)) {
            return "任务未完成或未开始";
        }

        long durationMs = endTimes.get(taskName) - startTimes.get(taskName);
        return formatDuration(durationMs);
    }

    /**
     * 格式化毫秒时间为分秒
     * @param millis 毫秒数
     * @return 如 "2分15秒"
     */
    private static String formatDuration(long millis) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) - 
                      TimeUnit.MINUTES.toSeconds(minutes);
        return String.format("%d分%d秒", minutes, seconds);
    }

    /**
     * 获取原始耗时（毫秒）
     */
    public static long getDurationMillis(String taskName) {
        if (!startTimes.containsKey(taskName) || !endTimes.containsKey(taskName)) {
            return -1;
        }
        return endTimes.get(taskName) - startTimes.get(taskName);
    }
}