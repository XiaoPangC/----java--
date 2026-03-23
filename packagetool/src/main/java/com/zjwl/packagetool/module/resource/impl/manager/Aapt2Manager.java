package com.zjwl.packagetool.module.resource.impl.manager;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.util.ExeCmdInSubProcessUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.print.FLogger;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import brut.androlib.ApkBuilder;
import brut.androlib.Config;
import brut.androlib.exceptions.AndrolibException;
import brut.directory.ExtFile;

import static com.zjwl.packagetool.util.PrintUtil.print;

public class Aapt2Manager {
    private static final long POLL_INTERVAL_MS = 1000; // 轮询间隔，单位毫秒
    private static final long TIMEOUT_MS = 60000; // 最大等待时间，单位毫秒
    private static Map<String, String> publicMap = new HashMap<>();
    private static Map<String, String> publicSdkMap = new HashMap<>();

    private static Map<String, String> idsMap = new HashMap<>();

    /**
     * 主入口，
     * gamePublicXmlPath 游戏本身得xml
     *
     * @param sdkPublicXmlPath  sdk的public.xml
     * @param smaliPath         需要替换的smali文件夹
     * @param gameDecompilePath 需要生成差异文件的工作环境
     */
    public static void changeRIds(String gamePublicXmlPath, String sdkPublicXmlPath, String smaliPath, String gameDecompilePath) throws InterruptedException {
        String idsTxtPath = gameDecompilePath + File.separator + "ids.txt";
        String aapt2IdsTxtPath = gameDecompilePath + File.separator + "aapt2ids.txt";
        if (!new File(idsTxtPath).exists() && !new File(aapt2IdsTxtPath).exists()) {
            File m = new File(gameDecompilePath + File.separator + "AndroidManifest.xml");
            File r = new File(gameDecompilePath + File.separator + "res");
            String resDir = gameDecompilePath + File.separator + "resapk";
            if (!new File(resDir).exists()) {
                new File(resDir).mkdirs();
            }
            try {
                FileUtil.copyDir(gameDecompilePath + File.separator + "res",resDir + File.separator + "res");
           } catch (IOException e) {
                throw new RuntimeException(e);
            }
            File unknownFile = new File(gameDecompilePath + File.separator + "unknown");
            if (unknownFile.exists()){
                try {
                    FileUtil.copyDir(gameDecompilePath + File.separator + "unknown",resDir + File.separator + "unknown");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            try {
                FileUtil.copyFile(gameDecompilePath + File.separator + "AndroidManifest.xml",resDir+ File.separator + "AndroidManifest.xml");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            try {
                              FileUtil.copyFile(gameDecompilePath + File.separator + "apktool.yml",resDir + File.separator + "apktool.yml");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            // 在构建之前，修复资源文件中的私有引用和不支持的属性
            try {
                fixResourceFiles(new File(resDir, "res"));
            } catch (Exception e) {
                print("修复资源文件时发生异常: " + e.getMessage());
                e.printStackTrace();
            }
            try {
                ensureIdDeclarations(new File(resDir, "res"));
            } catch (Exception e) {
                print("补齐 @id 声明失败: " + e.getMessage());
                e.printStackTrace();
            }
            try {
                Aapt2Manager.aapt2GetIds(new File(resDir, "AndroidManifest.xml"), new File(resDir, "res"), gameDecompilePath);
                File aapt2IdsFile = new File(aapt2IdsTxtPath);
                if (aapt2IdsFile.exists() && !new File(idsTxtPath).exists()) {
                    FileUtil.copyFile(aapt2IdsTxtPath, idsTxtPath);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // 从 public.xml 中读取数据存储到 publicMap
            readPublicXml(gamePublicXmlPath, publicMap);
            readPublicXml(sdkPublicXmlPath, publicSdkMap);
//
//        // 从 ids.txt 中读取数据存储到 idsMap
            String idsSourcePath = new File(idsTxtPath).exists() ? idsTxtPath : aapt2IdsTxtPath;
            idsMap = readIdsFile(idsSourcePath);

            //用来给自己看的，无代码校验用途
//            outputMapsToFile(gameDecompilePath + File.separator + "output.txt", publicMap, idsMap);
//            outputMapsToFile(gameDecompilePath + File.separator + "outputsdk.txt", publicSdkMap, idsMap);
        }
//        // 替换文件夹及子文件夹中的文件中的 public.xml 中的 name 对应的 id 为 ids.txt 中的对应值
//        String folderPath = "smali"; // 替换为文件夹路径
        File folder = new File(smaliPath);
        FLogger.d("正在进行最耗时的使用最新id替换所有smali代码里面的id环节");
        processFolder(folder, publicMap,idsMap);
        processFolder(folder, publicSdkMap,idsMap);

        // 补充复制逻辑：确保 resapk 目录包含完整的打包所需文件
        String resDir = gameDecompilePath + File.separator + "resapk";
        File resApkFile = new File(resDir);
        if (!resApkFile.exists()) {
            resApkFile.mkdirs();
        }

        // 1. 复制当前处理的 smali 目录（已完成 ID 替换）到 resapk
        try {
            File smaliDir = new File(smaliPath);
            // 目标路径：resapk/smali 或 resapk/smali_classes2 等
            print("正在复制 smali 目录: " + smaliDir.getName());
            FileUtil.copyDir(smaliPath, resDir + File.separator + smaliDir.getName());
        } catch (IOException e) {
            e.printStackTrace();
            print("复制 smali 目录失败: " + e.getMessage());
        }

        // 2. 复制其他核心目录（如 lib, assets, kotlin 等）到 resapk
        // 排除已处理的 res, unknown, manifest 等
        // 使用 exists 检查避免重复复制（因为 changeRIds 可能会被多次调用）
        File sourceDir = new File(gameDecompilePath);
        File[] allFiles = sourceDir.listFiles();
        if (allFiles != null) {
            for (File file : allFiles) {
                String name = file.getName();
                // 排除列表：
                // - 已处理的资源和配置: res, unknown, AndroidManifest.xml, apktool.yml
                // - 输出/工作目录: resapk, build, dist
                // - 中间文件: ids.txt, public.xml 等
                // - Smali 目录: 上面已经单独处理
                if (name.equals("res") || name.equals("unknown") || 
                    name.equals("AndroidManifest.xml") || name.equals("apktool.yml") ||
                    name.equals("resapk") || name.equals("build") || name.equals("dist") || 
                    name.equals("ids.txt") || name.equals("public.xml") || name.equals("publicsdk.xml") || name.equals("resources.txt") ||
                    name.startsWith("smali")) {
                    continue;
                }

                File destFile = new File(resDir, name);
                if (!destFile.exists()) {
                    try {
                        print("正在复制资源文件: " + name);
                        if (file.isDirectory()) {
                            FileUtil.copyDir(file.getAbsolutePath(), destFile.getAbsolutePath());
                        } else {
                            FileUtil.copyFile(file.getAbsolutePath(), destFile.getAbsolutePath());
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                        print("复制文件失败: " + name + ", " + e.getMessage());
                    }
                }
            }
        }
    }

    // 递归修复资源文件中的问题
    private static void fixResourceFiles(File dir) {
        if (dir == null || !dir.exists()) return;
        
        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            if (file.isDirectory()) {
                fixResourceFiles(file);
            } else if (file.getName().endsWith(".xml")) {
                fixXmlFile(file);
            }
        }
    }

    private static void fixXmlFile(File file) {
        boolean modified = false;
        List<String> lines = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // 修复 android:lStar 属性未找到问题
                if (line.contains("android:lStar=")) {
                    line = line.replaceAll("\\s*android:lStar=\"[^\"]*\"", "");
                    modified = true;
                }
                
                // 修复 android:color/Purple_800 is private 问题
                if (line.contains("@android:color/Purple_800")) {
                    line = line.replace("@android:color/Purple_800", "#ff6a1b9a");
                    modified = true;
                }
                
                 // 修复 android:color/Purple_700 is private 问题
                if (line.contains("@android:color/Purple_700")) {
                    line = line.replace("@android:color/Purple_700", "#ff7b1fa2");
                    modified = true;
                }
                
                 // 修复 android:color/Purple_500 is private 问题
                if (line.contains("@android:color/Purple_500")) {
                    line = line.replace("@android:color/Purple_500", "#ff9c27b0");
                    modified = true;
                }
                
                 // 修复 android:color/Teal_200 is private 问题
                 if (line.contains("@android:color/Teal_200")) {
                     line = line.replace("@android:color/Teal_200", "#ff03dac5");
                     modified = true;
                 }
                 
                  // 修复 android:color/Teal_700 is private 问题
                 if (line.contains("@android:color/Teal_700")) {
                     line = line.replace("@android:color/Teal_700", "#ff018786");
                     modified = true;
                 }
                 
                 // 修复 android:color/accessibility_focus_highlight is private 问题
                 if (line.contains("@android:color/accessibility_focus_highlight")) {
                     line = line.replace("@android:color/accessibility_focus_highlight", "#bf008577");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_neutral1_10 is private 问题
                 if (line.contains("@android:color/system_neutral1_10")) {
                     line = line.replace("@android:color/system_neutral1_10", "#ffffffff");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_neutral1_50 is private 问题
                 if (line.contains("@android:color/system_neutral1_50")) {
                     line = line.replace("@android:color/system_neutral1_50", "#ff797b81");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_neutral1_100 is private 问题
                 if (line.contains("@android:color/system_neutral1_100")) {
                     line = line.replace("@android:color/system_neutral1_100", "#ff1c1b1f");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_neutral1_500 is private 问题
                 if (line.contains("@android:color/system_neutral1_500")) {
                     line = line.replace("@android:color/system_neutral1_500", "#ff9e9e9e"); // 近似灰
                     modified = true;
                 }
                 
                 // 修复 android:color/system_neutral2_100 is private 问题
                 if (line.contains("@android:color/system_neutral2_100")) {
                     line = line.replace("@android:color/system_neutral2_100", "#ff1c1b1f");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_accent1_100 is private 问题
                 if (line.contains("@android:color/system_accent1_100")) {
                     line = line.replace("@android:color/system_accent1_100", "#ff6750a4");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_accent1_600 is private 问题
                 if (line.contains("@android:color/system_accent1_600")) {
                     line = line.replace("@android:color/system_accent1_600", "#ff6750a4"); // 使用相近色
                     modified = true;
                 }
                 
                 // 修复 android:color/system_accent2_100 is private 问题
                 if (line.contains("@android:color/system_accent2_100")) {
                     line = line.replace("@android:color/system_accent2_100", "#ff625b71");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_accent2_600 is private 问题
                 if (line.contains("@android:color/system_accent2_600")) {
                     line = line.replace("@android:color/system_accent2_600", "#ff625b71"); // 使用相近色
                     modified = true;
                 }
                 
                 // 修复 android:color/system_accent3_100 is private 问题
                 if (line.contains("@android:color/system_accent3_100")) {
                     line = line.replace("@android:color/system_accent3_100", "#ff7d5260");
                     modified = true;
                 }
                 
                 // 修复 android:color/system_accent3_600 is private 问题
                 if (line.contains("@android:color/system_accent3_600")) {
                     line = line.replace("@android:color/system_accent3_600", "#ff7d5260"); // 使用相近色
                     modified = true;
                 }

                 // 修复资源中引用的未知属性
                 if (line.contains("?android:attr/lStar")) {
                     line = line.replace("?android:attr/lStar", "0");
                     modified = true;
                 }
                 
                 // 通用：替换所有 @android:color/system_ 开头的私有资源引用为白色或透明，防止报错
                 // 这是一个兜底策略，可能会影响显示效果，但能保证编译通过
                 if (line.contains("@android:color/system_")) {
                     line = line.replaceAll("@android:color/system_[\\w\\d_]+", "#00000000");
                     modified = true;
                 }
                
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        
        if (modified) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (String line : lines) {
                    bw.write(line);
                    bw.newLine();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void readPublicXml(String filePath, Map<String, String> map) {
        File xmlFile = new File(filePath);
        if (!xmlFile.exists()) {
            return;
        }
        try {
            // 使用 XML 解析器读取 public.xml 中的 name 和 id，存入 publicMap
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);

            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("public");

            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                //新增把type属性也记录
                String type = element.getAttribute("type");

                String name = element.getAttribute("name").replace(".", "_");
                String id = element.getAttribute("id");
                map.put(type+"/"+name, id);//模仿aapt2生成得模式
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static  HashMap<String, String> readIdsFile(String filePath) {
        HashMap<String, String> idsMap = new HashMap<>();
        File f = new File(filePath);
        if (!f.exists()) {
            return idsMap;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String t = line.trim();
                if (t.isEmpty()) {
                    continue;
                }
                String name = null;
                String id = null;

                String[] parts = t.split(" = ");
                if (parts.length == 2) {
                    name = parts[0].trim();
                    id = parts[1].trim();
                } else if (t.contains("=")) {
                    String[] parts2 = t.split("=");
                    if (parts2.length == 2) {
                        name = parts2[0].trim();
                        id = parts2[1].trim();
                    }
                } else {
                    String[] tokens = t.split("\\s+");
                    if (tokens.length >= 2) {
                        if (tokens[0].startsWith("0x")) {
                            id = tokens[0].trim();
                            name = tokens[1].trim();
                        } else if (tokens[1].startsWith("0x")) {
                            name = tokens[0].trim();
                            id = tokens[1].trim();
                        }
                    }
                }

                if (name != null && id != null && !name.isEmpty() && !id.isEmpty()) {
                    String key = extractLastName(name).replace(".", "_");
                    idsMap.put(key, id);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return idsMap;
    }

    public static String extractLastName(String fullName) {
        // 使用正则表达式来提取最后一个 / 后面的部分作为 key
//        String[] parts = fullName.split("/");
        String[] parts = fullName.split(":");//com.hnmj.xezc.bh:layout/abc_search_view = 0x7f090019
        return parts[parts.length - 1];
    }

    public static void outputMapsToFile(String filePath, Map<String, String> map1, Map<String, String> map2) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            // 输出 map1 的内容
            bw.write("Map 1:\n");
            for (Map.Entry<String, String> entry : map1.entrySet()) {
                bw.write(entry.getKey() + " = " + entry.getValue() + "\n");
            }
            bw.write("\n");

            // 输出 map2 的内容
            bw.write("Map 2:\n");
            for (Map.Entry<String, String> entry : map2.entrySet()) {
                bw.write(entry.getKey() + " = " + entry.getValue() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static Set<String> replacedLines = new HashSet<>(); // 记录已经替换过的行

    public static void dealStyleables(File file, Map<String, String> publicMap, Map<String, String> idsMap) {
        try {
            List<String> lines = new ArrayList<>();
            // 逐行读取文件内容
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    lines.add(line); // 将每行内容加入到列表中
                }
            }

            boolean contentChanged = false;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                boolean lineChanged = false; // 记录当前行是否已经替换过

                // 遍历 publicMap 进行替换
                for (Map.Entry<String, String> entry : publicMap.entrySet()) {
                    String idFromPublicXml = entry.getValue();
                    String idFromIdsTxt = idsMap.get(entry.getKey());

                    if (idFromIdsTxt != null && line.contains(idFromPublicXml) && !replacedLines.contains(line)) {
                        // 替换行中的内容
                        line = line.replace(idFromPublicXml, idFromIdsTxt);
                        replacedLines.add(line); // 记录已替换的行
                        lineChanged = true;
                        contentChanged = true;
                    }
                }

                // 更新列表中的当前行内容
                lines.set(i, line);

                // 打印替换信息
                if (lineChanged) {
//                    System.out.println("Replaced line " + i + ": " + line); // 可选打印替换的行信息
                }
            }

            // 如果内容有变化，则写回文件
            if (contentChanged) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    for (String line : lines) {
                        bw.write(line);
                        bw.newLine();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //修改smali文件里面的id
    public static void processFolder(File folder, Map<String, String> publicMap, Map<String, String> idsMap) {
        // 1. 预处理：构建 OldHex -> NewHex 的快速查找表
        Map<String, String> oldHexToNewHex = new HashMap<>();
        for (Map.Entry<String, String> entry : publicMap.entrySet()) {
            String key = entry.getKey(); // type/name
            String oldHex = entry.getValue();
            String newHex = idsMap.get(key);
            if (newHex != null && !oldHex.equals(newHex)) {
                oldHexToNewHex.put(oldHex, newHex);
            }
        }

        FLogger.d("构建替换表完成，需替换ID数量: " + oldHexToNewHex.size() + "，开始并行处理...");
        long startTime = System.currentTimeMillis();

        try {
            java.util.concurrent.atomic.AtomicInteger count = new java.util.concurrent.atomic.AtomicInteger(0);

            // 2. 并行处理所有文件 (使用 Java 8 Stream API + ForkJoinPool)
            java.nio.file.Files.walk(folder.toPath())
                    .parallel()
                    .filter(p -> p.toString().endsWith(".smali"))
                    .forEach(path -> {
                        File file = path.toFile();
                        String fileName = file.getName();
                        int c = count.incrementAndGet();
                        if (c % 500 == 0) {
                            print("正在处理 Smali ID (并行加速版) 进度: " + c);
                        }

                        if (fileName.contains("R$")) {
                            // R文件处理：只处理一次，不再循环 idsMap
                            String fileTypeStr = extractClassName(fileName);
                            if (!fileTypeStr.isEmpty()) {
                                processFileConditional(file, publicMap, idsMap, fileTypeStr);
                            }
                            if (fileName.contains("R$styleable")) {
                                dealStyleables(file, publicMap, idsMap);
                            }
                        } else if (!fileName.equals("R.smali")) {
                            // 普通 Smali 文件处理
                            // 路径过滤
                            String absPath = file.getAbsolutePath();
                            // 简单的包含检查，覆盖常见排除项
                            boolean isExcluded = absPath.contains("com" + File.separator + "facebook") ||
                                    absPath.contains("com" + File.separator + "google") ||
                                    absPath.contains("android" + File.separator) ||
                                    absPath.contains("androidx" + File.separator) ||
                                    absPath.contains("kotlin" + File.separator);

                            if (!isExcluded) {
                                // 使用快速替换方法
                                processFileDirectReplaceFast(file, oldHexToNewHex);
                            }
                        }
                    });
            
            FLogger.d("Smali ID 替换完成，耗时: " + (System.currentTimeMillis() - startTime) + "ms");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 新增：快速替换方法 (基于正则扫描 + Map查找，避免无效循环)
    public static void processFileDirectReplaceFast(File file, Map<String, String> oldHexToNewHex) {
        try {
            StringBuilder fileContentSb = new StringBuilder();
            // 读取文件
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    fileContentSb.append(line).append("\n");
                }
            }
            String content = fileContentSb.toString();

            // 扫描所有 0x 开头的 8位 16进制数 (Smali ID format: 0x7f010000)
            // 使用 StringBuffer 配合 appendReplacement
            StringBuffer outSb = new StringBuffer();
            Pattern p = Pattern.compile("0x[0-9a-fA-F]{8}");
            Matcher m = p.matcher(content);
            boolean changed = false;

            while (m.find()) {
                String oldHex = m.group();
                String newHex = oldHexToNewHex.get(oldHex);
                if (newHex != null) {
                    m.appendReplacement(outSb, newHex);
                    changed = true;
                }
            }
            m.appendTail(outSb);

            // 只有内容变了才写入
            if (changed) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write(outSb.toString());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // 使用正则表达式从文件名中提取类名
    public static String extractClassName(String fileName) {
        // 定义正则表达式来匹配 R$xxx.smali 格式
        Pattern pattern = Pattern.compile("R\\$(.*?)\\.smali");
        Matcher matcher = pattern.matcher(fileName);

        // 如果匹配成功，返回匹配的部分
        if (matcher.find()) {
            return matcher.group(1);  // 获取第一个捕获组，即类名
        }

        // 如果格式不匹配，返回空字符串
        return "";
    }
    static Set<String> replacedPaths = new HashSet<>(); // 集合记录已经替换过的id

    // 原有方法：根据条件替换
    public static void processFileConditional(File file,Map<String, String> publicMap, Map<String, String> idsMap,String fileType) {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            }

            String content = sb.toString();
            StringBuilder updatedContent = new StringBuilder();

            // Pattern for finding fields
            //.field public static androidx_startup:I = 0x7f0e00b4 官方的没有final..2025.3.20发现
            Pattern pattern = Pattern.compile("\\.field public static (?:final )?([^:]+):I = (0x[0-9a-fA-F]+)");
//            Pattern pattern = Pattern.compile("\\.field public static (?:final )?([^:]+):([^=]+) = (0x[0-9a-fA-F]+)");
            Matcher matcher = pattern.matcher(content);
            int lastIndex = 0;
            boolean contentChanged = false;
            boolean dayin = false;
            if (file.getAbsolutePath().contains("android" + File.separator + "gms" + File.separator + "common" + File.separator + "R$string")) {
                dayin = true;
            } else {
                dayin = false;
            }
            while (matcher.find()) {
                String name = matcher.group(1);
                String idFromFile = matcher.group(2);
                String idFromPublicXml = publicMap.get(name);
                String idFromIdsTxt = idsMap.get(fileType+"/"+name); //key是带属性的才找得到
//                if (dayin) {
//    [ (Aapt2Manager.java:206)#processFileConditional ] name :common_google_play_services_unknown_issue idFromFile 0x7f0e00d0 idFromPublicXml 0x7f0e00d0 idFromIdsTxt 0x7f0f00cc
//            [ (Aapt2Manager.java:206)#processFileConditional ] name :common_google_play_services_unknown_issue idFromFile 0x7f0e00d0 idFromPublicXml 0x7e0e0024 idFromIdsTxt 0x7f0f00cc
//            [ (Aapt2Manager.java:206)#processFileConditional ] name :common_google_play_services_unknown_issue idFromFile 0x7e0e0024 idFromPublicXml 0x7f0e00d0 idFromIdsTxt 0x7f0f00cc
//            [ (Aapt2Manager.java:206)#processFileConditional ] name :common_google_play_services_unknown_issue idFromFile 0x7e0e0024 idFromPublicXml 0x7e0e0024 idFromIdsTxt 0x7f0f00cc
//                    FLogger.d("file.getAbsolutePath: " + file.getAbsolutePath() + "\nname :" + name + " idFromFile " + idFromFile + " idFromPublicXml " + idFromPublicXml + " idFromIdsTxt " + idFromIdsTxt);
//                }
                updatedContent.append(content, lastIndex, matcher.start());
                if (idFromIdsTxt != null) {
                    updatedContent.append(matcher.group().replace(idFromFile, idFromIdsTxt));
                    contentChanged = true;
                } else {
                    updatedContent.append(matcher.group());
                }

                lastIndex = matcher.end();
            }
            updatedContent.append(content.substring(lastIndex));

            // Write updated content back to the file if changes were made
            if (contentChanged) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write(updatedContent.toString());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static Set<String> replacedIds = new HashSet<>(); // 集合记录已经替换过的id

    public static void processFileDirectReplace(File file, Map<String, String> publicMap, Map<String, String> idsMap) {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            }

            String content = sb.toString();
            boolean contentChanged = false;
            StringBuilder sb2 = new StringBuilder();

            for (Map.Entry<String, String> entry : publicMap.entrySet()) {
                String name = entry.getKey();
                String idFromPublicXml = entry.getValue();
                String idFromIdsTxt = idsMap.get(name);

                if (idFromIdsTxt != null && content.contains(idFromPublicXml) && !replacedIds.contains(idFromPublicXml)) {
//                    // To read the content line by line again
//                    String[] lines = content.split("\n");  // Split content by newline
//                    for (String line : lines) {
//                        // Now you can process each line as needed
////                        System.out.println(line);
//                        // 使用正则精确匹配单词边界
//                        line = line.replaceAll(
//                                "\\b" + Pattern.quote(idFromPublicXml) + "\\b",
//                                idFromIdsTxt);
//                        if (line.contains("const/high16")){
//                            line = line.replaceAll("const/high16",
//                                    "const");
//                        }
//                        sb2.append(line).append("\n");
//                    }
                    String idPattern = "\\b" + Pattern.quote(idFromPublicXml) + "\\b";
                    //一句话总结：replaceAll 整体替换更快，但超大文件需考虑内存，此时逐行替换更稳妥。

                    content = content.replaceAll(idPattern, idFromIdsTxt);
                    content = content.replaceAll("const/high16", "const");

                    contentChanged = true;
                    replacedIds.add(idFromIdsTxt); // 将替换后的id添加到集合中

                }
            }

//            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
//                String line;
//                while ((line = br.readLine()) != null) {
//                    // 逐行替换
//                    String modifiedLine = line;
//                    boolean lineChanged = false;
//
//                    for (Map.Entry<String, String> entry : publicMap.entrySet()) {
//                        String name = entry.getKey();
//                        String idFromPublicXml = entry.getValue();
//                        String idFromIdsTxt = idsMap.get(name);
//
//                        if (idFromIdsTxt != null
//                                && !replacedIds.contains(idFromPublicXml)
//                                && modifiedLine.contains(idFromPublicXml)) {
//                            // 使用正则精确匹配单词边界
//                            modifiedLine = modifiedLine.replaceAll(
//                                    "\\b" + Pattern.quote(idFromPublicXml) + "\\b",
//                                    idFromIdsTxt
//                            );
//                            lineChanged = true;
//                            contentChanged = true;
//                            replacedIds.add(idFromPublicXml);
//                        }
//                    }
//                    if (lineChanged){
//                        if (modifiedLine.contains("const/high16")){
//                            modifiedLine = modifiedLine.replaceAll("const/high16",
//                                    "const");//"\\b" + Pattern.quote("const/high16") + "\\b"
//                        }
//                    }
//                    sb.append(modifiedLine).append("\n");
//                }
//            }



//            StringBuilder sb = new StringBuilder();
//            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
//                String line;
//                while ((line = br.readLine()) != null) {
//                    sb.append(line).append("\n");
//                }
//            }
//
//            String content = sb.toString();
//
//            boolean contentChanged = false;
//
//
//            // 新规则：直接替换 idFromPublicXml 为 idFromIdsTxt，同时防止重复替换
//            for (Map.Entry<String, String> entry : publicMap.entrySet()) {
//                String name = entry.getKey();
//                String idFromPublicXml = entry.getValue();
//                String idFromIdsTxt = idsMap.get(name);
//
//                if (idFromIdsTxt != null && content.contains(idFromPublicXml) && !replacedIds.contains(idFromPublicXml)) {
//                    String idPattern = "\\b" + Pattern.quote(idFromPublicXml) + "\\b";
//                    //一句话总结：replaceAll 整体替换更快，但超大文件需考虑内存，此时逐行替换更稳妥。
//                    content = content.replaceAll(idPattern, idFromIdsTxt);
//                    contentChanged = true;
//                    replacedIds.add(idFromIdsTxt); // 将替换后的id添加到集合中
//                }
//            }

            // 如果内容有变化，则写回文件
            if (contentChanged) {
//                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
//                    bw.write(sb2.toString());
//                }
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write(content);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void ensureIdDeclarations(File resDir) throws IOException {
        if (resDir == null || !resDir.isDirectory()) {
            return;
        }
        File valuesDir = new File(resDir, "values");
        if (!valuesDir.exists()) {
            return;
        }
        File idsFile = new File(valuesDir, "ids.xml");
        String idsXml;
        if (idsFile.exists()) {
            idsXml = FileUtil.ReadFile(idsFile.getAbsolutePath());
            if (idsXml == null) idsXml = "";
        } else {
            idsXml = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n";
        }

        Set<String> declared = new HashSet<>();
        Matcher mDeclared = Pattern.compile("<item\\s+type\\s*=\\s*\"id\"\\s+name\\s*=\\s*\"([^\"]+)\"\\s*/?>").matcher(idsXml);
        while (mDeclared.find()) {
            String name = mDeclared.group(1);
            if (name != null && !name.isEmpty()) {
                declared.add(name);
            }
        }

        Set<String> referenced = new HashSet<>();
        collectIdRefsFromDir(new File(resDir, "layout"), referenced);
        File[] subs = resDir.listFiles(File::isDirectory);
        if (subs != null) {
            for (File d : subs) {
                String n = d.getName();
                if (n != null && n.startsWith("layout-")) {
                    collectIdRefsFromDir(d, referenced);
                }
            }
        }

        List<String> needAdd = new ArrayList<>();
        for (String id : referenced) {
            if (!declared.contains(id)) {
                needAdd.add(id);
            }
        }
        if (needAdd.isEmpty()) {
            if (!idsFile.exists()) {
                FileUtil.writeInFile(idsFile.getAbsolutePath(), idsXml);
            }
            return;
        }
        needAdd.sort(String::compareTo);

        StringBuilder insert = new StringBuilder();
        for (String id : needAdd) {
            insert.append("    <item type=\"id\" name=\"").append(id).append("\" />\n");
        }

        int closeIdx = idsXml.lastIndexOf("</resources>");
        String out;
        if (closeIdx >= 0) {
            out = idsXml.substring(0, closeIdx) + insert + idsXml.substring(closeIdx);
        } else {
            out = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n" + insert + "</resources>\n";
        }
        FileUtil.writeInFile(idsFile.getAbsolutePath(), out);
        print("已补齐缺失的 id 声明数量: " + needAdd.size() + " -> " + idsFile.getAbsolutePath());
    }

    private static void collectIdRefsFromDir(File dir, Set<String> out) throws IOException {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        File[] files = dir.listFiles((d, name) -> name != null && name.endsWith(".xml"));
        if (files == null) return;
        Pattern p = Pattern.compile("@id/([A-Za-z0-9_]+)");
        for (File f : files) {
            String c = FileUtil.ReadFile(f.getAbsolutePath());
            if (c == null) continue;
            Matcher m = p.matcher(c);
            while (m.find()) {
                String id = m.group(1);
                if (id != null && !id.isEmpty()) {
                    out.add(id);
                }
            }
        }
    }

    public static void aapt2GetIds(File manifest, File resDir, String gameDecompilePath) throws AndrolibException, InterruptedException {
//        List<String> compileCommand = new ArrayList(cmd);
        File resourcesZip = null;
        File buildDir;
        if (resDir != null) {
            buildDir = new File(resDir.getParent(), "build");
            if (!buildDir.exists()) {
                buildDir.mkdir();
            }
            resourcesZip = new File(buildDir, "resources.zip");
        }
        ExeCmdInSubProcessUtil cmdInSubProcess = new ExeCmdInSubProcessUtil();

        if (resDir != null && !resourcesZip.exists()) {
            //获取系统名
            String osName = System.getProperties().getProperty("os.name");
            String jarsigncmd;
//            if (osName.equals("Linux")) {
//                //适配php调用
//                jarsigncmd = "";
//                jarsigncmd = String.format("/usr/local/java/bin/jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %s -storepass %s -keypass %s -signedjar %s %s %s ", keyStoreFilePath, storePass, storePass, signedApkPath, unSignedApkPath, aliasName);
//            } else {
            jarsigncmd = String.format("%s compile -o %s --dir %s --visibility public --legacy", ConfigLocalConsts.getAapt2Path(), resourcesZip.getAbsolutePath(), resDir.getAbsolutePath());
//            }
            print(jarsigncmd);
            //系统命令

            try {
                File compileLog = new File(gameDecompilePath + File.separator + "aapt2_compile.log");
                cmdInSubProcess.execWindowsCmd(jarsigncmd, true, compileLog);
            } catch (Exception var15) {
                throw new AndrolibException(var15);
            }
        }


        if (manifest != null) {
            // 如果 resources.zip 文件不存在，则阻塞等待
            long startTime = System.currentTimeMillis();
            while (!resourcesZip.exists()) {
                if (System.currentTimeMillis() - startTime > TIMEOUT_MS) {
                    throw new RuntimeException("Timeout waiting for resources.zip to be created.");
                }
                Thread.sleep(POLL_INTERVAL_MS); // 等待一段时间后再次检查
            }
            //获取系统名
            String osName = System.getProperties().getProperty("os.name");
            String jarsigncmd;

//            if (osName.equals("Linux")) {
//                //适配php调用
//                jarsigncmd = "";
////                jarsigncmd = String.format("/usr/local/java/bin/jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %s -storepass %s -keypass %s -signedjar %s %s %s ", keyStoreFilePath, storePass, storePass, signedApkPath, unSignedApkPath, aliasName);
//            } else {
            //FileUtil.getFilePath(ConfigLocalConsts.getLocalToolsDirPath(),"android.jar")
            jarsigncmd = String.format("%s link -I %s --manifest %s -R %s --emit-ids %s -o %s --no-static-lib-packages --auto-add-overlay", ConfigLocalConsts.getAapt2Path(), FileUtil.getFilePath(ConfigLocalConsts.getLocalResPathFramework(), "1.apk"), manifest.getAbsoluteFile(), resourcesZip.getAbsolutePath(), gameDecompilePath + File.separator + "aapt2ids.txt", gameDecompilePath + File.separator + "ids.apk");
//            }

            print(jarsigncmd);
            //系统命令

            try {
                File linkLog = new File(gameDecompilePath + File.separator + "aapt2_link_emit_ids.log");
                cmdInSubProcess.execWindowsCmd(jarsigncmd, true, linkLog);
            } catch (Exception var15) {
                throw new AndrolibException(var15);
            }
        }

    }
}
