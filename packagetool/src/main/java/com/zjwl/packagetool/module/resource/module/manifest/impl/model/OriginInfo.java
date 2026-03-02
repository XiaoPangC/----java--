package com.zjwl.packagetool.module.resource.module.manifest.impl.model;

/**
 * Create by f on 2020-07-10
 * Use for 记录原包内信息
 */
public class OriginInfo {
    final private static OriginInfo originInfo=new OriginInfo();
    private OriginInfo(){}
    public static OriginInfo getInstance(){
        return originInfo;
    }
    private String originPackageId;
    private String originGameName;

    public String getOriginGameName() {
        return originGameName;
    }

    public void setOriginGameName(String originGameName) {
        this.originGameName = originGameName;
    }

    public String getOriginPackageId() {
        return originPackageId;
    }

    public void setOriginPackageId(String originPackageId) {
        this.originPackageId = originPackageId;
    }
}
