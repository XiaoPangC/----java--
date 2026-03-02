package com.zjwl.packagetool.module.resource.module.fileparamschange;

import java.util.HashMap;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.fileparams
 * @description: 修改文件参数
 * @data: 2020-08-19
 **/
public interface IFileParamsChange {
    /**
     * 替换文件参数
     * @param path
     * @param decompilePath
     * @param stringMap
     */
    void ReplaceFilePrams(String path, String decompilePath, HashMap<String, String> stringMap);
    /**
     * 替换整个文件，默认将文件放在assets先
     * (天宇游文件替换,assets/json)
     */
    void ReplaceFiles();
}
