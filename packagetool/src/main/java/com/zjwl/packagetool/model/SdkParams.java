package com.zjwl.packagetool.model;

/**
 * Create by Fsp on 2020-05-08
 * Use for 主体SDK配置信息类
 */
public class SdkParams {
    private static SdkParams model;

    public static SdkParams getInstance() {
        if (model == null) {
            model = new SdkParams();
        }
        return model;
    }
    private String appId;
    private String appKey;
    private String gameId;
    private String gameName;
    private String packageId;
    private String specialChannelId;
    private String configPath;

    public String getConfigPath() {
        return configPath;
    }

    public void setConfigPath(String configPath) {
        this.configPath = configPath;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppKey() {
        return appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getSpecialChannelId() {
        return specialChannelId;
    }

    public void setSpecialChannelId(String specialChannelId) {
        this.specialChannelId = specialChannelId;
    }
}
