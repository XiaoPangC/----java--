package com.zjwl.packagetool.module.resource.module.assets;

import com.zjwl.packagetool.module.resource.module.assets.impl.AssetsImpl;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.module.assets
 * @description:
 * @data: 2020-08-20
 **/
public class AssetsApi {
    private static volatile AssetsApi api;
    private AssetsImpl impl = null;

    public static AssetsApi getInstance() {
        if (api == null) {
            synchronized (AssetsApi.class) {
                api = new AssetsApi();
            }
        }
        return api;
    }
    private AssetsApi(){
        impl=new AssetsImpl();
    }
    public void copyAssetsFile(String decompilePath,String sdkResPath) {
            impl.copyAssetsFile(decompilePath,sdkResPath);

    }
    public void addAssetsFileConfigValue(String fileName, String value)  {
            impl.copyAssetsFile(fileName,value);

    }
    public void copySDKConfigToAssets(String originFilePath,String decompilePath) {
        impl.copySDKConfigToAssets(originFilePath, decompilePath);
    }
}
