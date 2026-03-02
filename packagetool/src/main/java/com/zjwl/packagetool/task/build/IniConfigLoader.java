package com.zjwl.packagetool.task.build;

import org.ini4j.Config;
import org.ini4j.Ini;
import java.io.File;
import java.io.IOException;
import java.util.*;
import org.ini4j.Config;
import org.ini4j.Ini;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Pattern;

public final class IniConfigLoader {

    public static IniConfigLoader load(String path) throws IOException {
        File file = new File(path);

        // 先按“正常流程”试一次 -> 移除，强制走自愈流程以处理行尾反斜杠等特殊情况
        // try {
        //    return loadRaw(file);
        // } catch (org.ini4j.InvalidFileFormatException e) {
        //    // 失败则进入自愈流程
        // }

        // === 自愈流程：读取原文本并做预处理 ===
        String text = readTextWithBomStrip(file, StandardCharsets.UTF_8);

        // 1) 统一换行
        text = text.replace("\r\n", "\n").replace("\r", "\n");

        // 2) 替换常见全角符号为半角，清理奇怪空白
        text = text
                .replace('＝', '=')
                .replace('：', ':')
                .replace('，', ',')
                .replace('；', ';')
                .replace('“', '"')
                .replace('”', '"')
                .replace('‘', '\'')
                .replace('’', '\'')
                .replace('\u00A0', ' ')   // 不换行空格
                .replace('\u200B', ' ')   // 零宽空格
                .replace('\uFEFF', ' ');  // BOM

        // 3) 如果没有任何节名，自动补一个 [config]
        boolean hasSection = Pattern.compile("(?m)^\\s*\\[.+?]\\s*$").matcher(text).find();
        if (!hasSection) {
            text = "[config]\n" + text;
        }

        // 4) 对每一行做清洗：去除行尾注释、去掉无效行首缩进、修复 key = "val" 这种空格
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = br.readLine()) != null) {
                String raw = line;

                // 保留节名行
                if (raw.trim().startsWith("[") && raw.trim().endsWith("]")) {
                    sb.append(raw.trim()).append("\n");
                    continue;
                }

                String t = raw;

                // 去掉整行注释
                String tr = t.trim();
                if (tr.startsWith(";") || tr.startsWith("#")) continue;

                // 去掉行尾注释（仅当前面已经有 key=value 时再切）
                int idxEq = t.indexOf('=');
                if (idxEq >= 0) {
                    String before = t.substring(0, idxEq).trim();
                    String after = t.substring(idxEq + 1).trim();

                    // 如果值里出现内联注释分隔（空格 + ;/#），去掉其后的注释
                    int c1 = indexOfComment(after);
                    if (c1 >= 0) after = after.substring(0, c1).trim();

                    // 规整 key 与 value
                    if (!before.isEmpty()) {
                        t = before + "=" + after;
                    }
                }

                // 跳过空行
                if (t.trim().isEmpty()) continue;

                // 强制破坏行尾续行符（Windows 路径以 \ 结尾时会被 ini4j 误判为续行）
                if (t.trim().endsWith("\\")) {
                    t += " ";
                }

                sb.append(t).append("\n");
            }
        }

        String sanitized = sb.toString();

        // 5) 关闭转义，严格 '=' 作为分隔符，再以内存字符串加载
        Ini ini = new Ini();
        Config cfg = new Config();
        cfg.setEscape(false);
        cfg.setMultiOption(false);
        cfg.setStrictOperator(true);
        ini.setConfig(cfg);
        ini.load(new StringReader(sanitized));

        // 6) 拉平为你的 Map
        return fromIni(ini);
    }

    private static IniConfigLoader loadRaw(File f) throws IOException {
        Ini ini = new Ini();
        Config cfg = new Config();
        cfg.setEscape(false);
        cfg.setMultiOption(false);
        cfg.setStrictOperator(true);
        ini.setConfig(cfg);
        ini.load(f);
        return fromIni(ini);
    }

    private static IniConfigLoader fromIni(Ini ini) {
        IniConfigLoader loader = new IniConfigLoader();
        for (String sectionName : ini.keySet()) {
            Ini.Section sec = ini.get(sectionName);
            for (String key : sec.keySet()) {
                loader.flat.put(trim(key), normalizeValue(sec.get(key)));
            }
        }
        Ini.Section noSec = ini.get(null);
        if (noSec != null) {
            for (String key : noSec.keySet()) {
                loader.flat.put(trim(key), normalizeValue(noSec.get(key)));
            }
        }
        return loader;
    }

    private static String trim(String s) { return s == null ? null : s.trim(); }

    private static String normalizeValue(String v) {
        if (v == null) return null;
        String s = v.trim();
        if (s.length() >= 2) {
            char f = s.charAt(0), l = s.charAt(s.length() - 1);
            if ((f == '"' && l == '"') || (f == '\'' && l == '\'')) {
                s = s.substring(1, s.length() - 1);
            }
        }
        return s;
    }

    private static String readTextWithBomStrip(File f, Charset cs) throws IOException {
        byte[] bytes = Files.readAllBytes(f.toPath());
        // 去 BOM
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            return new String(bytes, 3, bytes.length - 3, cs);
        }
        return new String(bytes, cs);
    }

    private static int indexOfComment(String s) {
        // 仅在值前有空格分隔的情况下认为是行尾注释
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ';' || c == '#') {
                // 前一位是空格才视作注释开始，避免 JSON 里的 '#'
                if (i > 0 && Character.isWhitespace(s.charAt(i - 1))) return i;
            }
        }
        return -1;
    }

    private final Map<String, String> flat = new LinkedHashMap<>();

