package com.zjwl.packagetool.module.resource.module.signer;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.signer
 * @description: 签名文件接口
 * @data: 2020-08-19
 **/
public interface ISigner {
    /**
     * 应用签名
     *
     * @param unSignedApkPath  未签名包的路径
     * @param signedApkPath    签名后路径
     * @param keyStoreFilePath 签名文件路径
     * @param aliasName        别名
     * @param storePass        密码
     */
    void signApk(String unSignedApkPath, String signedApkPath, String keyStoreFilePath, String aliasName, String storePass);
}
