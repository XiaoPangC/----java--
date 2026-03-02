package com.zjwl.packagetool.module.apktool;

import java.io.File;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.apktool
 * @description:
 * @data: 2020-08-18
 **/
public interface IApkTool {
    void apkDecode(File apk, File decompileDir);
    void apkBuild(File decompileDir);
}
