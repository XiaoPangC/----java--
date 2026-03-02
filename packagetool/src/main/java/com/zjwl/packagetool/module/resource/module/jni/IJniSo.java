package com.zjwl.packagetool.module.resource.module.jni;

import java.io.IOException;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.jni
 * @description:
 * @data: 2020-08-19
 **/
public interface IJniSo {
    /**
     * 复制处理jni文件
     *
     * @param sdkJniPath 原jni文件目录
     * @param targetApkPath 目标解包目录
     */
    void dealJniSo(String sdkJniPath, String targetApkPath) throws IOException;
}
