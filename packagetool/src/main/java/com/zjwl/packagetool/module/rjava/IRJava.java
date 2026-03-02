package com.zjwl.packagetool.module.rjava;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.rjava
 * @description:
 * @data: 2020-08-21
 **/
public interface IRJava {
    /**
     * 将java文件内javaR代码改成反射引用
     * @param path
     */
    void changeJavaCode(String path);

    /**
     * 将已转成smali的R文件夹改成打包工具所用的R文件夹
     * @param path
     * @param fileName
     */
    void buildR(String path, String fileName);
}
