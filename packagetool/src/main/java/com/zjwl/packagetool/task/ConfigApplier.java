package com.zjwl.packagetool.task;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.model.SdkParams;
import com.zjwl.packagetool.task.build.IniConfigLoader;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ConfigApplier {

    public static Map<String, String> applyFromIni(String confPath) throws IOException {
        IniConfigLoader cfg = IniConfigLoader.load(confPath);
        System.out.println("DEBUG: Loaded INI from " + confPath);
        System.out.println("DEBUG: INI Keys: " + cfg.all().keySet());

        // === 基类参数（不可修改） ===
        if (cfg.all().containsKey("out")) {
            PackControlVO.getInstance().setAssignOutPutApkPath(
                cfg.require("out", "指定解包目录"));
        }
        if (cfg.all().containsKey("decompile_path")) {
            PackControlVO.getInstance().setDecompileApkPath(
                cfg.require("decompile_path", "解包目录"));
            PackControlVO.getInstance().setDecompile(true);
        }
        if (cfg.all().containsKey("in")) {
            PackControlVO.getInstance().setApkPath(
                cfg.require("in", "导入的包，必传"));
        }
        if (cfg.all().containsKey("sdk-subject-path")) {
            PackControlVO.getInstance().setSdkSubjectPath(
                cfg.require("sdk-subject-path", "不是必传，主体配置路径"));
        }
        if (cfg.all().containsKey("debug")) {
            PackControlVO.getInstance().setDebug(
                cfg.requireInt("debug", "是否开启debug查看日志模式"));
        }
        if (cfg.all().containsKey("out-apk-path")) {
            PackControlVO.getInstance().setApkOutPutPath(
                cfg.require("out-apk-path", "Output file dir"));
        }
        if (cfg.all().containsKey("out-apk-name")) {
            PackControlVO.getInstance().setOutPutApkName(
                cfg.require("out-apk-name", "輸出的文件名"));
        }

        // === App 信息 ===
        if (cfg.all().containsKey("package-name")) {
            PackInfo.getInstance().setPackageName(
                cfg.require("package-name", "Package name"));
        }
        if (cfg.all().containsKey("app-name")) {
            String appName = cfg.require("app-name", "手机桌面显示的应用名称");
//            if (appName.contains("-")) {
//                appName = appName.replace("-", " ");
//                FLogger.d("app-name自带“-”号，自动转成空格符输出，有疑问请在工具修改兼容");
//                FLogger.d("app-name：" + appName);
//            }
            PackInfo.getInstance().setAppName(appName);
        }
        if (cfg.all().containsKey("app-icon")) {
            PackInfo.getInstance().setAppIcon(
                cfg.require("app-icon", "手机桌面显示的icon名字"));
        }
        if (cfg.all().containsKey("app-icon-conner")) {
            PackInfo.getInstance().setAppIconConner(
                cfg.require("app-icon-conner", "icon角标"));
        }
        if (cfg.all().containsKey("app-splash")) {
            PackInfo.getInstance().setAppSplash(
                cfg.require("app-splash", "闪屏"));
        }
        if (cfg.all().containsKey("app-version-code")) {
            PackInfo.getInstance().setAppVersionCode(
                cfg.require("app-version-code", "应用版本号"));
        }
        if (cfg.all().containsKey("app-version-name")) {
            PackInfo.getInstance().setAppVersionName(
                cfg.require("app-version-name", "应用版本名"));
        }
        if (cfg.all().containsKey("target-sdk")) {
            PackInfo.getInstance().setTargetSdkVersion(
                cfg.require("target-sdk", "系统兼容最高版本sdk"));
        }
        if (cfg.all().containsKey("min-sdk")) {
            PackInfo.getInstance().setMinSdkVersion(
                cfg.require("min-sdk", "系统兼容最低版本sdk"));
        }

        // === 密钥配置 ===
        if (cfg.all().containsKey("ks-path")) {
            PackInfo.getInstance().setKeyStorePath(
                cfg.require("ks-path", "KeyStore file"));
        }
        if (cfg.all().containsKey("ks-key-alias")) {
            PackInfo.getInstance().setKeyStoreAliasName(
                cfg.require("ks-key-alias", "KeyStore key alias"));
        }
        if (cfg.all().containsKey("ks-pass")) {
            PackInfo.getInstance().setKeyStorePwd(
                cfg.require("ks-pass", "KeyStore password"));
        }

        // === 打包类型参数 ===
        if (cfg.all().containsKey("task")) {
            PackControlVO.getInstance().setTaskType(
                cfg.requireInt("task", "打包任务类型"));
        }

        // === 渠道参数 ===
        if (cfg.all().containsKey("platform-id")) {
            PackControlVO.getInstance().setPlatformId(
                cfg.require("platform-id", "Platform id"));
        }
        if (cfg.all().containsKey("platform-name")) {
            PackControlVO.getInstance().setPlatformName(
                cfg.require("platform-name", "渠道名"));
        }
        if (cfg.all().containsKey("platform-res-path")) {
            PackControlVO.getInstance().setPlatformResPath(
                cfg.require("platform-res-path", "渠道资源库存放路径"));
        }
        //打包资源模块
        if (cfg.all().containsKey("module-ads")) {
            PackControlVO.getInstance().setModuleAdsName(
                    cfg.require("module-ads", "打包资源模块广告-传文件夹名"));
        }
        if (cfg.all().containsKey("module-payextend")) {
            PackControlVO.getInstance().setModulePayExtendName(
                    cfg.require("module-payextend", "打包资源模块切支付-传文件夹名"));
        }
        // === 媒体参数 ===
        if (cfg.all().containsKey("advert-name")) {
            PackControlVO.getInstance().setAdvertName(
                cfg.require("advert-name", "广告sdk名"));
        }
        if (cfg.all().containsKey("advert-min")) {
            PackControlVO.getInstance().setAdvertMinMoney(
                cfg.require("advert-min", "广告最小上报金额"));
        }
        if (cfg.all().containsKey("sdkParams")) {
            PackControlVO.getInstance().setSdkParams(
                cfg.require("sdkParams", "广告参数"));
            PrintUtil.print("广告参数：" + PackControlVO.getInstance().getSdkParams());
        }
        if (cfg.all().containsKey("channelParams")) {
            PackControlVO.getInstance().setChannelParams(
                cfg.require("channelParams", "渠道参数"));
            PrintUtil.print("渠道参数：" + PackControlVO.getInstance().getChannelParams());
        }

        // === 主体参数 ===
        if (cfg.all().containsKey("sdk-pid")) {
            String packageId = cfg.require("sdk-pid", "Gowan packageId参数");
            SdkParams.getInstance().setPackageId(packageId);
            PackControlVO.getInstance().setPackageId(packageId);
            PrintUtil.print("包ID：" + PackControlVO.getInstance().getPackageId());
        }
        if (cfg.all().containsKey("sdk-appId")) {
            SdkParams.getInstance().setAppId(
                cfg.require("sdk-appId", "Gowan appid参数"));
        }
        if (cfg.all().containsKey("sdk-appKey")) {
            SdkParams.getInstance().setAppKey(
                cfg.require("sdk-appKey", "Gowan appKey 参数"));
        }
        if (cfg.all().containsKey("sdk-gameId")) {
            SdkParams.getInstance().setGameId(
                cfg.require("sdk-gameId", "Gowan gameId 参数"));
        }
        if (cfg.all().containsKey("sdk-gameName")) {
            SdkParams.getInstance().setGameName(
                cfg.require("sdk-gameName", "Gowan gameName参数"));
        }
        if (cfg.all().containsKey("sdk-packageId")) {
            String packageId = cfg.require("sdk-packageId", "Gowan packageId参数");
            SdkParams.getInstance().setPackageId(packageId);
            PackControlVO.getInstance().setPackageId(packageId);
        }
        if (cfg.all().containsKey("sdk-config")) {
            SdkParams.getInstance().setConfigPath(
                cfg.require("sdk-config", "sdk配置文件路径"));
        }
        if (cfg.all().containsKey("sign")) {
            boolean useV2 = cfg.requireInt("sign", "sdk签名版本v1 v2") == 2;
            PackInfo.getInstance().setUseV2Sign(useV2);
        }
        if (cfg.all().containsKey("need-sdk-privacy-activity")) {
            boolean need = cfg.requireBool01("need-sdk-privacy-activity", "是否需要SDK的隐私页面");
            PackInfo.getInstance().setNeedSDKPrivacyActivity(need);
        }
        if (cfg.all().containsKey("resizeable-activity")) {
            boolean enable = cfg.requireBool01("resizeable-activity", "是否允许应用分屏/多窗口（android:resizeableActivity）");
            PackInfo.getInstance().setResizeableActivity(enable);
        } else if (cfg.all().containsKey("resizeableActivity")) {
            boolean enable = cfg.requireBool01("resizeableActivity", "是否允许应用分屏/多窗口（android:resizeableActivity）");
            PackInfo.getInstance().setResizeableActivity(enable);
        }

        // === 其他主体自定义：全部透传到 LocalSubjectConfig ===
        Set<String> knownKeys = new HashSet<>(Arrays.asList(
                "out","decompile_path","in","sdk-subject-path","debug","out-apk-path","out-apk-name",
                "package-name","app-name","app-icon","app-icon-conner","app-splash","app-version-code",
                "app-version-name","target-sdk","min-sdk",
                "ks-path","ks-key-alias","ks-pass","task",
                "platform-id","platform-name","platform-res-path",
                "advert-name","advert-min","sdkParams","channelParams",
                "sdk-pid","sdk-appId","sdk-appKey","sdk-gameId","sdk-gameName","sdk-packageId",
                "sdk-config","sign","need-sdk-privacy-activity",
                "resizeable-activity","resizeableActivity"
        ));

        for (Map.Entry<String, String> e : cfg.all().entrySet()) {
            String key = e.getKey();
            if (!knownKeys.contains(key)) {
                // 等价于你原来的：
                // LocalSubjectConfig.getInstance().setManifestMetaData(optionName, optionsParser.getRequiredValue("值"));
                LocalSubjectConfig.getInstance().setManifestMetaData(key, e.getValue());
            }
        }
        return cfg.all();
    }
}
