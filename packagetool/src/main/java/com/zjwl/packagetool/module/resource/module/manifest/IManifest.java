package com.zjwl.packagetool.module.resource.module.manifest;

import java.util.Map;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.manifest
 * @description:
 * @data: 2020-08-20
 **/
public interface IManifest {
    /**
     * 给manifest添加meta值
     * @param stringMap
     */
    void setManifestMetas(Map<String, String> stringMap);

    /**
     * 开始合并manifest
     * @param originManifestPath
     * @param targetManifestPath
     */
    void setManifestMergeStart(String originManifestPath, String targetManifestPath,boolean replace);

    /**
     * 配置manifest参数
     */
    void configManifestParams();

    /**
     * 删除敏感配置，如支付宝，部分渠道提审会不过
     */
    void deleteSensitiveFile();
}
