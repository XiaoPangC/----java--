package com.zjwl.packagetool.module.resource.module.manifest.impl.server;


import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.module.resource.module.assets.impl.AssetsImpl;
import com.zjwl.packagetool.module.resource.module.manifest.impl.ManifestImpl;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.module.resource.module.mergeicon.MergeIconApi;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.ImageUtils;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.PropertiesUtil;
import com.zjwl.packagetool.util.SmaliUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Attribute;
import org.dom4j.Element;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Create by Fsp on 2020-05-04
 * Use for manfest包信息基础管理类
 */
public class BasePackServer {
    //包名
    private static BasePackServer packageInfo;
    ManifestManager manager;
    ManifestImpl impl;

    public BasePackServer(ManifestImpl impl) {
        this.impl = impl;
        manager = ManifestManager.getInstance();
    }

    public static BasePackServer getInstance(ManifestImpl impl) {
        if (packageInfo == null) {
            packageInfo = new BasePackServer(impl);
        }
        return packageInfo;
    }

    public void init() {
        dealSpecial();
        //应用名字修改
        dealAppName();
        //application
        dealApplicationName();
        //开启全局硬件加速，避免卡顿
        applicationHardwareAccelerated();
        applicationResizeableActivity();
        //图标
        dealIcon();
        //隐私闪屏
//        dealPrivacySplash();
        //闪屏
        dealSplash();
        dealMainClass();
        dealInstallLocation();

        //版本号修改
        dealVersion();
        //系统版本号修改
        dealSdkVersion();
        //设置全屏主题和全面屏配置
        dealFullScreen();
        //切支付组件
        dealPay();
        //权限问题
        dealPermission();
        //gowan参数
        dealSdkParam();
        //包名修改
        dealPackageName();
        //dom4j先写入
        manager.writeManifest();
        //修改游戏内组件的包名，否则会多渠道冲突
        dealGameConfigPackagename();

    }

    //处理主游戏页面的内容
    private void dealMainClass() {
        if (manager.elementApplication==null){
            FLogger.d("manager.elementApplication==null");
        }
        ManifestMainClassDeal.ensureViewDeepLinkForMainActivity(manager,manager.elementApplication,impl.gameMainActivity);
    }

    private void dealGameConfigPackagename() {
        if (PackInfo.getInstance().getPackageName() == null) {
            return;
        }
        manager.dealManifestReplaceApplicationPlatform(impl.decompilePackageName, null);
//        for (Element element : elementRoot.elements()) {
//            if (element.asXML().contains(decompilePackageName)) {
//
//            }
//
//        }
//        for (Element element : elementApplication.elements()) {
//            if (element.asXML().contains(decompilePackageName)) {
//                element.asXML().replace(decompilePackageName, PackInfo.getInstance().getPackageName());
//            }
//        }
    }

