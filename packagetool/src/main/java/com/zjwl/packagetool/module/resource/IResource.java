package com.zjwl.packagetool.module.resource;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource
 * @description:
 * @data: 2020-08-20
 **/
public interface IResource {
    /**
     * 添加广告Sdk
     */
    void addAdvertRes(String advertName);
    /**
     * 添加渠道sdk资源
     */
    void addPlatromRes(String platformName) ;
    /**
     * 添加融合sdk资源
     */
    void addCommonSdkRes();
    /**
     * 复制Gowansdk资源
     */
    void addBaseGowanSDKRes();
}
