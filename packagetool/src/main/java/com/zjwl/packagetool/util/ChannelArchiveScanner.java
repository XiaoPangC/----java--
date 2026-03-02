package com.zjwl.packagetool.util;

import com.zjwl.packagetool.module.zip.ZipApi;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ChannelArchiveScanner {

    // 文件名中提取版本：foo-1.2.3.zip / foo_v1.2.3_build45.zip 等都能抓到 1.2.3
    private static final Pattern VERSION_IN_NAME = Pattern.compile("(?i)[-_v]([0-9]+\\.[0-9]+\\.[0-9]+)");

    /**
     * 扫描 rootDir 下所有子目录，发现 zip/rar 就解压到该文件所在目录（扁平解压）。
     * 在父目录维持 .unpack.registry（基名 -> sha 或 version|sha），命中 channelsdk/Resource/Tools 目录不深入。
     */
    public static void scanAndUnpackArchives(File rootDir, boolean forceUnzip) {
        if (rootDir == null || !rootDir.isDirectory()) {
            PrintUtil.print("渠道资源目录不存在或不可用：" + (rootDir == null ? "null" : rootDir.getAbsolutePath()));
            return;
        }

        PrintUtil.print("开始扫描渠道资源目录：" + rootDir.getAbsolutePath());

        Deque<File> stack = new ArrayDeque<>();
        stack.push(rootDir);

        while (!stack.isEmpty()) {
            File dir = stack.pop();
            File[] children = dir.listFiles();
            if (children == null) continue;

            // 父目录注册表：只加载一次
            Properties registry = loadRegistry(dir);

            for (File f : children) {
                if (f.isDirectory()) {
                    String n = f.getName();
                    if ("channelsdk".equalsIgnoreCase(n) || "Resource".equalsIgnoreCase(n) || "Tools".equalsIgnoreCase(n)) {
                        PrintUtil.print("跳过目录：" + f.getAbsolutePath());
                        continue;
                    }
                    stack.push(f);
                    continue;
                }

                String name = f.getName();
                if (!endsWithIgnoreCase(name, ".zip") && !endsWithIgnoreCase(name, ".rar")) {
                    continue;
                }

                try {
                    String key = stripExt(name);          // 基名作为注册表 key
                    String recorded = registry.getProperty(key); // 之前记录的 "sha" 或 "ver|sha"
                    String recordedSha = parseSha(recorded);

                    // 计算当前 zip 的 SHA-256
                    String sha256 = sha256OfFile(f);

                    // 读取版本（可选）：优先 ZIP 内 META，再退回从文件名猜
                    ArchiveMeta meta = readArchiveMetaIfZip(f);
                    if (meta.version == null) meta.version = guessVersionFromName(name);

                    boolean shouldSkip = sha256.equals(recordedSha);
                    PrintUtil.print("目前注册表对比：sha256Norm=" + sha256 + ", recordedShaNorm=" + recordedSha);

                    if (shouldSkip) {
                        PrintUtil.print("已解压（注册表 SHA 匹配），跳过：" + f.getAbsolutePath());
                        continue;
                    }



                    PrintUtil.print("检测到压缩包，准备处理：" + f.getAbsolutePath());

// 计算解压后可能生成的文件夹路径（同名目录）
                    String zipName = f.getName();
                    if (zipName.contains(".")) {
                        zipName = zipName.substring(0, zipName.lastIndexOf('.'));
                    }
                    File unzipTargetDir = new File(dir, zipName);

// 如存在旧目录 → 递归删除
                    if (unzipTargetDir.exists()) {
                        PrintUtil.print("检测到已存在目录，正在删除：" + unzipTargetDir.getAbsolutePath());
                        FileUtil.deleteDirectory(unzipTargetDir.getAbsolutePath());
//                        deleteRecursively(unzipTargetDir);
                        PrintUtil.print("删除完成：" + unzipTargetDir.getAbsolutePath());
                    }

                    PrintUtil.print("正在解压：" + f.getAbsolutePath());
                    ZipApi.unZip(f, dir.getAbsolutePath(), false);
                    PrintUtil.print("解压完成：" + f.getAbsolutePath());

// 更新注册表
                    String value = (meta.version != null ? (meta.version + "|") : "") + sha256;
                    registry.setProperty(key, value);
                    saveRegistry(dir, registry);
                    PrintUtil.print("更新注册表：key=" + key + ", value=" + value);

                } catch (Exception e) {
                    PrintUtil.print("解压失败：" + f.getAbsolutePath() + "，原因：" + e.getMessage());
                }
            }
        }

        PrintUtil.print("扫描完成。");
    }

    // ================== 注册表（父目录 .unpack.registry） ==================

    private static File registryFile(File dir) {
        return new File(dir, ".unpack.registry");
    }

    private static Properties loadRegistry(File dir) {
        Properties p = new Properties();
        File rf = registryFile(dir);
        if (!rf.isFile()) return p;
        try (InputStream in = new FileInputStream(rf)) {
            p.load(in);
        } catch (IOException ignore) {
        }
        return p;
    }
    private static String normalizeSha(String s) {
        if (s == null) return null;
        return s
                .replace("\uFEFF", "") // 去除 BOM
                .replaceAll("[\\r\\n\\t ]", "") // 去除空格/换行/制表符
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private static void saveRegistry(File dir, Properties p) {
        File rf = registryFile(dir);
        try (OutputStream out = new FileOutputStream(rf)) {
            p.store(out, "unpack registry (" + now() + ")");
        } catch (IOException e) {
            PrintUtil.print("写入注册表失败：" + rf.getAbsolutePath() + "，原因：" + e.getMessage());
        }
    }

    /** 解析注册表 value，支持 "ver|sha" 或 "sha" 两种形式，返回 sha */
    private static String parseSha(String recorded) {
        if (recorded == null || recorded.isEmpty()) return null;
        int bar = recorded.indexOf('|');
        return (bar >= 0) ? recorded.substring(bar + 1) : recorded;
    }

    // ================== ZIP 内置 META（可选） ==================

    /** 仅当是 zip 时尝试读取 META-INF/channel-resource.meta （properties: name/version/build） */
    private static ArchiveMeta readArchiveMetaIfZip(File archive) {
        ArchiveMeta m = new ArchiveMeta();
        String lower = archive.getName().toLowerCase(Locale.ROOT);
        if (!lower.endsWith(".zip")) return m;
        try (ZipFile zf = new ZipFile(archive)) {
            ZipEntry entry = zf.getEntry("META-INF/channel-resource.meta");
            if (entry == null) return m;
            Properties p = new Properties();
            try (InputStream in = zf.getInputStream(entry)) {
                p.load(in);
            }
            m.name = p.getProperty("name");
            m.version = p.getProperty("version");
            m.build = p.getProperty("build");
        } catch (Exception ignore) {}
        return m;
    }

    private static String guessVersionFromName(String fileName) {
        java.util.regex.Matcher m = VERSION_IN_NAME.matcher(fileName);
        return m.find() ? m.group(1) : null;
    }

    // ================== 杂项工具 ==================

    private static boolean createLock(File lock) {
        try {
            return lock.createNewFile();
        } catch (IOException e) {
            return false;
        }
    }
    private static boolean deleteQuietly(File f) {
        try { return !f.exists() || f.delete(); } catch (Exception ignore) { return false; }
    }

    private static boolean endsWithIgnoreCase(String s, String suffix) {
        int n1 = s.length(), n2 = suffix.length();
        return n2 <= n1 && s.regionMatches(true, n1 - n2, suffix, 0, n2);
    }

    private static String stripExt(String name) {
        int dot = name.lastIndexOf('.');
        return (dot > 0 ? name.substring(0, dot) : name);
    }

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    private static String sha256OfFile(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new BufferedInputStream(new FileInputStream(f));
             DigestInputStream dis = new DigestInputStream(in, md)) {
            byte[] buf = new byte[8192];
            while (dis.read(buf) != -1) { /* drain */ }
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    // =============== 数据结构 ===============
    private static class ArchiveMeta {
        String name;
        String version;
        String build;
    }
}
