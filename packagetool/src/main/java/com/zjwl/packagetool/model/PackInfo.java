package com.zjwl.packagetool.model;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.util.TextUtil;

/**
 * Create by f on 2020-05-14
 * Use for 包信息
 */
public class PackInfo {
    private static PackInfo model;

    public static PackInfo getInstance() {
        if (model == null) {
            model = new PackInfo();
        }
        return model;
    }
    //包体相关基础参数设置
    private String packageName;//包名
    private String appName;
    private String appIcon;
    private String appIconConner;
    private String appSplash;
    private String appVersionCode;
    private String appVersionName;
    private String targetSdkVersion="30";
    private String minSdkVersion="21";
    //签名keystore相关
    private String keyStorePath;//= ConfigLocalConsts.getLocalKeystorePath();
    private String keyStoreAliasName;//=ConfigLocalConsts.getLocalKeystoreAlias();
    private String keyStorePwd;//=ConfigLocalConsts.getLocalKeystorePassword();
    private boolean useV2Sign;
    private boolean needSDKPrivacyActivity;
    private Boolean resizeableActivity;

    public boolean isNeedSDKPrivacyActivity() {
        return needSDKPrivacyActivity;
    }

    public void setNeedSDKPrivacyActivity(boolean needSDKPrivacyActivity) {
        this.needSDKPrivacyActivity = needSDKPrivacyActivity;
    }

    public Boolean getResizeableActivity() {
        return resizeableActivity;
    }

    public void setResizeableActivity(Boolean resizeableActivity) {
        this.resizeableActivity = resizeableActivity;
    }
    public boolean isUseV2Sign() {
        return useV2Sign;
    }

    public void setUseV2Sign(boolean useV2Sign) {
        this.useV2Sign = useV2Sign;
    }

    public String getTargetSdkVersion() {
        return targetSdkVersion;
    }

    public void setTargetSdkVersion(String targetSdkVersion) {
        this.targetSdkVersion = targetSdkVersion;
    }

    public String getMinSdkVersion() {
        return minSdkVersion;
    }

    public void setMinSdkVersion(String minSdkVersion) {
        this.minSdkVersion = minSdkVersion;
    }

    public String getAppVersionCode() {
        return appVersionCode;
    }

    public void setAppVersionCode(String appVersionCode) {
        this.appVersionCode = appVersionCode;
    }

    public String getAppVersionName() {
        return appVersionName;
    }

    public void setAppVersionName(String appVersionName) {
        this.appVersionName = appVersionName;
    }

    public String getAppIconConner() {
        return appIconConner;
    }

    public void setAppIconConner(String appIconConner) {
        this.appIconConner = appIconConner;
    }

    public String getAppIcon() {
        return appIcon;
    }

    public void setAppIcon(String appIcon) {
        this.appIcon = appIcon;
    }

    public String getAppSplash() {
        return appSplash;
    }

    public void setAppSplash(String appSplash) {
        this.appSplash = appSplash;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }


    //TODO 设置不同的主题签名
    public String getKeyStorePath() {
        if (TextUtil.isEmpty(this.keyStorePath)){
            return LocalSubjectConfig.getInstance().keyStorePath;
        }
        return keyStorePath;

    }

    public void setKeyStorePath(String keyStorePath) {
        this.keyStorePath = keyStorePath;
    }

    public String getKeyStoreAliasName() {
        if (TextUtil.isEmpty(this.keyStorePath)){
            return LocalSubjectConfig.getInstance().keyStoreAliasName;
        }
        return keyStoreAliasName;
        //getLocalKeystoreAlias();
//        return keyStoreAliasName;
    }

    public void setKeyStoreAliasName(String keyStoreAliasName) {
        this.keyStoreAliasName = keyStoreAliasName;
    }

    public String getKeyStorePwd() {
        if (TextUtil.isEmpty(this.keyStorePwd)){
            return LocalSubjectConfig.getInstance().keyStorePassword;
        }
        return keyStorePwd;
    }

    public void setKeyStorePwd(String keyStorePwd) {
        this.keyStorePwd = keyStorePwd;
    }

}
