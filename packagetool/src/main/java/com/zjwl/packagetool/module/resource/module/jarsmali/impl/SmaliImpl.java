package com.zjwl.packagetool.module.resource.module.jarsmali.impl;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.impl.SmaliOnlyMerger;
import com.zjwl.packagetool.module.resource.impl.manager.Aapt2Manager;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer;
import com.zjwl.packagetool.module.rjava.RJavaApi;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.PropertiesUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

/**
 * Create by f on 2020-07-06
 * Use for 处理smali文件的api
 * 不仅复制过去，还要处理R文件，很多布局使用到当前包名路径的R需要改成动态查找
 */
public class SmaliImpl {
    String SMALI = "smali";

    /**
     * 添加smali
     *
     * @param originSmaliPath
     */
    public void addSmali(String originSmaliPath, String targetPath) {
        System.out.println("正在复制smali文件 源文件夹："+originSmaliPath+" 目标文件夹："+targetPath);

        try {
            ArrayList<String> fileList =new ArrayList<>();

//            FileUtil.copyDirForFileList(originSmaliPath,targetPath,fileList);

            SmaliOnlyMerger.merge(new File(originSmaliPath),new File(targetPath));

        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 处理R文件的smali，主要是那些自定义布局 ，R会在当前类生成
     * 在包上改
     */
    public void dealSmaliR(String targetFilePath,String resPackageName) {
        RJavaApi.getInstance().changeRPackNameForClassName(targetFilePath,resPackageName);
    }

    /**
     * 添加R文件的smali
     * @param sdkResPackageName 原资源包的包名
     */
    public void addRSmali(String sdkResPackageName) {
        File sdkRDir=null;
        FLogger.d("原资源包的包名："+sdkResPackageName);
        if (sdkResPackageName==null){
            return;
        }
        String sdkResFilePathSuffix=sdkResPackageName.replaceAll("\\.", Matcher.quoteReplacement(File.separator));
        File resDir=new File(ConfigLocalConsts.getLocalChannelPlatformResPath());
        for(File file:resDir.listFiles()){
            if (file.getName().contains("smali")){
                sdkRDir= new File(file.getName()+File.separator+sdkResFilePathSuffix);
                if (sdkRDir.exists()){
                    break;
                }
            }
        }
        //资源包的R路径文件夹不存在就退出
        if (sdkRDir==null||!sdkRDir.exists()){
            return;
        }
        //TODO 可能要删除BuildConfig文件
        for(File file:sdkRDir.listFiles()){
            if (file.getName().contains("R$")||file.getName().contains("R.smali")){
                if (file.getAbsolutePath().contains("android")){
                    //安卓库的R不处理
                    System.out.println("安卓库的R不处理："+file.getAbsolutePath());
                    continue;
                }
                FLogger.d("修改R文件执行的文件："+file.getPath());
                dealSmaliR(file.getAbsolutePath(),sdkResPackageName);
            }
        }
    }

}
