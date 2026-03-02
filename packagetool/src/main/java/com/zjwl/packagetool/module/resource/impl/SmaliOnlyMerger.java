package com.zjwl.packagetool.module.resource.impl;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

public class SmaliOnlyMerger {

    enum Mode {
        OVERWRITE_IN_PLACE,   // 默认：有就地覆盖；无则优先 smali，再最小 classesN，再新建
        PRESERVE_LAYER,       // 尽量保持 A 的层（smali / smali_classesN），B 没有则新建
        FORCE_PRIMARY         // 命中 primaryPrefixes 的包强制落在 smali/
    }

    private static final String SMALI = "smali";
    private static final String CLASSES_PREFIX = "smali_classes";

    private static Mode mode = Mode.OVERWRITE_IN_PLACE;
    private static boolean dryRun = false;
    private static final List<String> primaryPrefixes = new ArrayList<>(); // 例如 com/ald/sdk/, com/gowan/sdk/

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java SmaliOnlyMerger <A_dec_dir> <B_dec_dir> "
                    + "[--mode=OVERWRITE_IN_PLACE|PRESERVE_LAYER|FORCE_PRIMARY] "
                    + "[--primary-prefixes=com/ald/sdk,com/gowan/sdk] "
                    + "[--dryRun=true|false]");
            return;
        }
        File A = new File(args[0]);
        File B = new File(args[1]);
        for (int i = 2; i < args.length; i++) {
            String a = args[i];
            if (a.startsWith("--mode=")) {
                mode = Mode.valueOf(a.substring(7));
            } else if (a.startsWith("--primary-prefixes=")) {
                String v = a.substring("--primary-prefixes=".length()).trim();
                if (!v.isEmpty()) {
                    primaryPrefixes.clear();
                    primaryPrefixes.addAll(Arrays.stream(v.split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(s -> s.endsWith("/") ? s : s + "/")
                            .collect(Collectors.toList()));
                }
            } else if (a.startsWith("--dryRun=")) {
                dryRun = Boolean.parseBoolean(a.substring(9));
            }
        }
        System.out.println("A=" + A.getAbsolutePath());
        System.out.println("B=" + B.getAbsolutePath());
        System.out.println("mode=" + mode + ", dryRun=" + dryRun + ", primaryPrefixes=" + primaryPrefixes);

        merge(A, B);
    }

    // ===== 核心逻辑 =====
    public static void merge(File A, File B) throws Exception {
        List<File> aRoots = listSmaliRoots(A);
        List<File> bRoots = listSmaliRoots(B);
        if (aRoots.isEmpty()) {
            System.out.println("[smali] A has no smali*, nothing to merge.");
            return;
        }
        if (bRoots.isEmpty()) {
            // 至少建立一个 smali
            File smali = new File(B, SMALI);
            if (!dryRun) smali.mkdirs();
            bRoots = listSmaliRoots(B);
        }

        // B 的索引：相对路径 -> (rootDir, file)
        Map<String, File> bIndex = new HashMap<>();
        Map<String, File> bRootOf = new HashMap<>(); // 相对路径 -> 宿主根
        for (File r : bRoots) {
            Map<String, File> m = collectSmaliFiles(r);
            for (Map.Entry<String, File> e : m.entrySet()) {
                String rel = e.getKey();
                if (!bIndex.containsKey(rel)) {
                    bIndex.put(rel, e.getValue());
                    bRootOf.put(rel, r);
                }
            }
        }

        // 统计
        List<String> toCopy = new ArrayList<>();
        List<String> skippedSame = new ArrayList<>();
        List<String> toCreateInRoot = new ArrayList<>();

        for (File aRoot : aRoots) {
            String aLayer = aRoot.getName(); // smali / smali_classesN
            Map<String, File> filesA = collectSmaliFiles(aRoot);
            for (Map.Entry<String, File> e : filesA.entrySet()) {
                String rel = e.getKey();
                File src = e.getValue();

                // 若 B 有同名类：覆盖
                if (bIndex.containsKey(rel)) {
                    File dst = bIndex.get(rel);
                    if (sameFile(dst, src)) {
                        skippedSame.add(rel);
                        continue;
                    }
                    if (!dryRun) {
                        ensureParent(dst);
                        Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    toCopy.add("overwrite: " + relativize(bRootOf.get(rel), dst));
                    continue;
                }

                // B 没有该类：选择落点根目录
                File targetRoot = decideTargetRoot(B, bRoots, aLayer, rel);
                File dst = new File(targetRoot, rel);
                if (!dryRun) {
                    ensureParent(dst);
                    Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                toCreateInRoot.add(targetRoot.getName() + ": " + rel);

                // 更新索引，后续若再遇到同名就覆盖这个刚创建的
                bIndex.put(rel, dst);
                bRootOf.put(rel, targetRoot);
                if (!bRoots.contains(targetRoot)) bRoots.add(targetRoot);
            }
        }

        // 报告
        System.out.println("[smali] overwrite count = " + toCopy.size());
        System.out.println("[smali] create   count = " + toCreateInRoot.size());
        System.out.println("[smali] skipped  same  = " + skippedSame.size());

//        if (dryRun) {
            if (!toCopy.isEmpty()) {
                System.out.println("\n-- Will overwrite --");
                toCopy.stream().limit(200).forEach(s -> System.out.println("  " + s));
                if (toCopy.size() > 200) System.out.println("  ... (" + (toCopy.size() - 200) + " more)");
            }
            if (!toCreateInRoot.isEmpty()) {
                System.out.println("\n-- Will create --");
                toCreateInRoot.stream().limit(200).forEach(s -> System.out.println("  " + s));
                if (toCreateInRoot.size() > 200) System.out.println("  ... (" + (toCreateInRoot.size() - 200) + " more)");
            }
//        }
    }

    // 决策：把“新类”放到哪个 smali 根
    private static File decideTargetRoot(File B, List<File> bRoots, String aLayer, String rel) {
        String pkgDir = dirOf(rel); // com/xxx/yyy/
        boolean hitPrimaryPrefix = primaryPrefixes.stream().anyMatch(pkgDir::startsWith);

        switch (mode) {
            case FORCE_PRIMARY:
                if (hitPrimaryPrefix) {
                    File primary = new File(B, SMALI);
                    if (!primary.exists()) primary.mkdirs();
                    return primary;
                }
                // 否则走默认策略
            case OVERWRITE_IN_PLACE: {
                // 优先 smali/
                File primary = new File(B, SMALI);
                if (primary.isDirectory()) return primary;

                // 否则放最小编号的 smali_classesN
                File minRoot = minClassesRoot(B, bRoots);
                if (minRoot != null) return minRoot;

                // 都没有就新建下一个
                return new File(B, nextSmaliClassesName(B));
            }
            case PRESERVE_LAYER: {
                // A 在 smali -> 尽量放 B 的 smali
                if (aLayer.equals(SMALI)) {
                    File primary = new File(B, SMALI);
                    if (!primary.exists()) primary.mkdirs();
                    return primary;
                }
                // A 在 smali_classesN -> 尽量放同名层，不存在则新建
                if (aLayer.startsWith(CLASSES_PREFIX)) {
                    File same = new File(B, aLayer);
                    if (!same.exists()) same.mkdirs();
                    return same;
                }
                // 兜底：主 dex
                File primary = new File(B, SMALI);
                if (!primary.exists()) primary.mkdirs();
                return primary;
            }
            default:
                throw new IllegalStateException("Unknown mode: " + mode);
        }
    }

    // ====== 工具方法 ======
    private static List<File> listSmaliRoots(File base) {
        List<File> list = new ArrayList<>();
        File[] arr = base.listFiles();
        if (arr != null) {
            for (File f : arr) {
                String n = f.getName();
                if (f.isDirectory() && (n.equals(SMALI) || n.startsWith(CLASSES_PREFIX))) {
                    list.add(f);
                }
            }
        }
        // smali 排最前，其余按数字升序
        list.sort((a, b) -> {
            String na = a.getName(), nb = b.getName();
            if (na.equals(SMALI)) return -1;
            if (nb.equals(SMALI)) return 1;
            int ia = parseClassesIndex(na), ib = parseClassesIndex(nb);
            return Integer.compare(ia, ib);
        });
        return list;
    }

    private static int parseClassesIndex(String name) {
        if (!name.startsWith(CLASSES_PREFIX)) return 1;
        try { return Integer.parseInt(name.substring(CLASSES_PREFIX.length())); }
        catch (Exception e) { return 1; }
    }

    private static Map<String, File> collectSmaliFiles(File root) throws IOException {
        Map<String, File> map = new HashMap<>();
        Files.walk(root.toPath()).forEach(p -> {
            File f = p.toFile();
            if (f.isFile() && f.getName().endsWith(".smali")) {
                String rel = relativize(root, f);
                map.put(rel, f);
            }
        });
        return map;
    }

    private static String relativize(File root, File f) {
        try {
            String base = root.getCanonicalPath().replace('\\', '/') + "/";
            String abs = f.getCanonicalPath().replace('\\', '/');
            return abs.substring(base.length());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void ensureParent(File f) throws IOException {
        File p = f.getParentFile();
        if (p != null && !p.exists()) {
            if (!p.mkdirs() && !p.exists()) {
                throw new IOException("mkdirs failed: " + p);
            }
        }
    }

    private static boolean sameFile(File a, File b) {
        try { return md5(a).equals(md5(b)); }
        catch (IOException e) { return false; }
    }

    private static String md5(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte x : d) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new IOException("md5 error: " + f, e);
        }
    }

    private static File minClassesRoot(File B, List<File> bRoots) {
        // 除 smali 外，取编号最小的 smali_classesN
        return bRoots.stream()
                .filter(r -> !r.getName().equals(SMALI))
                .min(Comparator.comparingInt(r -> parseClassesIndex(r.getName())))
                .orElse(null);
    }

    private static String nextSmaliClassesName(File B) {
        int max = 1;
        File[] arr = B.listFiles();
        if (arr != null) {
            for (File f : arr) {
                String n = f.getName();
                if (n.startsWith(CLASSES_PREFIX)) {
                    try {
                        int idx = Integer.parseInt(n.substring(CLASSES_PREFIX.length()));
                        if (idx > max) max = idx;
                    } catch (Exception ignore) {}
                }
            }
        }
        return CLASSES_PREFIX + (max + 1);
    }

    private static String dirOf(String rel) {
        int i = rel.lastIndexOf('/');
        return i >= 0 ? rel.substring(0, i + 1) : "";
    }
}
