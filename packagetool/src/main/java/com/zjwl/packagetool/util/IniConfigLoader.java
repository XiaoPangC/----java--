package com.zjwl.packagetool.util;

import org.ini4j.Ini;
import java.io.File;
import java.io.IOException;
import java.util.*;

public final class IniConfigLoader {

    private final Map<String, String> flat = new LinkedHashMap<>();

    public static IniConfigLoader load(String path) throws IOException {
        Ini ini = new Ini(new File(path));
        IniConfigLoader loader = new IniConfigLoader();
        // 兼容：既支持分节，也支持无节
        // 1) 有节：把每个节的键拉平（忽略节名），后写覆盖先写
        for (String sectionName : ini.keySet()) {
            Ini.Section sec = ini.get(sectionName);
            for (String key : sec.keySet()) {
                loader.flat.put(key.trim(), sec.get(key).trim());
            }
        }
        // 2) 顶层（无节）键：ini4j 会放在名为 null 的节里，这里兜底
        Ini.Section noSec = ini.get(null);
        if (noSec != null) {
            for (String key : noSec.keySet()) {
                loader.flat.put(key.trim(), noSec.get(key).trim());
            }
        }
        return loader;
    }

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
