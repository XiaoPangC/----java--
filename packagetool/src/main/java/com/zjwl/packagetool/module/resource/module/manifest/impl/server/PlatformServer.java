package com.zjwl.packagetool.module.resource.module.manifest.impl.server;

import com.zjwl.packagetool.constant.ConfigLocalConsts;

import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.module.manifest.impl.ManifestImpl;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.OptionsParserUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.PropertiesUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Element;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 渠道模块
 */
public class PlatformServer  {
    private static PlatformServer instance;
    //TODO 这里需要优化，需要额外做一个实体类包装
    //配置文件名
    final public static String SDK_CONFIG = "sdkconfig.properties";
    final public static String MODULE_RESOURCE_NAME = "Resource";

    //需要替换的参数
    final public static String REPLACE_PARAMS = "replace.params";
    //需要替换的文件
    final public static String REPLACE_FILES = "replace.files";
    //渠道参数文件
    final public static String CHANNEL_PARAMS_FILE = "channel.params.file.path";
    //指定使用渠道闪屏标识
//    final public static String SPLASH_ = "replace.params";
    //meta参数配置
    final static String SDK_META_PARAMS = "sdk.metadata.params";
    //需要替换的值
    final static String SDK_REPLACE_PARAMS = "sdk.replace.params";
    //需要替换的值
    final static String SDK_REPLACE_APPLICATION = "sdk.replace.application";
    //删除支付宝相关文件，以免影响提审(vivo)
    final static String SDK_DELETE_ALIPAY = "sdk.delete.alipay";
    //删除支付宝相关文件，以免影响提审(vivo)
    final static String ASSETS_PARAMS = "assets.params";
    final static String LRBRARY_ADD = "library.add";
    //系统兼容版本
    final static String TARGETSDKV="targetSdkVersion";
    final static String MINSDKV="minSdkVersion";
    ManifestManager manager;
    ManifestImpl impl;

    public String configPath;//配置路径
    public static Map<String,String> platformParams;

    private PlatformServer(ManifestImpl impl){
        this.impl=impl;
        manager=ManifestManager.getInstance();
    }
    public static PlatformServer getInstance(ManifestImpl impl) {
        if (instance == null) {
            instance = new PlatformServer(impl);
        }
        return instance;
    }
    public  void dealPlatformChannelManifest() {
        if (PackControlVO.getInstance().getPlatformName() == null) {
            return;
        }
        //渠道资源路径
//        FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName());
        //获取渠道配置
        String platformName = PackControlVO.getInstance().getPlatformName();
        String basePlatformPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), platformName);
        configPath = FileUtil.getFilePath(basePlatformPath, SDK_CONFIG);

        // 优先在根目录找，找不到则去 channelsdk 子目录找
        if (!FileUtil.getFileExist(configPath)) {
            String subConfigPath = FileUtil.getFilePath(basePlatformPath, "channelsdk", SDK_CONFIG);
            if (FileUtil.getFileExist(subConfigPath)) {
                configPath = subConfigPath;
            } else {
                // 既然用户说有些渠道没有这个文件，那就直接跳过，不再报错
                System.out.println("Info: " + SDK_CONFIG + " not found for channel " + platformName + ". Skipping manifest config.");
                return;
            }
        }

        //微端打包，自动把渠道参数填满
//        if (platformParams!=null){
//            platformParams=paramsMap;
//        }
//        dealManifestReplace(paramsMap);
        dealManifestMetaData(PropertiesUtil.loadConfig(configPath, REPLACE_PARAMS));
        manager.dealManifestReplaceApplicationPlatform(PropertiesUtil.loadConfig(configPath, SDK_REPLACE_APPLICATION),PropertiesUtil.loadConfig(configPath, "packageNameSurfix"));
        //自动改渠道包名
        manager.dealManifestReplaceApplicationPlatform(impl.decompilePackageName,PropertiesUtil.loadConfig(configPath, "packageNameSurfix"));
//        manager.dealManifestReplace(PropertiesUtil.loadConfig(configPath, SDK_REPLACE_PARAMS));
        setSysSDKVersion(PropertiesUtil.loadConfig(configPath, TARGETSDKV),PropertiesUtil.loadConfig(configPath, MINSDKV));

        setParamsInAssets(PropertiesUtil.loadConfig(configPath, ASSETS_PARAMS));
    }
    public  void dealModuleManifest(String rootFileName,String moduleName) {
        //渠道资源路径
//        FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName());
        //获取渠道配置
        configPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalModulesResPath(), rootFileName,moduleName, SDK_CONFIG);
        //微端打包，自动把渠道参数填满
//        if (platformParams!=null){
//            platformParams=paramsMap;
//        }
//        dealManifestReplace(paramsMap);
        dealManifestMetaData(PropertiesUtil.loadConfig(configPath, REPLACE_PARAMS));
        manager.dealManifestReplaceApplicationPlatform(PropertiesUtil.loadConfig(configPath, SDK_REPLACE_APPLICATION),PropertiesUtil.loadConfig(configPath, "packageNameSurfix"));
        //自动改渠道包名
        manager.dealManifestReplaceApplicationPlatform(impl.decompilePackageName,PropertiesUtil.loadConfig(configPath, "packageNameSurfix"));