//    public static IniConfigLoader load(String path) throws IOException {
//        // 1) 配置 ini4j 的解析行为
//        Ini ini = new Ini();
//        Config cfg = new Config();
//        cfg.setEscape(false);         // 关闭转义：允许 C:\、"..." 这样的原样字符串
//        cfg.setMultiOption(false);    // 同名键不做多值累积（避免歧义）
//        cfg.setStrictOperator(true);  // 只接受 '=' 作为 key=value 分隔符
//        ini.setConfig(cfg);
//        File file = new File(path);
//        // 2) 读取文件
//        ini.load(file);
//
//        // 3) 拉平成你原先的 Map（并做一次去引号/trim 规范化）
//        IniConfigLoader loader = new IniConfigLoader();
//        // 兼容：既支持分节，也支持无节
//        // 1) 有节：把每个节的键拉平（忽略节名），后写覆盖先写
//        for (String sectionName : ini.keySet()) {
//            Ini.Section sec = ini.get(sectionName);
//            for (String key : sec.keySet()) {
//                loader.flat.put(key.trim(), sec.get(key).trim());
//            }
//        }
//        // 2) 顶层（无节）键：ini4j 会放在名为 null 的节里，这里兜底
//        Ini.Section noSec = ini.get(null);
//        if (noSec != null) {
//            for (String key : noSec.keySet()) {
//                loader.flat.put(key.trim(), noSec.get(key).trim());
//            }
//        }
//        return loader;
//    }

    public String require(String key, String humanDesc) {
        String v = flat.get(key);
        if (v == null || v.isEmpty()) {
            throw new IllegalArgumentException("配置缺失: " + key + "（" + humanDesc + "）");
        }
        return v;
    }

    public String optional(String key, String def) {
        return flat.getOrDefault(key, def);
    }

    public int requireInt(String key, String humanDesc) {
        return Integer.parseInt(require(key, humanDesc));
    }

    public boolean requireBool01(String key, String humanDesc) {
        // 兼容 0/1、true/false
        String v = require(key, humanDesc).toLowerCase(Locale.ROOT);
        if ("1".equals(v) || "true".equals(v) || "yes".equals(v)) return true;
        if ("0".equals(v) || "false".equals(v) || "no".equals(v)) return false;
        throw new IllegalArgumentException("布尔配置需为 0/1 或 true/false: " + key);
    }

    public Map<String, String> all() {
        return Collections.unmodifiableMap(flat);
    }
}
