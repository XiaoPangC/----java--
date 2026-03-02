package com.zjwl.packagetool.module.resource.impl.manager;

import java.io.*;
import java.util.*;
import java.util.regex.*;

public class ResourcesTxtConverter {
    public static void main(String inputFile,String outputFile) {
        // 输入和输出文件路径
//        String inputFile = "resources.txt";      // 原始 resources.txt 文件路径
//        String outputFile = "resources_map.txt"; // 输出的目标格式文件路径

        // 存储转换后的资源映射（可选：直接加载到 Map 中）
        Map<String, String> resourceMap = new LinkedHashMap<>();

        // 正则表达式匹配资源行
        // 示例行：resource 0x7f0a02e3 id/compliance_info PUBLIC
//        Pattern pattern = Pattern.compile(
//            "resource\\s+(0x[0-9a-fA-F]+)\\s+(id|style|string|drawable|layout|attr|anim|color|interpolator|integer|animator|xml|dimen|bool|raw|plurals|mipmap|font|array)/([^\\s]+)"
//        );
        Pattern pattern = Pattern.compile(
                "resource\\s+(0x[0-9a-fA-F]+)\\s+([a-zA-Z]+)/([^\\s]+)"
        );
        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
             BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {

            String line;
            while ((line = br.readLine()) != null) {
                Matcher matcher = pattern.matcher(line.trim());
                if (matcher.find()) {
                    String resourceId = matcher.group(1);      // 如 0x7f0a02e3
                    String resourceType = matcher.group(2);    // 如 id, style, string
                    String resourceName = matcher.group(3);    // 如 compliance_info

                    // 修正资源类型（因为 resources.txt 中的 "id" 可能是占位符）
                    // 这里假设 "id" 实际对应的是 "string" 类型（需根据实际情况调整）
                    String actualType = resourceType;
                    // 构造目标格式的键值对
                    String key = actualType + "/" + resourceName; // 如 "string/compliance_info"
                    String value = resourceId;                   // 如 "0x7f0a02e3"

                    // 存储到 Map 中（可选）
                    resourceMap.put(key, value);

                    // 写入输出文件
                    bw.write(key + " = " + value);
                    bw.newLine();
                }
            }

            System.out.println("转换完成！结果已保存到: " + outputFile);
            System.out.println("共处理 " + resourceMap.size() + " 条资源记录。");

        } catch (IOException e) {
            System.err.println("处理文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
//
//        // 示例：如何从 Map 中读取资源 ID（可选）
//        // 假设需要将资源 ID 存入一个 Map<String, Integer>（十六进制字符串转十进制）
//        Map<String, Integer> resource IdMap = new HashMap<>();
//        for (Map.Entry<String, String> entry : resourceMap.entrySet()) {
//            String key = entry.getKey();
//            String hexValue = entry.getValue();
//            int intValue = Integer.parseInt(hexValue.substring(2), 16); // 去掉 "0x" 并转为十进制
//            resourceIdMap.put(key, intValue);
//        }
//
//        // 使用示例
//        Integer exampleId = resourceIdMap.get("string/compliance_info");
//        System.out.println("compliance_info 的 ID (十进制): " + exampleId);
//        System.out.println("compliance_info 的 ID (十六进制): " + Integer.toHexString(exampleId));
    }
}