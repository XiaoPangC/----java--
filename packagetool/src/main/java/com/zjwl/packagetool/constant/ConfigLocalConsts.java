package com.zjwl.packagetool.constant;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.FileUtil;

import java.io.File;
import java.text.SimpleDateFormat;

/**
 * 本地配置
 */
public class ConfigLocalConsts {
    //本地目录(jar所在目录)
    public static final String getBaseLocalPath() {
        if ((new File(System.getProperty("java.class.path")).getParent())!=null&&new File((new File(System.getProperty("java.class.path")).getParent())).isDirectory()) {
            //打包后jar路径
            return (new File(System.getProperty("java.class.path")).getParent());
        } else {
            //编译器路径
            return System.getProperty("user.dir");
        }

    }

    /**
     * 打包编译默认编码:utf-8
     */
    public static String LOCAL_CHARSET ="UTF-8";

    //固定的dex生成位置，反编译目录的指定文件夹
    public static String AUTO_DEX_PATH = "smalidex";
    /**
     * 广告sdk的so文件存放名
     */
    public static String ADVERT_RES_SO = "jni";
    /**
     * 默认解包路径
     */
    public static String BASE_APK_OUTPUT_PATH =FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Tools","PackTemp");
    public static String SMALI = "smali";
    public static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    /**
     * 本地签名工具路径
     */
    public static String getJarsignerPath() {
        if (isWindows()) {
            return FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "jre", "bin", "jarsigner.exe");
        }
        // Mac/Linux 下优先查找本地工具目录，如果没有则假定在 PATH 中
        String localPath = FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "jarsigner");
        if (new File(localPath).exists()) {
            return localPath;
        }
        return "jarsigner";
    }

    /**
     * 本地签名工具路径
     */
    public static String getZipAlignPath() {
        String ext = isWindows() ? ".exe" : "";
        String macToolsPath = FileUtil.getFilePath(getBaseLocalPath(), "Data", "MacTools", "zipalign" + ext);
        if (new File(macToolsPath).exists()) {
            return macToolsPath;
        }
        String buildToolsPath = FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "lib", "build-tools", "zipalign" + ext);
        if (new File(buildToolsPath).exists()) {
            return buildToolsPath;
        }
        return FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "zipalign" + ext);
    }

    public static String getAapt2Path() {
        String ext = isWindows() ? ".exe" : "";
        String macToolsPath = FileUtil.getFilePath(getBaseLocalPath(), "Data", "MacTools", "aapt2" + ext);
        if (new File(macToolsPath).exists()) {
            return macToolsPath;
        }
        String local = FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "lib", "build-tools", "aapt2" + ext);
        if (new File(local).exists()) {
            return local;
        }
        String localFallback = FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "aapt2" + ext);
        if (new File(localFallback).exists()) {
            return localFallback;
        }
        String fromSdk = findAapt2FromAndroidSdk();
        if (fromSdk != null) {
            return fromSdk;
        }
        return "aapt2" + ext;
    }

    private static String findAapt2FromAndroidSdk() {
        String ext = isWindows() ? ".exe" : "";
        String[] envKeys = new String[]{"ANDROID_SDK_ROOT", "ANDROID_HOME", "ANDROID_SDK_HOME"};
        for (String k : envKeys) {
            String sdkRoot = System.getenv(k);
            if (sdkRoot == null || sdkRoot.trim().isEmpty()) {
                continue;
            }
            File buildToolsDir = new File(sdkRoot, "build-tools");
            String found = pickNewestBuildToolBinary(buildToolsDir, "aapt2" + ext);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static String pickNewestBuildToolBinary(File buildToolsDir, String binaryName) {
        if (buildToolsDir == null || !buildToolsDir.isDirectory()) {
            return null;
        }
        File[] versions = buildToolsDir.listFiles(File::isDirectory);
        if (versions == null || versions.length == 0) {
            return null;
        }
        File best = null;
        for (File v : versions) {
            File candidate = new File(v, binaryName);
            if (!candidate.isFile()) {
                continue;
            }
            if (best == null || v.getName().compareTo(best.getParentFile().getName()) > 0) {
                best = candidate;
            }
        }
        return best == null ? null : best.getAbsolutePath();
    }

    public static String getApkSignerPath() {
        String ext = isWindows() ? ".bat" : "";
        String macToolsPath = FileUtil.getFilePath(getBaseLocalPath(), "Data", "MacTools", "apksigner" + ext);
        if (new File(macToolsPath).exists()) {
            return macToolsPath;
        }
        return FileUtil.getFilePath(getBaseLocalPath(), "Data", "Tools", "lib", "build-tools", "apksigner" + ext);
    }


    /**
     * 本地微端存放地址
     */
    public static String LOCAL_WEIDUAN_PATH=FileUtil.getFilePath(getBaseLocalPath(),"Data" , "WeiDuan");
    /**
     * 本地存放包路径
     */
    public static String LOCAL_PACK_PATH=FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Packages");
    /**
     * 本地存放包路径(当天文件夹)
     */
    public static String getDefaultApkOutputPath(){
        SimpleDateFormat df1 = new SimpleDateFormat("yyyyMMdd");
        Long nowLong = Long.valueOf(System.currentTimeMillis());

        String dirData = df1.format(nowLong);
        return FileUtil.getFilePath(LOCAL_PACK_PATH, dirData);
    }
    /**
     * 获取当前渠道资源路径
     *
     * @return
     */
    public static String getLocalChannelPlatformResPath() {
        if (PackControlVO.getInstance().getPlatformResPath() != null && !PackControlVO.getInstance().getPlatformResPath().equals("")) {
            return PackControlVO.getInstance().getPlatformResPath();
        }
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , LocalSubjectConfig.getInstance().sdkChannelDirName);
    }

    /**
     * 获取当前渠道资源路径
     *
     * @return
     */
    public static String getLocalChannelPlatformDirPath() {
        return FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName());
    }

    /**
     * 获取当前广告资源路径
     *
     * @return
     */
    public static String getLocalChannelAdvertResPath() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "AdvertResource");
    }

    public static String getLocalModulesResPath() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "ResModule");
    }
    /**
     * 获取当前打包工具的融合资源路径
     */
