package com.zjwl.packagetool.module.resource.module.jni;

import com.zjwl.packagetool.module.resource.module.jarsmali.ISmali;
import com.zjwl.packagetool.module.resource.module.jarsmali.impl.SmaliImpl;
import com.zjwl.packagetool.module.resource.module.jni.impl.JniSoImpl;

import java.io.IOException;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.module.jarsmali
 * @description:
 * @data: 2020-08-20
 **/
public class JniSoApi {
    private static volatile JniSoApi api;
    private JniSoImpl impl = null;

    public static JniSoApi getInstance() {
        if (api == null) {
            synchronized (JniSoApi.class) {
                api = new JniSoApi();
                JniSoImpl ml = new JniSoImpl();
                if ((ml instanceof IJniSo)) {
                    api.impl =  ml;
                }
            }
        }
        return api;
    }
    /**
     * 复制处理jni文件
     *
     * @param sdkJniDir 原jni文件夹目录
     * @param targetApkPath 目标解包目录
     */
    public void dealJniSo(String sdkJniDir, String targetApkPath){
        if (impl != null) {
            try {
                impl.dealJniSo(sdkJniDir,targetApkPath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