//        manager.dealManifestReplace(PropertiesUtil.loadConfig(configPath, SDK_REPLACE_PARAMS));
        setParamsInAssets(PropertiesUtil.loadConfig(configPath, ASSETS_PARAMS));
    }
    /**
     * 设置系统兼容版本
     */
    private void setSysSDKVersion(String tarsdk,String minsdk) {
        //有重复先注释了
//        //默认
//        String defalutTarSdk="30";
//        String defalutMinSdk="21";
//        if (tarsdk!=null&&minsdk!=null){
//            defalutTarSdk=tarsdk;
//            defalutMinSdk=minsdk;
//        }else if (tarsdk!=null&&minsdk==null){
//            defalutTarSdk=tarsdk;
//        }else if (tarsdk==null&&minsdk!=null){
//            defalutMinSdk=minsdk;
//        }
//        Element element = manager.document.getRootElement().addElement("uses-sdk");
//        element.addAttribute("android:minSdkVersion", defalutMinSdk);
//        element.addAttribute("android:targetSdkVersion", defalutTarSdk);
//        //保存文件
//        manager.writeManifest();
    }

    /**
     * 修改部分渠道参数在assets上的配置
     */
    private void setParamsInAssets(String params) {
        if (params == null) {
            return;
        }
        String[] paramsConfigArray = StringUtil.getStrings(params, ",");
        for (String paramsConfig : paramsConfigArray) {
            String[] singleConfigs = StringUtil.getStrings(paramsConfig, ":");
            //获取到参数
            OptionsParserUtil optionsParserUtil = new OptionsParserUtil(PackControlVO.getInstance().getCurrentParams());
            String currentParam = optionsParserUtil.getValueInParams(PackControlVO.getInstance().getCurrentParams(), singleConfigs[2]);
            if (singleConfigs[0].contains(".properties")) {
                PropertiesUtil.setConfigValue(FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "assets", singleConfigs[0]), singleConfigs[1], currentParam);
            } else {
                //获取需要修改的assets里面的文件
                File paramFile = new File(FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "assets", singleConfigs[0]));
                if (singleConfigs[1].equals("null")) {
                    FileUtil.writeInFile(paramFile.getAbsolutePath(), currentParam);
                }
            }

        }

    }


    /**
     * 创建meta-data渠道参数
     *
     * @param params
     */
    private  void dealManifestMetaData(String params) {
        if (params == null) {
            return;
        }

        String[] keys = StringUtil.getStrings(params, ",");
        HashMap<String, String> paramsMap = new HashMap<String, String>();
        //如果已有参数覆盖
        if (platformParams==null) {
            if (PackControlVO.getInstance().getCurrentParamsMap() != null) {
                platformParams=new HashMap<>();
                platformParams .putAll(PackControlVO.getInstance().getCurrentParamsMap());
            } else {
                try {
                    //读取渠道参数
                    OptionsParserUtil optionsParser = new OptionsParserUtil(PackControlVO.getInstance().getCurrentParams());
                    String optionName;
                    boolean isParser = false;
                    while ((optionName = optionsParser.nextOption()) != null) {
                        for (String key : keys) {
                            if (key.equals(optionName)) {
                                isParser = true;
                                paramsMap.put(key, optionsParser.getRequiredValue(key));
                            }
                        }
                        if (!isParser) {
                            optionsParser.nextParamsOption();
                        }
                        isParser = false;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                FLogger.d("更新参数：" + paramsMap.toString());
                platformParams = paramsMap;
            }
        }
        PrintUtil.print("修改meta-data： "+platformParams.toString());
        FileUtil.replaceManifestNeedReplaceNames(impl.decompileManifestPath, (HashMap<String, String>) platformParams,"${","}");
        manager.readManifest();
//        setManifestMetas(paramsMap);

    }

//    private static void dealManifestReplace(String params) {
//        PrintUtil.print("正在替换渠道部分参数");
//        String[] keys = StringUtil.getStrings(params, ",");
//        Map<String, String> replaceMap = new HashMap<String, String>();
//        for (String key : keys) {
//            replaceMap.put(key, PackInfo.getInstance().getPackageName());
//        }
//        replaceManifestValues(replaceMap);
//
//        //如果是通过其他方式操作过manifest文件(如通过os模块)，则需要重新读取一次
//        cacheManifest();
//    }

    public List<Integer> getPackageId(int startIdInt, int endIdInt) {
        List<Integer> packageIdAll = new ArrayList<Integer>();
        if (endIdInt - startIdInt > 0) {
            packageIdAll.add(startIdInt);
            startIdInt = startIdInt + 1;
            packageIdAll.addAll(getPackageId(startIdInt, endIdInt));
        } else {
            packageIdAll.add(startIdInt);

        }
        return packageIdAll;
    }
}
