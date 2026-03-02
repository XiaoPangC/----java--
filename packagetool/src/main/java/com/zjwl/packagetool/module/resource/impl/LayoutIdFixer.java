package com.zjwl.packagetool.module.resource.impl;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

public class LayoutIdFixer {

    /** 入口：decompilePath=反编译根目录；configPath=配置文件路径（见上文） */
    public static void applyFixes(String decompilePath, String configPath) {
        try {
            File root = new File(decompilePath);
            if (!root.isDirectory()) {
                log("反编译目录不存在：" + root.getAbsolutePath());
                return;
            }
            Map<String, Set<String>> rules = loadRules(configPath);
            if (rules.isEmpty()) {
                log("规则为空，跳过。");
                return;
            }

            // 收集所有 layout* 目录
            List<File> layoutDirs = findLayoutDirs(new File(root, "res"));
            if (layoutDirs.isEmpty()) {
                log("未找到 res/layout* 目录，跳过。");
                return;
            }

            int changedFiles = 0, changedOccur = 0;
            Set<String> processed = new HashSet<>();

            // 按规则处理
            for (Map.Entry<String, Set<String>> e : rules.entrySet()) {
                String pattern = e.getKey();
                Set<String> ids = e.getValue();

                if ("*".equals(pattern)) {
                    // 所有 layout*.xml
                    for (File dir : layoutDirs) {
                        File[] xmls = dir.listFiles((d, name) -> name.endsWith(".xml"));
                        if (xmls == null) continue;
                        for (File f : xmls) {
                            Result r = fixFileIds(f, ids);
                            if (r.changed) changedFiles++;
                            changedOccur += r.replacements;
                        }
                    }
                    continue;
                }

                if (pattern.startsWith("res/layout/")) {
                    // 精确相对路径
                    File exact = new File(root, pattern);
                    if (exact.isFile()) {
                        Result r = fixFileIds(exact, ids);
                        if (r.changed) changedFiles++;
                        changedOccur += r.replacements;
                        processed.add(exact.getAbsolutePath());
                    } else {
                        log("未找到文件：" + exact.getAbsolutePath());
                    }
                    continue;
                }

                // 仅文件名：在所有 layout* 目录下找
                for (File dir : layoutDirs) {
                    File f = new File(dir, pattern);
                    if (f.isFile() && processed.add(f.getAbsolutePath())) {
                        Result r = fixFileIds(f, ids);
                        if (r.changed) changedFiles++;
                        changedOccur += r.replacements;
                    }
                }
            }

            log("修复完成：修改文件 " + changedFiles + " 个，替换发生 " + changedOccur + " 处。");

        } catch (Exception ex) {
            log("applyFixes 失败：" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // ========== 规则加载 ==========

    /** 简单文本规则：每行 <pattern>: <id1>, <id2> ... ；忽略空行与#注释 */
    private static Map<String, Set<String>> loadRules(String configPath) throws IOException {
        Map<String, Set<String>> rules = new LinkedHashMap<>();
        File cfg = new File(configPath);
        if (!cfg.isFile()) {
            log("未找到配置，使用默认规则（只修 columbus_splash_slogan_layout.xml/app_name）");
            rules.put("res/layout/columbus_splash_slogan_layout.xml",
                    new LinkedHashSet<>(Collections.singletonList("app_name")));
            return rules;
        }
        List<String> lines = Files.readAllLines(cfg.toPath(), StandardCharsets.UTF_8);
        for (String line : lines) {
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#")) continue;
            int colon = t.indexOf(':');
            if (colon < 0) continue;
            String key = t.substring(0, colon).trim();   // pattern
            String rhs = t.substring(colon + 1).trim();  // ids
            if (rhs.isEmpty()) continue;
            Set<String> ids = new LinkedHashSet<>();
            for (String id : rhs.split(",")) {
                String v = id.trim();
                if (!v.isEmpty()) ids.add(v);
            }
            if (!ids.isEmpty()) rules.put(key, ids);
        }
        return rules;
    }

    // ========== 查找 layout 目录 ==========

    private static List<File> findLayoutDirs(File resDir) {
        List<File> out = new ArrayList<>();
        if (resDir == null || !resDir.isDirectory()) return out;
        File[] dirs = resDir.listFiles(File::isDirectory);
        if (dirs == null) return out;
        for (File d : dirs) {
            String n = d.getName();
            if (n.equals("layout") || n.startsWith("layout-")) out.add(d);
        }
        return out;
    }

    // ========== 修复单文件 ==========

    private static class Result { boolean changed; int replacements; }

    /** 只把 android:id="@id/xxx" → "@+id/xxx"，仅针对指定 id 列表 */
    private static Result fixFileIds(File xml, Set<String> ids) {
        Result r = new Result();
        try {
            String content = new String(Files.readAllBytes(xml.toPath()), StandardCharsets.UTF_8);
            String original = content;

            int total = 0;
            for (String id : ids) {
                // 精准正则：android:id = "@id/<id>"（支持单双引号、允许有空白）
                String regex = "android:id\\s*=\\s*([\"'])@id/" + Pattern.quote(id) + "\\1";
                String repl  = "android:id=\"$1@+id/" + id + "$1\""; // 先占位，等下再把 $1 展开
                // 因为 Java 的 replaceAll 不支持在替换里再次引用分组内容构造中间片段，我们用一次性替换：
                // 把捕获的引号用反向引用 \\1
                content = content.replaceAll(regex, "android:id=\\1@+id/" + id + "\\1");
                // 统计变化：再跑一遍统计数量（可选：更快的方法是先 count 再 replace）
                // 简化：我们对 before/after 差异用 contains 判断（不精确计数），再做一次严格计数：
                total += countMatches(original, "android:id=\"@id/" + id + "\"");
                total += countMatches(original, "android:id='@id/" + id + "'");
            }

            if (!content.equals(original)) {
                Files.write(xml.toPath(), content.getBytes(StandardCharsets.UTF_8));
                r.changed = true;
                r.replacements = total; // 粗略统计（够用）
                log("修复：" + xml.getPath() + "  (+" + r.replacements + ")");
            }
        } catch (Exception e) {
            log("修复失败：" + xml.getPath() + "，原因：" + e.getMessage());
        }
        return r;
    }

    private static int countMatches(String haystack, String needle) {
        int c = 0, idx = 0;
        while (true) {
            idx = haystack.indexOf(needle, idx);
            if (idx < 0) break;
            c++; idx += needle.length();
        }
        return c;
    }

    private static void log(String s) { System.out.println("[LayoutIdFixer] " + s); }

    // ========== 小型 CLI，方便独立跑 ==========
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("用法: java LayoutIdFixer <decompile_root> [config_path]");
            System.out.println("示例: java LayoutIdFixer B_dec tools/layout-id-fixes.conf");
            return;
        }
        String root = args[0];
        String cfg  = (args.length >= 2 ? args[1] : "layout-id-fixes.conf");
        applyFixes(root, cfg);
    }
}
