package com.zjwl.packagetool.module.resource.module.jarsmali;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.jarsmali
 * @description:
 * @data: 2020-08-19
 **/
public interface ISmali {
    /**
     * 添加smali
     * @param originSmaliPath
     */
    void addSmali(String originSmaliPath,String targetPath);
    /**
     * 添加R文件的smali
     */
    void addRSmali();
}
