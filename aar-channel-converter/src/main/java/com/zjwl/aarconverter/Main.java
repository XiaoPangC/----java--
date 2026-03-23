package com.zjwl.aarconverter;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Main {
    public static void main(String[] args) throws Exception {
        Map<String, List<String>> opts = parseArgs(args);
        if (opts.containsKey("help") || args.length == 0) {
            printUsage();
            return;
        }

        List<String> aarPaths = new ArrayList<>();
        aarPaths.addAll(opts.getOrDefault("aar", Collections.emptyList()));
        String aarDir = firstOrNull(opts.get("aarDir"));
        if (aarDir != null) {
            aarPaths.addAll(listAars(new File(aarDir)));
        }
        if (aarPaths.isEmpty()) {
            throw new IllegalArgumentException("未指定 AAR。使用 --aar <path> 或 --aarDir <dir>。");
        }

        String outDirStr = firstOrNull(opts.get("out"));
        if (outDirStr == null) {
            throw new IllegalArgumentException("未指定输出目录。使用 --out <channelsdk目录>。");
        }
        Path outDir = new File(outDirStr).toPath().toAbsolutePath().normalize();

        int minApi = parseIntOrDefault(firstOrNull(opts.get("minApi")), 21);
        String macToolsDirStr = firstOrNull(opts.get("macTools"));
        Path repoRoot = findRepoRoot(PathsEx.cwd());
        Path macToolsDir = macToolsDirStr != null ? new File(macToolsDirStr).toPath().toAbsolutePath().normalize() : repoRoot.resolve("MacTools");
        Path d8 = macToolsDir.resolve("d8");
        if (!Files.isRegularFile(d8)) {
            throw new IllegalStateException("找不到 d8: " + d8);
        }
        Path baksmaliJar = repoRoot.resolve("packagetool").resolve("libs").resolve("ps_baksmali.jar");
        String baksmaliOverride = firstOrNull(opts.get("baksmali"));
        if (baksmaliOverride != null) {
            baksmaliJar = new File(baksmaliOverride).toPath().toAbsolutePath().normalize();
        }
        if (!Files.isRegularFile(baksmaliJar)) {
            throw new IllegalStateException("找不到 ps_baksmali.jar: " + baksmaliJar);
        }

        Path workDir;
        String workOverride = firstOrNull(opts.get("work"));
        if (workOverride != null) {
            workDir = new File(workOverride).toPath().toAbsolutePath().normalize();
            Files.createDirectories(workDir);
        } else {
            String ts = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
            workDir = Files.createTempDirectory("aar_convert_" + ts + "_");
        }

        Files.createDirectories(outDir);

        List<AarExtract> extracts = new ArrayList<>();
        for (String p : aarPaths) {
            File f = new File(p);
            if (!f.isFile() || !f.getName().endsWith(".aar")) {
                throw new IllegalArgumentException("不是 aar 文件: " + p);
            }
            Path dest = workDir.resolve("extract_" + sanitizeFileName(f.getName()));
            Files.createDirectories(dest);
            unzip(f.toPath(), dest);
            extracts.add(new AarExtract(f.toPath().toAbsolutePath().normalize(), dest));
        }

        Path mergedDir = workDir.resolve("merge");
        Files.createDirectories(mergedDir);
        Path mergedRes = mergedDir.resolve("res");
        Path mergedAssets = mergedDir.resolve("assets");
        Path mergedLib = mergedDir.resolve("lib");
        Files.createDirectories(mergedRes);
        Files.createDirectories(mergedAssets);
        Files.createDirectories(mergedLib);

        for (AarExtract ex : extracts) {
            copyDirIfExists(ex.dir.resolve("res"), mergedRes);
            copyDirIfExists(ex.dir.resolve("assets"), mergedAssets);
            copyDirIfExists(ex.dir.resolve("jni"), mergedLib);
        }

        List<Path> jarInputs = new ArrayList<>();
        for (AarExtract ex : extracts) {
            Path classesJar = ex.dir.resolve("classes.jar");
            if (Files.isRegularFile(classesJar)) {
                jarInputs.add(classesJar);
            }
            Path libsDir = ex.dir.resolve("libs");
            if (Files.isDirectory(libsDir)) {
                Files.list(libsDir).filter(p -> p.getFileName().toString().endsWith(".jar")).forEach(jarInputs::add);
            }
        }
        if (jarInputs.isEmpty()) {
            throw new IllegalStateException("未在 AAR 中找到 classes.jar 或 libs/*.jar");
        }

        Path dexOut = workDir.resolve("dex_out");
        Files.createDirectories(dexOut);
        Path d8Log = workDir.resolve("d8.log");
        runD8(d8, minApi, dexOut, jarInputs, d8Log);

        List<Path> dexFiles = listDexFiles(dexOut);
        if (dexFiles.isEmpty()) {
            throw new IllegalStateException("d8 未生成 dex，检查日志: " + d8Log);
        }

        Path smaliRoot = mergedDir;
        int idx = 1;
        for (Path dex : dexFiles) {
            Path outSmali = idx == 1 ? smaliRoot.resolve("smali") : smaliRoot.resolve("smali_classes" + idx);
            Files.createDirectories(outSmali);
            Path baksmaliLog = workDir.resolve("baksmali_" + idx + ".log");
            runBaksmali(baksmaliJar, dex, outSmali, baksmaliLog);
            idx++;
        }

        Path mergedManifest = mergedDir.resolve("AndroidManifest.xml");
        String manifestPackage = firstOrNull(opts.get("manifestPackage"));
        mergeManifests(extracts, mergedManifest, manifestPackage);
        generateRuntimeRClasses(extracts, mergedDir.resolve("smali"));

        copyDirIfExists(mergedRes, outDir.resolve("res"));
        if (Files.isDirectory(mergedAssets) && hasAnyFile(mergedAssets)) {
            copyDirIfExists(mergedAssets, outDir.resolve("assets"));
        }
        if (Files.isDirectory(mergedLib) && hasAnyFile(mergedLib)) {
            copyDirIfExists(mergedLib, outDir.resolve("lib"));
        }
        copyDirIfExists(mergedDir.resolve("smali"), outDir.resolve("smali"));
        for (int i = 2; ; i++) {
            Path p = mergedDir.resolve("smali_classes" + i);
            if (!Files.isDirectory(p)) break;
            copyDirIfExists(p, outDir.resolve("smali_classes" + i));
        }
        Files.copy(mergedManifest, outDir.resolve("AndroidManifest.xml"), StandardCopyOption.REPLACE_EXISTING);

        System.out.println("转换完成");
        System.out.println("输出目录: " + outDir);
        System.out.println("工作目录: " + workDir);
        System.out.println("d8 日志: " + d8Log);
    }

    private static void generateRuntimeRClasses(List<AarExtract> extracts, Path smaliRoot) throws Exception {
        if (!Files.isDirectory(smaliRoot)) {
            return;
        }
        for (AarExtract ex : extracts) {
            Path manifest = ex.dir.resolve("AndroidManifest.xml");
            if (!Files.isRegularFile(manifest)) {
                continue;
            }
            ManifestModel mm = parseManifest(Files.readAllBytes(manifest));
            if (mm.packageName == null || mm.packageName.trim().isEmpty()) {
                continue;
            }
            Path rTxt = ex.dir.resolve("R.txt");
            if (!Files.isRegularFile(rTxt)) {
                continue;
            }
            Map<String, List<String>> byType = parseRtxt(rTxt);
            if (byType.isEmpty()) {
                continue;
            }
            for (Map.Entry<String, List<String>> e : byType.entrySet()) {
                String type = e.getKey();
                List<String> names = e.getValue();
                if (names == null || names.isEmpty()) continue;
                writeRTypeSmali(smaliRoot, mm.packageName, type, names);
            }
            writeRRootSmali(smaliRoot, mm.packageName);
        }
    }

    private static Map<String, List<String>> parseRtxt(Path rTxt) throws IOException {
        Map<String, List<String>> byType = new HashMap<>();
        List<String> lines = Files.readAllLines(rTxt, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line == null) continue;
            String t = line.trim();
            if (t.isEmpty()) continue;
            String[] parts = t.split("\\s+");
            if (parts.length < 3) continue;
            String kind = parts[0];
            if (!"int".equals(kind)) {
                continue;
            }
            String type = parts[1];
            String name = parts[2];
            if (type == null || type.isEmpty() || name == null || name.isEmpty()) {
                continue;
            }
            byType.computeIfAbsent(type, k -> new ArrayList<>()).add(name);
        }
        for (Map.Entry<String, List<String>> e : byType.entrySet()) {
            List<String> list = e.getValue();
            if (list != null) {
                Collections.sort(list);
            }
        }
        return byType;
    }

    private static void writeRRootSmali(Path smaliRoot, String pkg) throws IOException {
        String pkgPath = pkg.replace('.', '/');
        Path outDir = smaliRoot.resolve(pkgPath);
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("R.smali");
        if (Files.exists(outFile)) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(".class public final L").append(pkgPath).append("/R;\n");
        sb.append(".super Ljava/lang/Object;\n\n");
        sb.append(".method public constructor <init>()V\n");
        sb.append("    .registers 1\n\n");
        sb.append("    invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n\n");
        sb.append("    return-void\n");
        sb.append(".end method\n");
        Files.write(outFile, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void writeRTypeSmali(Path smaliRoot, String pkg, String type, List<String> names) throws IOException {
        String pkgPath = pkg.replace('.', '/');
        Path outDir = smaliRoot.resolve(pkgPath);
        Files.createDirectories(outDir);
        String className = "R$" + type;
        Path outFile = outDir.resolve(className + ".smali");
        if (Files.exists(outFile)) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(".class public final L").append(pkgPath).append("/").append(className).append(";\n");
        sb.append(".super Ljava/lang/Object;\n\n");

        for (String n : names) {
            if (n == null || n.isEmpty()) continue;
            sb.append(".field public static ").append(n).append(":I\n");
        }
        sb.append("\n");

        sb.append(".method static constructor <clinit>()V\n");
        sb.append("    .registers 8\n\n");
        sb.append("    invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;\n");
        sb.append("    move-result-object v0\n");
        sb.append("    if-eqz v0, :end\n\n");
        sb.append("    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;\n");
        sb.append("    move-result-object v1\n");
        sb.append("    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;\n");
        sb.append("    move-result-object v2\n");
        sb.append("    const-string v3, \"").append(type).append("\"\n\n");

        for (String n : names) {
            if (n == null || n.isEmpty()) continue;
            sb.append("    const-string v4, \"").append(n).append("\"\n");
            sb.append("    invoke-virtual {v1, v4, v3, v2}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I\n");
            sb.append("    move-result v5\n");
            sb.append("    sput v5, L").append(pkgPath).append("/").append(className).append(";->").append(n).append(":I\n\n");
        }

        sb.append(":end\n");
        sb.append("    return-void\n");
        sb.append(".end method\n\n");

        sb.append(".method public constructor <init>()V\n");
        sb.append("    .registers 1\n\n");
        sb.append("    invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n\n");
        sb.append("    return-void\n");
        sb.append(".end method\n");

        Files.write(outFile, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void printUsage() {
        System.out.println("AAR -> channelsdk 转换工具");
        System.out.println("用法示例:");
        System.out.println("  ./gradlew -p aar-channel-converter run --args=\"--aarDir=/path/to/aars --out=/path/to/channelsdk\"");
        System.out.println("  ./gradlew -p aar-channel-converter run --args=\"--aar=/a1.aar --aar=/a2.aar --out=/channelsdk\"");
        System.out.println("");
        System.out.println("参数:");
        System.out.println("  --aar=<path> 或 --aar <path>               可重复，指定 aar 文件");
        System.out.println("  --aarDir=<dir> 或 --aarDir <dir>           指定目录，自动收集 *.aar");
        System.out.println("  --out=<dir> 或 --out <dir>                 输出 channelsdk 目录");
        System.out.println("  --work=<dir> 或 --work <dir>               工作目录（不填则使用系统临时目录）");
        System.out.println("  --macTools=<dir> 或 --macTools <dir>       MacTools 目录（默认自动寻找仓库根目录下的 MacTools）");
        System.out.println("  --baksmali=<jar> 或 --baksmali <jar>       ps_baksmali.jar 路径（默认使用仓库 packagetool/libs/ps_baksmali.jar）");
        System.out.println("  --minApi=<n> 或 --minApi <n>               默认 21");
        System.out.println("  --manifestPackage=<pkg> 或 --manifestPackage <pkg>    输出 Manifest 的 package（不填则使用第一个 AAR manifest 的 package）");
        System.out.println("  --help                     显示帮助");
    }

    private static Map<String, List<String>> parseArgs(String[] args) {
        Map<String, List<String>> map = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (!a.startsWith("--")) continue;
            String raw = a.substring(2);
            String k;
            String inlineV = null;
            int eq = raw.indexOf('=');
            if (eq > 0) {
                k = raw.substring(0, eq);
                inlineV = raw.substring(eq + 1);
            } else {
                k = raw;
            }
            if (k.equals("help")) {
                map.put("help", Collections.singletonList("true"));
                continue;
            }
            String v = inlineV;
            if (v == null) {
                if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                    v = args[++i];
                }
            }
            map.computeIfAbsent(k, kk -> new ArrayList<>()).add(v);
        }
        return map;
    }

    private static String firstOrNull(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        return list.get(0);
    }

    private static int parseIntOrDefault(String s, int def) {
        if (s == null) return def;
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static void unzip(Path zip, Path destDir) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(zip.toFile()));
             ZipInputStream zis = new ZipInputStream(in)) {
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                Path out = destDir.resolve(e.getName()).normalize();
                if (!out.startsWith(destDir)) {
                    throw new IOException("非法 zip 条目路径: " + e.getName());
                }
                Files.createDirectories(out.getParent());
                try (OutputStream os = Files.newOutputStream(out)) {
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = zis.read(buf)) > 0) {
                        os.write(buf, 0, r);
                    }
                }
            }
        }
    }

    private static void copyDirIfExists(Path from, Path to) throws IOException {
        if (!Files.exists(from)) return;
        if (!Files.isDirectory(from)) return;
        Files.createDirectories(to);
        Files.walkFileTree(from, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                Path rel = from.relativize(dir);
                Path target = to.resolve(rel);
                Files.createDirectories(target);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path rel = from.relativize(file);
                Path target = to.resolve(rel);
                Files.createDirectories(target.getParent());
                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static boolean hasAnyFile(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return false;
        try (Stream<Path> s = Files.walk(dir)) {
            return s.anyMatch(Files::isRegularFile);
        }
    }

    private static List<String> listAars(File dir) throws IOException {
        if (!dir.isDirectory()) {
            throw new IllegalArgumentException("不是目录: " + dir.getAbsolutePath());
        }
        List<String> out = new ArrayList<>();
        File[] arr = dir.listFiles((d, name) -> name != null && name.endsWith(".aar"));
        if (arr != null) {
            for (File f : arr) out.add(f.getAbsolutePath());
        }
        out.sort(String::compareTo);
        return out;
    }

    private static List<Path> listDexFiles(Path dexOut) throws IOException {
        List<Path> list = new ArrayList<>();
        try (Stream<Path> s = Files.list(dexOut)) {
            s.filter(p -> p.getFileName().toString().startsWith("classes") && p.getFileName().toString().endsWith(".dex"))
                    .forEach(list::add);
        }
        list.sort((a, b) -> a.getFileName().toString().compareTo(b.getFileName().toString()));
        return list;
    }

    private static void runD8(Path d8, int minApi, Path dexOut, List<Path> jarInputs, Path logFile) throws IOException, InterruptedException {
        List<String> cmd = new ArrayList<>();
        cmd.add(d8.toString());
        cmd.add("--min-api");
        cmd.add(String.valueOf(minApi));
        cmd.add("--output");
        cmd.add(dexOut.toString());
        for (Path p : jarInputs) cmd.add(p.toString());

        runProcess(cmd, logFile);
    }

    private static void runBaksmali(Path baksmaliJar, Path dex, Path smaliOut, Path logFile) throws IOException, InterruptedException {
        List<String> cmd = new ArrayList<>();
        cmd.add("java");
        cmd.add("-cp");
        cmd.add(baksmaliJar.toString());
        cmd.add("ps.org.jf.baksmali.Main");
        cmd.add("disassemble");
        cmd.add(dex.toString());
        cmd.add("-o");
        cmd.add(smaliOut.toString());

        runProcess(cmd, logFile);
    }

    private static void runProcess(List<String> cmd, Path logFile) throws IOException, InterruptedException {
        Files.createDirectories(logFile.getParent());
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        pb.redirectOutput(logFile.toFile());
        Process p = pb.start();
        int code = p.waitFor();
        if (code != 0) {
            throw new RuntimeException("Command failed with exit code: " + code + "，日志: " + logFile);
        }
    }

    private static void mergeManifests(List<AarExtract> extracts, Path outManifest, String pkgOverride) throws Exception {
        List<ManifestModel> models = new ArrayList<>();
        for (AarExtract ex : extracts) {
            Path mf = ex.dir.resolve("AndroidManifest.xml");
            if (Files.isRegularFile(mf)) {
                byte[] bytes = Files.readAllBytes(mf);
                models.add(parseManifest(bytes));
            }
        }
        if (models.isEmpty()) {
            throw new IllegalStateException("AAR 中未找到 AndroidManifest.xml");
        }

        String outPkg = pkgOverride;
        if (outPkg == null || outPkg.trim().isEmpty()) {
            outPkg = models.get(0).packageName;
        }
        if (outPkg == null || outPkg.trim().isEmpty()) {
            outPkg = "com.channel.sdk";
        }

        Set<String> permissions = new HashSet<>();
        List<Element> appChildren = new ArrayList<>();
        Set<String> appKeys = new HashSet<>();

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();
        Element manifest = doc.createElement("manifest");
        manifest.setAttribute("xmlns:android", "http://schemas.android.com/apk/res/android");
        manifest.setAttribute("package", outPkg);
        doc.appendChild(manifest);

        for (ManifestModel m : models) {
            permissions.addAll(m.permissions);
        }
        for (String perm : permissions) {
            Element p = doc.createElement("uses-permission");
            p.setAttribute("android:name", perm);
            manifest.appendChild(p);
        }

        Element application = doc.createElement("application");
        manifest.appendChild(application);

        for (ManifestModel m : models) {
            for (Element child : m.applicationChildren) {
                String key = appKey(child);
                if (key == null) continue;
                if (appKeys.add(key)) {
                    Node imported = doc.importNode(child, true);
                    application.appendChild(imported);
                }
            }
        }

        writeXml(doc, outManifest);
    }

    private static ManifestModel parseManifest(byte[] xmlBytes) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(new ByteArrayInputStream(xmlBytes));
        Element manifest = doc.getDocumentElement();

        String pkg = manifest.getAttribute("package");
        Set<String> perms = new HashSet<>();
        NodeList uses = manifest.getElementsByTagName("uses-permission");
        for (int i = 0; i < uses.getLength(); i++) {
            Node n = uses.item(i);
            if (n instanceof Element) {
                Element e = (Element) n;
                String name = getAndroidAttr(e, "name");
                if (name != null && !name.isEmpty()) perms.add(name);
            }
        }

        List<Element> appChildren = new ArrayList<>();
        NodeList apps = manifest.getElementsByTagName("application");
        if (apps.getLength() > 0 && apps.item(0) instanceof Element) {
            Element app = (Element) apps.item(0);
            NodeList nodes = app.getChildNodes();
            for (int i = 0; i < nodes.getLength(); i++) {
                Node n = nodes.item(i);
                if (n instanceof Element) {
                    appChildren.add((Element) n);
                }
            }
        }

        return new ManifestModel(pkg, perms, appChildren);
    }

    private static String getAndroidAttr(Element e, String localName) {
        String v = e.getAttribute("android:" + localName);
        if (v != null && !v.isEmpty()) return v;
        v = e.getAttributeNS("http://schemas.android.com/apk/res/android", localName);
        if (v != null && !v.isEmpty()) return v;
        return null;
    }

    private static String appKey(Element e) {
        String tag = e.getTagName();
        String name = getAndroidAttr(e, "name");
        if ("provider".equals(tag)) {
            String auth = getAndroidAttr(e, "authorities");
            if (auth != null && !auth.isEmpty()) return "provider:auth:" + auth;
        }
        if (name != null && !name.isEmpty()) {
            return tag + ":name:" + name;
        }
        return tag + ":raw:" + normalizeElement(e);
    }

    private static String normalizeElement(Element e) {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(e.getTagName());
        org.w3c.dom.NamedNodeMap attrs = e.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            Node a = attrs.item(i);
            sb.append(" ").append(a.getNodeName()).append("=").append(a.getNodeValue());
        }
        sb.append(">");
        return sb.toString();
    }

    private static void writeXml(Document doc, Path out) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        Files.createDirectories(out.getParent());
        try (OutputStream os = Files.newOutputStream(out)) {
            t.transform(new DOMSource(doc), new StreamResult(os));
        }
    }

    private static String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private static Path findRepoRoot(Path start) {
        Path p = start;
        for (int i = 0; i < 8 && p != null; i++) {
            if (Files.isDirectory(p.resolve("MacTools")) && Files.isDirectory(p.resolve("packagetool"))) {
                return p;
            }
            p = p.getParent();
        }
        return start;
    }

    private static class AarExtract {
        final Path aar;
        final Path dir;

        AarExtract(Path aar, Path dir) {
            this.aar = aar;
            this.dir = dir;
        }
    }

    private static class ManifestModel {
        final String packageName;
        final Set<String> permissions;
        final List<Element> applicationChildren;

        ManifestModel(String packageName, Set<String> permissions, List<Element> applicationChildren) {
            this.packageName = packageName;
            this.permissions = permissions;
            this.applicationChildren = applicationChildren;
        }
    }

    private static final class PathsEx {
        static Path cwd() {
            return new File(".").toPath().toAbsolutePath().normalize();
        }
    }
}
