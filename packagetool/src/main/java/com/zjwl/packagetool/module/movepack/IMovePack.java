package com.zjwl.packagetool.module.movepack;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.movepack
 * @description:
 * @data: 2020-08-19
 **/
public interface IMovePack {
    /**
     * 转移最终的包到指定路径或者默认路径
     * 时间-包
     * @param oriFilePath 原包路径
     */
    void moveFinalPack(String oriFilePath);
}
