package com.zjwl.packagetool.module.resource.module.jarsmali;

import com.zjwl.packagetool.module.resource.module.jarsmali.impl.SmaliImpl;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.module.jarsmali
 * @description:
 * @data: 2020-08-20
 **/
public class SmaliApi {
    private static volatile SmaliApi api;
    private SmaliImpl impl = null;

    public static SmaliApi getInstance() {
        if (api == null) {
            synchronized (SmaliApi.class) {
                api = new SmaliApi();
                SmaliImpl ml = new SmaliImpl();
                api.impl =  ml;

            }
        }
        return api;
    }
    /**
     * 添加smali
     * @param originSmaliPath
     */
    public void addSmali(String originSmaliPath,String targetPath){
        if (impl != null) {
            impl.addSmali(originSmaliPath,targetPath);
        }
    }
    /**
     * 添加R文件的smali
     */
    public void addRSmali(String sdkResPackageName){
        if (impl != null) {
            impl.addRSmali(sdkResPackageName);
        }
    }


}
