package com.zjwl.packagetool.module.resource.module.fileparamschange;

import com.zjwl.packagetool.module.resource.module.fileparamschange.impl.FileParamsChangeImpl;

import java.util.HashMap;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.module.fileparamschange
 * @description:
 * @data: 2020-08-20
 **/
public class FileParamsChangeApi {
    private static volatile FileParamsChangeApi api;
    private FileParamsChangeImpl impl = null;

    public static FileParamsChangeApi getInstance() {
        if (api == null) {
            synchronized (FileParamsChangeApi.class) {
                api = new FileParamsChangeApi();
                FileParamsChangeImpl mi = new FileParamsChangeImpl();
                if ((mi instanceof IFileParamsChange)) {
                    api.impl =  mi;
                }
            }
        }
        return api;
    }

    /**
     * 替换文件参数
     * @param path
     * @param decompilePath
     * @param stringMap
     */
    public void ReplaceFilePrams(String path, String decompilePath, HashMap<String, String> stringMap) {
        if (impl!=null){
            impl.ReplaceFilePrams(path,decompilePath,stringMap);
        }
    }
    /**
     * 替换整个文件，默认将文件放在assets先
     * (天宇游文件替换,assets/json)
     */
    public void ReplaceFiles() {
        if (impl!=null){
            impl.ReplaceFiles();
        }
    }
}
