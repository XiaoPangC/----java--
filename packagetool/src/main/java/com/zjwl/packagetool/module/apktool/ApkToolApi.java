package com.zjwl.packagetool.module.apktool;

import com.zjwl.packagetool.module.apktool.impl.ApkToolImpl;
import com.zjwl.packagetool.model.PackControlVO;

import java.io.File;

/**
 * @version: V1.0
 * @author: 11
 * @className: ApkToolApi
 * @packageName: com.zjwl.packagetool.core.apktool
 * @description:
 * @data: 2020-08-18
 **/
public class ApkToolApi {
    final private static ApkToolApi apkToolApi=new ApkToolApi();
    public static ApkToolApi getInstance(){
        return apkToolApi;
    }
    private ApkToolApi(){}
    public void apkDecode(){
       ApkToolImpl apkToolImpl =new ApkToolImpl();
        //解包文件夹
        File decompileDir;
        if (PackControlVO.getInstance().getAssignOutPutApkPath()!=null){
            decompileDir=new File(PackControlVO.getInstance().getAssignOutPutApkPath());
            PackControlVO.getInstance().setDecompileApkPath(PackControlVO.getInstance().getAssignOutPutApkPath());
        }else{
            decompileDir=new File(PackControlVO.getInstance().getDecompileApkPath());
        }
       apkToolImpl.apkDecode(new File(PackControlVO.getInstance().getApkPath()),decompileDir);
    }
    public void apkBuild(){
        ApkToolImpl apkToolImpl =new ApkToolImpl();
        apkToolImpl.apkBuild(new File(PackControlVO.getInstance().getDecompileApkPath()));
    }
}