    /**
     * 修改包名
     */
    private void dealPackageName() {
        if (PackInfo.getInstance().getPackageName() == null) {
            return;
        }
        try {
//            byte[] b = PackInfo.getInstance().getPackageName().getBytes(ConfigLocalConsts.LOCAL_CHARSET);
            for (Attribute attribute : manager.elementRoot.attributes()) {
                if (attribute.getName().equals("package")) {
                    attribute.setValue(PackInfo.getInstance().getPackageName());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

//            FLogger.d("当前旧包名"+decompilePackageName);
//            dealManifestReplace(decompilePackageName);

    }

    /**
     * 修改sdk参数
     */
    private void dealSdkParam() {


        Map<String, String> sdkParams = LocalSubjectConfig.getInstance().getManifestMetaData();
        String sdkConfigFilePath = PackControlVO.getInstance().getDecompileApkPath() + File.separator + "assets" + File.separator + LocalSubjectConfig.getInstance().sdkConfigFileName;

        if (sdkParams.size() > 0)
            AssetsImpl.modifyIniFile(sdkConfigFilePath, sdkParams);
//        manager.changeMetaElement("GOWAN_AppID", SdkParams.getInstance().getAppId());
//        manager.changeMetaElement("GOWAN_Appkey", SdkParams.getInstance().getAppKey());
//        manager.changeMetaElement("GOWAN_GAMEID", SdkParams.getInstance().getGameId());
//        manager.changeMetaElement("GOWAN_ChanleId", SdkParams.getInstance().getPackageId());
//        manager.changeMetaElement("GOWAN_GAMENAME", SdkParams.getInstance().getGameName() == null ? PackInfo.getInstance().getAppName() : SdkParams.getInstance().getGameName());
//        //不需要特殊改变渠道id值
//        if (SdkParams.getInstance().getSpecialChannelId() != null) {
//            manager.changeMetaElement("GOWAN_Platform_ChanleId", SdkParams.getInstance().getSpecialChannelId());
//        } else {
//            manager.changeMetaElement("GOWAN_Platform_ChanleId", PackControlVO.getInstance().getPlatformId());
//        }

    }

    private void dealPermission() {
        manager.addMetaElement("unityplayer.SkipPermissionsDialog", "true");
    }

    private void dealPay() {
    }

    private void dealFullScreen() {
        manager.addMetaElement("android.max_aspect", "2.2");
    }

    private void dealSdkVersion() {
        // <uses-sdk android:minSdkVersion="19" android:targetSdkVersion="26" />
        if (Integer.parseInt(PackInfo.getInstance().getTargetSdkVersion()) >= 30) {
            PackInfo.getInstance().setUseV2Sign(true);
        }
        if (PackInfo.getInstance().getMinSdkVersion() != null && PackInfo.getInstance().getTargetSdkVersion() != null) {
            Element element = manager.document.getRootElement().addElement("uses-sdk");
            element.addAttribute("android:minSdkVersion", PackInfo.getInstance().getMinSdkVersion());
            element.addAttribute("android:targetSdkVersion", PackInfo.getInstance().getTargetSdkVersion());
            FLogger.d("android:minSdkVersion:" + PackInfo.getInstance().getMinSdkVersion() + " android:targetSdkVersion:" + PackInfo.getInstance().getTargetSdkVersion());
        }

    }

    /**
     * 处理包的版本号，要改哪个就改哪个
     */
    private void dealVersion() {
        //android:versionCode="106110" android:versionName="1.6.2"
        if (!TextUtil.isEmpty(PackInfo.getInstance().getAppVersionCode())) {
            boolean containCode = false;
            for (Attribute attribute : manager.elementRoot.attributes()) {
                if (attribute.getName().equals("{http://schemas.android.com/apk/res/android}versionCode")) {
                    attribute.setValue(PackInfo.getInstance().getAppVersionCode());
                    containCode = true;
                    break;
                }
            }
            if (!containCode) {
                manager.elementRoot.addAttribute("android:versionCode", PackInfo.getInstance().getAppVersionCode());
            }
        }
        if (!TextUtil.isEmpty(PackInfo.getInstance().getAppVersionName())) {
            boolean containName = false;
            for (Attribute attribute : manager.elementRoot.attributes()) {
                if (attribute.getName().equals("{http://schemas.android.com/apk/res/android}versionName")) {
                    attribute.setValue(PackInfo.getInstance().getAppVersionName());
                    containName = true;
                    break;
                }
            }
            if (!containName) {
                manager.elementRoot.addAttribute("android:versionName", PackInfo.getInstance().getAppVersionName());
            }
        }
//        for (Attribute attribute : manager.elementRoot.attributes()) {
//            if (attribute.getName().equals("{http://schemas.android.com/apk/res/android}versionCode")) {
//                attribute.setValue(PackInfo.getInstance().getAppVersionCode());
//            }
//            if (attribute.getName().equals("{http://schemas.android.com/apk/res/android}versionName")) {
//                attribute.setValue(PackInfo.getInstance().getAppVersionName());
//            }
//        }
    }

    private void dealInstallLocation() {
        for (Attribute attribute : manager.elementRoot.attributes()) {
            if (attribute.getName().equals("{http://schemas.android.com/apk/res/android}installLocation")) {
                attribute.setValue("auto");
            }
        }
    }


    private void dealApplicationName() {
//        decompilePackageName = elementRoot.attributeValue("package");
        manager.elementRoot.attribute("package").setValue(PackInfo.getInstance().getPackageName());
    }

    //分屏/多窗口展示
    private void applicationResizeableActivity() {
        Boolean override = PackInfo.getInstance().getResizeableActivity();
        String value = (override != null && override) ? "true" : "false";
        boolean containValue = false;
        for (Attribute attribute : manager.elementApplication.attributes()) {
            if (attribute.getName().equals("resizeableActivity") || attribute.getName().contains("resizeableActivity")) {
                attribute.setValue(value);
                containValue = true;
            }
        }
        if (!containValue) {
            manager.elementApplication.addAttribute("android:resizeableActivity", value);
        }
    }
    private void applicationHardwareAccelerated() {
        boolean containValue = false;
        for (Attribute attribute : manager.elementApplication.attributes()) {
            if (attribute.getName().equals("hardwareAccelerated")) {
                manager.elementApplication.attributeValue(attribute.getName(), "true");
                containValue = true;
            }
        }
        if (!containValue) {
            manager.elementApplication.addAttribute("android:hardwareAccelerated", "true");
        }
    }

    /**
     * 特殊处理部分apktool不兼容的内容
     */
    private void dealSpecial() {
        for (Attribute attribute : manager.elementApplication.attributes()) {
            if (attribute.getName().equals("{http://schemas.android.com/apk/res/android}appComponentFactory")) {
                String value = attribute.getValue();
                manager.elementApplication.remove(attribute);
                manager.elementApplication.addAttribute("appComponentFactory", value);
            }
        }

        for (Attribute attribute : manager.elementApplication.attributes()) {
            if (attribute.getName().contains("extractNativeLibs")) {
                attribute.setValue("true");
            }
        }
    }
    /**
     * 处理应用名字
     */
    private void dealAppName() {
        String appName = PackInfo.getInstance().getAppName();
        if (appName == null) {
            return;
        }

        try {
            // 设置 application 的 label
            Attribute appLabelAttr = manager.elementApplication.attribute("label");
            if (appLabelAttr != null) {
                String oldAppLabel = appLabelAttr.getValue();
                appLabelAttr.setValue(appName);

                // 遍历 activity
                for (Element element : manager.elementApplication.elements("activity")) {
                    Attribute actLabelAttr = element.attribute("label");
                    if (actLabelAttr != null) {
                        String oldActLabel = actLabelAttr.getValue();
                        // 只有当 activity 的 label 和 application 原始 label 一致时才替换
                        if (oldAppLabel != null && oldAppLabel.equals(oldActLabel)) {
                            actLabelAttr.setValue(appName);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            FLogger.d("设置应用名失败：" + e.getMessage());
        }
    }

    private static final Pattern pattern = Pattern.compile("[a-zA-Z0-9$_.]");

    /**
     * 处理icon相关事宜，20251110修改，只需要放在一个文件夹里面引用得了
     */
    private void dealIcon() {
        PrintUtil.print("检查icon 是否需要处理；" + PackInfo.getInstance().getAppIcon());
        //TODO 需要增加 自动在原图增加角标的功能，因为分辨率不一样，这个路径选择要做好非空判断
        if (PackInfo.getInstance().getAppIcon() == null) {
            return;
        }
        File iconFile = new File(PackInfo.getInstance().getAppIcon());
        if (!iconFile.exists() && !iconFile.isFile()) {
            PrintUtil.print("icon不存在：" + PackInfo.getInstance().getAppIcon());
            return;
        }
        //用来判断名字是否一样，面的冲突了
        String oriIconName = manager.elementApplication.attributeValue("icon");
        String iconName = oriIconName.substring(oriIconName.indexOf("/") + 1);

        String decompileResPath = FileUtil.getFilePath(impl.decompile_path, "res");
        File mipmapFile = new File(decompileResPath+File.separator+"mipmap");
        if (!mipmapFile.exists()){
            mipmapFile.mkdirs();
        }
        //图片路径
        String finalIcon;

        if (PackInfo.getInstance().getAppIcon().contains("/") || PackInfo.getInstance().getAppIcon().contains("\\")) {
            //有路径的参数
            finalIcon = dealIconConner(PackInfo.getInstance().getAppIcon());
        } else {
            //无路径参数
            finalIcon = dealIconConner(FileUtil.getFilePath(ConfigLocalConsts.getLocalPackageInfoPath, "icon", PackInfo.getInstance().getAppIcon()));
        }
        String newIconName="packtool_"+iconName ;
        FLogger.d(ImageUtils.ImageFormatConversion("png", finalIcon) + " " + FileUtil.getFilePath(mipmapFile.getPath(), newIconName+ ".png"));
        try {
            FileUtil.copyQuickFile(ImageUtils.ImageFormatConversion("png", finalIcon), FileUtil.getFilePath(mipmapFile.getPath(), newIconName+ ".png"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        // 设置 application 的 icon
        Attribute appLabelAttr = manager.elementApplication.attribute("icon");
        if (appLabelAttr != null) {
            appLabelAttr.setValue("@mipmap/"+newIconName);
        }
//
//        File decompileRes = new File(decompileResPath);
//        File[] decompilefiles = null;
//        if (decompileRes.isDirectory()) {
//            decompilefiles = decompileRes.listFiles(new FileFilter() {
//                @Override
//                public boolean accept(File file) {
//                    if (file.getName().startsWith("drawable") || file.getName().startsWith("mipmap")) {
//                        if (file.getName().contains("anydpi")) {
//                            return false;
//                        }
//                        return true;
//                    }
//                    return false;
//                }
//            });
//
//        }
//        String finalIcon;
//
//        if (PackInfo.getInstance().getAppIcon().contains("/") || PackInfo.getInstance().getAppIcon().contains("\\")) {
//            //有路径的参数
//            finalIcon = dealIconConner(PackInfo.getInstance().getAppIcon());
//        } else {
//            //无路径参数
//            finalIcon = dealIconConner(FileUtil.getFilePath(ConfigLocalConsts.getLocalPackageInfoPath, "icon", PackInfo.getInstance().getAppIcon()));
//        }
//        for (File file : decompilefiles) {
//            //文件夹内资源判断是否有重复有则替换，无则不复制,减少apk大小
//            if (file.isDirectory()) {
//                for (File pngFile : file.listFiles()) {
//                    if (pngFile.getName().equals(iconName + ".png") || pngFile.getName().equals(iconName + ".jpg")) {
//                        try {
//                            // 删除原有文件（无论是 .jpg 还是 .png）
//                            if (pngFile.exists()) {
//                                if (!pngFile.delete()) {
//                                    throw new IOException("Failed to delete existing file: " + pngFile.getPath());
//                                }
//                            }
//
//                            // 执行复制操作
//                            FLogger.d(ImageUtils.ImageFormatConversion("png", finalIcon) + " " + FileUtil.getFilePath(file.getPath(), iconName + ".png"));
//                            FileUtil.copyQuickFile(ImageUtils.ImageFormatConversion("png", finalIcon), FileUtil.getFilePath(file.getPath(), iconName + ".png"));
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                }
//
//            }

            //mipmap-anydpi-v26 会有xml的文件存在，同名字又会资源冲突
//            if (FileUtil.getFileExist(FileUtil.getFilePath(file.getPath(), iconName + ".xml"))) {
//                FileUtil.delete(FileUtil.getFilePath(file.getPath(), iconName + ".xml"));
//            }
//        }
// ====== 新增部分：自适应图标 foreground 兜底 ======
//        try {
//            ensureAdaptiveIconForeground(decompileResPath, iconName, ImageUtils.ImageFormatConversion("png", finalIcon));
//        } catch (Exception e) {
//            FLogger.d("检查/兜底 adaptive icon 前景失败: " + e.getMessage());
//        }

    }
    /**
     * 如果 anydpi-v26 下的 <iconName>.xml 是 <adaptive-icon>，则解析 android:foreground 引用，
     * 并在所有 mipmap-/drawable-* 目录为该前景资源补齐 PNG（不存在才复制）。
            *
            * @param resRoot   反编译后 res 目录路径
            * @param iconName  应用图标名（来自 application android:icon 的 @mipmap/<iconName>）
            * @param pngSource 已处理好的 png 文件路径（建议传入你上面生成的 finalIcon 的 png 版本）
            */
    private static void ensureAdaptiveIconForeground(String resRoot, String iconName, String pngSource) throws IOException {
        // 只检查 anydpi-v26 的 xml
        File v26Xml = new File(resRoot, "mipmap-anydpi-v26/" + iconName + ".xml");
        if (!v26Xml.isFile()) return;

        String xml = new String(java.nio.file.Files.readAllBytes(v26Xml.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        if (!xml.contains("<adaptive-icon")) return;

        // 解析 android:foreground="@mipmap/xxx" 或 "@drawable/xxx"
        String fgType = null, fgName = null;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("android:foreground\\s*=\\s*\"@([a-zA-Z]+)/([^\"]+)\"")
                .matcher(xml);
        if (m.find()) { fgType = m.group(1); fgName = m.group(2); }
        if (fgType == null || fgName == null) {
            FLogger.d("未解析到 android:foreground，跳过兜底");
            return;
        }

        // 预读源图一次
        java.awt.image.BufferedImage src = javax.imageio.ImageIO.read(new File(pngSource));
        if (src == null) throw new IOException("无法读取图标源图：" + pngSource);

        File[] dirs = new File(resRoot).listFiles(File::isDirectory);
        if (dirs == null) return;

        for (File dir : dirs) {
            String dn = dir.getName();
            boolean matchType = (fgType.equals("mipmap") && dn.startsWith("mipmap-"))
                    || (fgType.equals("drawable") && dn.startsWith("drawable-"));
            if (!matchType) continue;
            if (dn.contains("anydpi")) continue;

            File png = new File(dir, fgName + ".png");
            File webp = new File(dir, fgName + ".webp");
            if (png.isFile() || webp.isFile()) continue; // 已有就不覆盖

            Integer canvas = canvasPxForDensityDir(dn);   // mdpi=108, hdpi=162, xhdpi=216, xxhdpi=324, xxxhdpi=432
            if (canvas == null) continue;                 // 未识别的密度目录跳过

            int size = canvas;
            int content = (int) Math.round(size * 0.66);  // 安全区≈66%
            int pad = (size - content) / 2;

            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = out.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,   java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING,       java.awt.RenderingHints.VALUE_RENDER_QUALITY);

            // 将源图等比缩放到 content×content 居中绘制（不拉伸变形）
            int sw = src.getWidth(), sh = src.getHeight();
            double scale = Math.min((double)content / sw, (double)content / sh);
            int dw = (int)Math.round(sw * scale);
            int dh = (int)Math.round(sh * scale);
            int dx = pad + (content - dw) / 2;
            int dy = pad + (content - dh) / 2;
            g.drawImage(src, dx, dy, dx + dw, dy + dh, 0, 0, sw, sh, null);
            g.dispose();

            ensureDir(dir.getAbsolutePath());
            javax.imageio.ImageIO.write(out, "png", png);
            FLogger.d("生成前景（66% 安全区）：" + png.getAbsolutePath() + "  画布=" + size + "px, 内容≈" + content + "px");
        }
    }

    // 识别密度目录对应的 108dp 画布像素
    private static Integer canvasPxForDensityDir(String dirName) {
        // 只取第一个密度标记（mipmap-xxhdpi[-v26] 这种也兼容）
        String d = dirName.replace("mipmap-", "").replace("drawable-", "");
        if (d.contains("-")) d = d.substring(0, d.indexOf('-'));
        switch (d) {
            case "mdpi":   return 108;
            case "hdpi":   return 162;
            case "xhdpi":  return 216;
            case "xxhdpi": return 324;
            case "xxxhdpi":return 432;
            default:       return null;
        }
    }


    /** 简易创建目录（你已有 ensureDir 也可以直接用它） */
    private static File ensureDir(String path) {
        File dir = new File(path);
        if (dir.exists()) {
            if (!dir.isDirectory()) throw new RuntimeException("同名文件阻塞目录创建: " + path);
            return dir;
        }
        if (!dir.mkdirs()) throw new RuntimeException("创建目录失败: " + path);
        return dir;
    }

    /**
     * 如有添加角标需求则添加
     *
     * @param iconPath
     * @return
     */
    private String dealIconConner(String iconPath) {
        //新增直接在渠道模块找是否有icon角标
        if (FileUtil.getFileExist(FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformDirPath(), "config_conner", "conner.png"))) {
            PackInfo.getInstance().setAppIconConner(FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformDirPath(), "config_conner", "conner.png"));
        }

        if (PackInfo.getInstance().getAppIconConner() == null) {
            return iconPath;
        }
        if (!PackInfo.getInstance().getAppIconConner().endsWith(".png")) {
            PrintUtil.print("错误：请使用png角标");
            return iconPath;
        }
        PrintUtil.print("正在添加icon角标");
        //如有角标则需要添加角标
        if (PackInfo.getInstance().getAppIconConner().contains("/") || PackInfo.getInstance().getAppIconConner().contains("\\")) {
            //有路径的参数
            return MergeIconApi.getInstance().getMergeIconPath(iconPath, PackInfo.getInstance().getAppIconConner());
        } else {
            //无路径参数
            return MergeIconApi.getInstance().getMergeIconPath(iconPath, FileUtil.getFilePath(ConfigLocalConsts.getLocalPackageInfoPath, "icon", PackInfo.getInstance().getAppIconConner()));
        }


    }

    /**
     * 处理闪屏相关事宜
     * 1、如果是渠道需要用自己的闪屏，则只使用渠道接入下的闪屏
     */
    private void dealSplash() {
//如果是渠道需要用自己的闪屏，则不需要走下面
        String sdkPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), "channelsdk");
        //com.jhyx.common.service.secret.SecretActivity.smali
        String channelSplashClass=SmaliUtil.findRealSmali(sdkPath,LocalSubjectConfig.getInstance().splashClassChannel);
        if(!TextUtil.isEmpty(channelSplashClass)){
            FLogger.d("有渠道闪屏："+channelSplashClass );
            //传类名即可
            dealSplashUseFormPlatform(LocalSubjectConfig.getInstance().splashClassChannel);
            return;
        }
        //没有渠道的就用自己的，因为自己渠道有隐私政策窗口
        //先判断是否需要，配置控制
        if (PackInfo.getInstance().isNeedSDKPrivacyActivity()) {
            // 2. 尝试查找通用闪屏
            // 先找 channelsdk 目录
            String realSplashClass = SmaliUtil.findRealSmali(sdkPath, LocalSubjectConfig.getInstance().splashClassCommon);
            // 找不到则找根目录
            String platformPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName());
            if (TextUtil.isEmpty(realSplashClass)) {
                realSplashClass = SmaliUtil.findRealSmali(platformPath, LocalSubjectConfig.getInstance().splashClassCommon);
            }
            // 找不到则找 BaseResource 目录 (通用目录)
            if (TextUtil.isEmpty(realSplashClass)) {
                String baseResPath = ConfigLocalConsts.getLocalResPathCommonSdk;
                realSplashClass = SmaliUtil.findRealSmali(baseResPath, LocalSubjectConfig.getInstance().splashClassCommon);
            }

            if (TextUtil.isEmpty(realSplashClass)) {
                FLogger.d("没有融合闪屏，请查看问题。寻找路径：" + sdkPath + " 或 " + platformPath + " 或 " + ConfigLocalConsts.getLocalResPathCommonSdk + "，类名：" + LocalSubjectConfig.getInstance().splashClassCommon);
                return;
            }
            //传类名即可
            dealSplashUseFormPlatform(LocalSubjectConfig.getInstance().splashClassCommon);
        } else {
           FLogger.d("传入打包配置-不需要闪屏" );
        }

    }

    /**
     * 识别是否有渠道所需的闪屏配置
     *
     * @return 是否有渠道所需
     */
    private boolean dealSplashUseFormPlatform(String splashSmaliPath) {


        FLogger.d("需要闪屏" + splashSmaliPath);
        //先删除主入口
        List<Element> elementList = manager.elementApplication.elements("activity");
        for (Element element : elementList) {
            if (element.asXML().contains("android.intent.action.MAIN")) {
                element.remove(element.element("intent-filter"));
                break;
            }
        }
//        manager.delElement("activity", "name", "com.gowan.commonsdk_platformsdk.SplashActivity");
//        manager.delElement("activity", "name", LocalSubjectConfig.getInstance().splashClassPath);
        Element splashActivity = manager.elementApplication.addElement("activity");
//        splashActivity.addAttribute("android:name", "com.gowan.commonsdk_platformsdk.SplashActivity");
        splashActivity.addAttribute("android:name", splashSmaliPath);
        splashActivity.addAttribute("android:configChanges", "orientation|screenSize|keyboardHidden");
        splashActivity.addAttribute("android:launchMode", "singleTop");
        splashActivity.addAttribute("android:exported", "true");

        splashActivity.addAttribute("android:theme", "@android:style/Theme.Light.NoTitleBar.Fullscreen");

        splashActivity.addAttribute("android:screenOrientation", impl.isLandspace ? "sensorLandscape" : "portrait");
        Element intentFilter = splashActivity.addElement("intent-filter");
        Element action = intentFilter.addElement("action");
        Element category = intentFilter.addElement("category");
        action.addAttribute("android:name", "android.intent.action.MAIN");
        category.addAttribute("android:name", "android.intent.category.LAUNCHER");

        //3、找到meta的跳转的游戏页
//        manager.delElement("meta-data", "name", "gowan_MainActivity");
        manager.delElement("meta-data", "name", LocalSubjectConfig.getInstance().splashClassCommon);
        FLogger.d("主界面：" + impl.gameMainActivity);
//        manager.addMetaElement("gowan_MainActivity", impl.gameMainActivity);
        manager.delElement("meta-data", "name", LocalSubjectConfig.getInstance().splashMetaName);

        manager.addMetaElement(LocalSubjectConfig.getInstance().splashMetaName, impl.gameMainActivity);

        return true;
    }

    /**
     * 将图片放进资源库里
     *
     * @param targetImageName 存放在包内的图片名字
     * @param defaultName     默认给的图片名字（传入违规的情况）
     * @param imagePath       图片路径
     */
    private String putImageInResFile(String targetImageName, String defaultName, String imagePath) {
        Matcher matcher = pattern.matcher(targetImageName);
        if (!matcher.matches()) {
            targetImageName = defaultName;
        }
        String decompileResPath = FileUtil.getFilePath(impl.decompile_path, "res");
        File decompileRes = new File(decompileResPath);
        File[] decompilefiles = null;
        if (decompileRes.isDirectory()) {
            decompilefiles = decompileRes.listFiles(new FileFilter() {
                @Override
                public boolean accept(File file) {
                    if (file.getName().startsWith("drawable") || file.getName().startsWith("mipmap")) {
                        if (file.getName().contains("anydpi")) {
                            return false;
                        }
                        return true;
                    }
                    return false;
                }
            });

        }

        for (File file : decompilefiles) {
            try {
                FileUtil.copyQuickFile(ImageUtils.ImageFormatConversion("png", imagePath), FileUtil.getFilePath(file.getPath(), targetImageName + ".png"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            //mipmap-anydpi-v26 会有xml的文件存在，同名字又会资源冲突
            if (FileUtil.getFileExist(FileUtil.getFilePath(file.getPath(), targetImageName + ".xml"))) {
                FileUtil.delete(FileUtil.getFilePath(file.getPath(), targetImageName + ".xml"));
            }
        }
        return targetImageName;
    }
}
