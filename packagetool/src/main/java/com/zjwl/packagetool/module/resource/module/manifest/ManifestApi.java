package com.zjwl.packagetool.module.resource.module.manifest;

import com.zjwl.packagetool.module.resource.module.manifest.impl.ManifestImpl;

import java.util.Map;

/**
 * manifest的api提供层
 */
public class ManifestApi {


    private static volatile ManifestApi manifestApi;
    private ManifestImpl manifestImpl = null;

    public static ManifestApi getInstance() {
        if (manifestApi == null) {
            synchronized (ManifestApi.class) {
                manifestApi = new ManifestApi();
                ManifestImpl mi = new ManifestImpl();
                if ((mi instanceof IManifest)) {
                    manifestApi.manifestImpl = mi;
                    manifestApi.manifestImpl.initManifest();
                }
            }
        }
        return manifestApi;
    }

    /**
     * 获取资源包里面清单的包名
     * 修改R文件用
     *
     * @return
     */
    public String getResPackageName(String path) {
        if (manifestImpl != null) {
            return manifestImpl.getResPackageName(path);
        }
        return "";
    }

    /**
     * 删除敏感文件
     */
    public void DeleteSensitiveFile() {
        if (manifestImpl != null) {
            manifestImpl.deleteSensitiveFile();
        }
    }


    /**
     * 配置参数
     */
    public void configManifestParams() {
        if (manifestImpl != null) {
            manifestImpl.configManifestParams();
        }
    }

    /**
     * 合并manifest
     *
     * @param originManifestPath
     * @param targetManifestPath
     */
    public void setManifestMergeStart(String originManifestPath, String targetManifestPath, boolean replace) {
        if (manifestImpl != null) {
            manifestImpl.setManifestMergeStart(originManifestPath, targetManifestPath, replace);
        }
    }

    /**
     * 删除原有的对应的meta键值对， 直接新加
     *
     * @param stringMap
     */
    public void setManifestMetas(Map<String, String> stringMap) {
        if (manifestImpl != null) {
            manifestImpl.setManifestMetas(stringMap);
        }

    }


}
