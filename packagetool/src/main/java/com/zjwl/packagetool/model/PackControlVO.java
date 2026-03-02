package com.zjwl.packagetool.model;

import com.zjwl.packagetool.constant.ConfigLocalConsts;

import java.util.HashMap;
import java.util.Map;

/**
 * 對外model
 */
public class PackControlVO {
    private static PackControlVO model;

    public static PackControlVO getInstance() {
        if (model == null) {
            model = new PackControlVO();
        }
        return model;
    }
    private boolean debug=true ;

    private String[] currentParams;
    private Map<String,String> currentParamsMap;
    private String apkPath ;//包存放位置
    private String packageToolConfigPath ;//打包配置文件存放位置

    private String decompileApkPath= ConfigLocalConsts.BASE_APK_OUTPUT_PATH;//解包输出目录
    private String assignOutPutApkPath;//指定解包输出目录（避免同时打多个包的问题）

    private boolean IsDecompile=false;
    private String apkOutPutPath;//打包后存放位置
    private String outPutApkName;//打包後的名字
    //打包的渠道信息
    private String platformId="0";
    private String platformName;
    private String platformResPath;//渠道资源存放位置
    private String moduleAdsName;//广告资源模块-名字-兼容多个
    private String modulePayExtendName;//切支付模块-名字-兼容多个

    //广告渠道信息
    private String advertName;
    private String advertMinMoney;
    //广告参数（已与后台协商好，不随便改了）
    private String sdkParams;
    //渠道参数
    private String channelParams;
    //Gowan参数
    private String gowanParams;
    //包id
    private String packageId;
    //打包任务类型
    private int taskType=0;
    private String sdkSubjectPath;//SDK配置文件路径


    public boolean isDebug() {
        return debug;
    }

    public void setDebug(int debug) {
        if (debug==1){
            this.debug = true;
        }else {
            this.debug = false;
        }

    }

    public String getModulePayExtendName() {
        return modulePayExtendName;
    }

    public void setModulePayExtendName(String modulePayExtendName) {
        this.modulePayExtendName = modulePayExtendName;
    }

    public String getSdkSubjectPath() {
        return sdkSubjectPath;
    }

    public void setSdkSubjectPath(String sdkSubjectPath) {
        this.sdkSubjectPath = sdkSubjectPath;
    }

    public String getOutPutApkName() {
        return outPutApkName;
    }

    public void setOutPutApkName(String outPutApkName) {
        this.outPutApkName = outPutApkName;
    }

    public Map<String, String> getCurrentParamsMap() {
        return currentParamsMap;
    }

    public void setCurrentParamsMap(Map<String, String> currentParamsMap) {
        this.currentParamsMap = currentParamsMap;
    }

    public String[] getCurrentParams() {
        return currentParams;
    }

    public void setCurrentParams(String[] currentParams) {
        this.currentParams = currentParams;
    }

    public String getGowanParams() {
        return gowanParams;
    }

    public void setGowanParams(String gowanParams) {
        this.gowanParams = gowanParams;
    }

    public String getAdvertMinMoney() {
        return advertMinMoney;
    }

    public void setAdvertMinMoney(String advertMinMoney) {
        this.advertMinMoney = advertMinMoney;
    }

    public String getAdvertName() {
        return advertName;
    }

    public void setAdvertName(String advertName) {
        this.advertName = advertName;
    }

    public String getChannelParams() {
        return channelParams;
    }

    public void setChannelParams(String channelParams) {
        this.channelParams = channelParams;
    }

    public String getPlatformResPath() {
        return platformResPath;
    }

    public void setPlatformResPath(String platformResPath) {
        this.platformResPath = platformResPath;
    }

    public String getModuleAdsName() {
        return moduleAdsName;
    }

    public void setModuleAdsName(String moduleAdsName) {
        this.moduleAdsName = moduleAdsName;
    }

    public int getTaskType() {
        return taskType;
    }

    public void setTaskType(int taskType) {
        this.taskType = taskType;
    }



    public String getApkOutPutPath() {
        return apkOutPutPath;
    }

    public void setApkOutPutPath(String apkOutPutPath) {
        this.apkOutPutPath = apkOutPutPath;
    }



    public String getSdkParams() {
        return sdkParams;
    }

    public void setSdkParams(String sdkParams) {
        this.sdkParams = sdkParams;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    public String getPlatformId() {
        return platformId;
    }

    public void setPlatformId(String platformId) {
        this.platformId = platformId;
    }




    public String getApkPath() {
        return apkPath;
    }

    public void setApkPath(String apkPath) {
        this.apkPath = apkPath;
    }

    public String getAssignOutPutApkPath() {
        return assignOutPutApkPath;
    }

    public void setAssignOutPutApkPath(String assignOutPutApkPath) {
        this.assignOutPutApkPath = assignOutPutApkPath;
    }

    public String getDecompileApkPath() {
        return decompileApkPath;
    }

    public void setDecompileApkPath(String decompileApkPath) {
        this.decompileApkPath = decompileApkPath;
    }

    public boolean isDecompile() {
        return IsDecompile;
    }

    public void setDecompile(boolean decompile) {
        IsDecompile = decompile;
    }
}