//    public static String getLocalResPathCommonSdk=FileUtil.getFilePath(getBaseLocalPath(),"Data" , "BaseResource","sdk");
    public static String getLocalResPathCommonSdk=FileUtil.getFilePath(getBaseLocalPath(),"Data" , "BaseResource");

    /**
     * 基础资源库
     */
    public static String getBaseResPath= FileUtil.getFilePath(getBaseLocalPath(),"Data" , "BaseResource");

    /**
     * 获取当前打包工具的framework路径
     */
    public static String getLocalResPathFramework() {
        String macToolsFramework = FileUtil.getFilePath(getBaseLocalPath(), "Data", "MacTools", "framework");
        if (new File(macToolsFramework).exists()) {
            return macToolsFramework;
        }
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Tools","framework");
    }

    /**
     * 获取当前打包工具的资源路径
     */
    public static String getLocalResPath(String name) {
        return System.getProperty("user.dir") + File.separator + name;
    }
    public static String getLocalDataDirPath() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" );
    }
    public static String getLocalToolsDirPath() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Tools");
    }
    public static String getLocalAndroidBuildToolPath() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Tools","lib","build-tools");
    }
    /**
     * 默认签名路径
     *
     * @return
     */
    public static String getLocalKeystorePath() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Tools","Keys");
    }
    public static String getLocalKeystoreAlias() {
        return "gowan_alias";
    }
    public static String getLocalKeystorePassword() {
        return "zjwl8888";
    }
    /**
     * 获取icon闪屏默认路径
     *
     * @return
     */
    public static String getLocalPackageInfoPath=FileUtil.getFilePath(getBaseLocalPath(), "Data","Images");


    /**
     * 获取保存配置路径
     */
    public static String getLocalResPathPackageConfig() {
        return FileUtil.getFilePath(getBaseLocalPath(),"Data" , "Config");
    }


}
