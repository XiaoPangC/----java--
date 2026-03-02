package com.zjwl.packagetool.module.resource.module.fileparamschange.impl;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.module.resource.module.fileparamschange.IFileParamsChange;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer;
import com.zjwl.packagetool.constant.DecompileFileInfo;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.OptionsParserUtil;
import com.zjwl.packagetool.util.PropertiesUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Create by f on 2020-07-27
 * Use for 替换参数类
 */
public class FileParamsChangeImpl implements IFileParamsChange {
    public String REPLACE_FILE = "replaceFile.txt";

    /**
     * @param path          渠道文件夹路径
     * @param decompilePath 解包路径
     * @param stringMap     可空
     */
    @Override
    public void ReplaceFilePrams(String path, String decompilePath, HashMap<String, String> stringMap) {
        String basePlatformPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName());
        String configPath = FileUtil.getFilePath(basePlatformPath, PlatformServer.SDK_CONFIG);
        if (!FileUtil.getFileExist(configPath)) {
            String subConfigPath = FileUtil.getFilePath(basePlatformPath, "channelsdk", PlatformServer.SDK_CONFIG);
            if (FileUtil.getFileExist(subConfigPath)) {
                configPath = subConfigPath;
            }
        }
        String channelParamsFile=PropertiesUtil.loadConfig(configPath, PlatformServer.CHANNEL_PARAMS_FILE);///assets/TTGameSDKConfig.cfg
        if(TextUtil.isEmpty(channelParamsFile)){
            return;
        }
        if (channelParamsFile.contains("/")){
            channelParamsFile=channelParamsFile.replace("/",File.separator);
        }
        String replaceFilePath = FileUtil.getFilePath(decompilePath, channelParamsFile);
        FLogger.d("替换渠道文件参数" + replaceFilePath);
        if (!FileUtil.getFileExist(replaceFilePath)) {
            return;
        }
        HashMap<String, String> paramsMap = stringMap;
        if (paramsMap == null) {
            //从渠道配置中获取
//            String configPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), PlatformServer.SDK_CONFIG);
            paramsMap = getSdkParamsMap(PropertiesUtil.loadConfig(configPath, PlatformServer.REPLACE_PARAMS));
        }
        FLogger.d("替换参数" + paramsMap.toString());
//        List<String> paramsList = FileUtil.readParamsInFile(replaceFilePath);
//        FLogger.d("替换文件为" + paramsList.toString());
//        for (String param : paramsList) {
//            //获取参数文件路径
//            String paramPath = decompilePath + param;
            FileUtil.replaceManifestNeedReplaceNames(replaceFilePath, paramsMap, "${", "}");
//        }
    }

    /**
     * 替换参数文件，默认将文件放在assets先
     * (天宇游参数文件替换,assets/json)
     * 改成获取到渠道参数文件的去替换预先设置的预设位
     */
    @Override
    public void ReplaceFiles() {
//        //从渠道配置中获取
//        String configPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), PlatformServer.SDK_CONFIG);
//        String params = PropertiesUtil.loadConfig(configPath, PlatformServer.REPLACE_FILES);
//        if (params == null) {
//            return;
//        }
//        HashMap<String, String> paramsMap = new HashMap<>();
//        paramsMap = getSdkParamsMap(params);
//
//        FLogger.d("复制参数文件" + paramsMap.toString());
//        for (Map.Entry<String, String> entry : paramsMap.entrySet()) {
//            File file=new File(entry.getValue());
//            if (!file.exists()){
//                continue;
//            }
//            try {
//                FileUtil.copyFile(file.getAbsolutePath(), DecompileFileInfo.ASSETS+File.separator+file.getName());
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
        //从渠道配置中获取
        String basePlatformPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName());
        String configPath = FileUtil.getFilePath(basePlatformPath, PlatformServer.SDK_CONFIG);
        if (!FileUtil.getFileExist(configPath)) {
            String subConfigPath = FileUtil.getFilePath(basePlatformPath, "channelsdk", PlatformServer.SDK_CONFIG);
            if (FileUtil.getFileExist(subConfigPath)) {
                configPath = subConfigPath;
            }
        }
        String params = PropertiesUtil.loadConfig(configPath, PlatformServer.CHANNEL_PARAMS_FILE);
        if (params == null) {
            return;
        }
        HashMap<String, String> paramsMap = new HashMap<>();
        paramsMap = getSdkParamsMap(params);

        FLogger.d("复制参数文件" + paramsMap.toString());
        for (Map.Entry<String, String> entry : paramsMap.entrySet()) {
            File file=new File(entry.getValue());
            if (!file.exists()){
                continue;
            }
            try {
                FileUtil.copyFile(file.getAbsolutePath(), DecompileFileInfo.ASSETS+File.separator+file.getName());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 获取sdk参数的map 含参数名和值
     *
     * @param params
     * @return
     */
    private HashMap<String, String> getSdkParamsMap(String params) {
        if (params == null) {
            return null;
        }
//        PrintUtil.print("正在创建meta-data渠道参数");
        String[] keys = StringUtil.getStrings(params, ",");
        HashMap<String, String> paramsMap = new HashMap<String, String>();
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
        return paramsMap;


    }
}
