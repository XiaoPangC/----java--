/**
 * Copyright (C), 2017-2020, 千禧游戏
 * FileName: JniSoImpl
 * Author: Administrator
 * Date: 2020-01-07 18:45
 * Description: 处理so文件的管理器
 * History:
 * <author> <time> <version> <desc>
 */
package com.zjwl.packagetool.module.resource.module.jni.impl;

import com.zjwl.packagetool.module.resource.module.jni.IJniSo;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * jni so库的复制逻辑处理层
 * 复制so文件,三重逻辑：
 * 1、渠道的lib比游戏的多，直接复制
 * 2、渠道的lib比游戏的有相交，先复制一个，再把另外的补全
 * 3、渠道的lib与游戏的lib 完全不相交，直接拿随便一个复制补全
 */
public class JniSoImpl implements IJniSo {
    /**
     * 复制处理jni文件
     *
     * @param sdkJniPath 原jni文件目录
     * @param targetApkPath 目标解包目录
     */
    @Override
    public void dealJniSo(String sdkJniPath, String targetApkPath) throws IOException {
        String gameLibPath = FileUtil.getFilePath(targetApkPath, "lib");
            //游戏没有就全复制
            if (!FileUtil.getFileExist(gameLibPath)) {
                FileUtil.copyDir(sdkJniPath, gameLibPath);
                return;
            }
            //sdk没有就跳过
            if (!FileUtil.getFileExist(sdkJniPath)) {
                return;
            }
            //获取到游戏有的Libs目录下文件
            List<String> gameLibs = new ArrayList<>();
            for (File file : new File(gameLibPath).listFiles()) {
                gameLibs.add(file.getName());
            }
            //获取到sdk有的Libs目录下文件
            List<String> sdkLibs = new ArrayList<>();
            for (File file : new File(sdkJniPath).listFiles()) {
                sdkLibs.add(file.getName());
            }
            sdkLibs.retainAll(gameLibs);

//            FLogger.d(sdkLibs.toString());
//            FLogger.d(gameLibs.toString());

            if (sdkLibs.size() == 0) {
                //sdk有但是没有和游戏相同的Lib，只能抽一个复制
                FLogger.d("sdk的lib跟游戏的lib完全不同");
                List<String> targetList = new ArrayList<String>();
                for (File file : new File(gameLibPath).listFiles()) {
                    targetList.add(file.getAbsolutePath());
                }
                if (new File(sdkJniPath).listFiles().length!=0){
                    for (String needCopyDir : targetList) {
                        FileUtil.copyDir((new File(sdkJniPath).listFiles()[0]).getAbsolutePath(), needCopyDir);
                    }
                }
            } else if (gameLibs.size() == sdkLibs.size()) {
                //与游戏数量一致
                FLogger.d("sdk的lib跟游戏的lib一致");
                copySo(sdkJniPath, gameLibPath);
            } else if (gameLibs.size() > sdkLibs.size()) {
                //抽取一个sdk的lib复制到游戏所有的lib中，保证都有，最保险
                FLogger.d("sdk的lib跟游戏的Lib不一致");
                //sdk没有部分游戏的lib
                List<String> targetList = new ArrayList<String>();
                for (File file : new File(gameLibPath).listFiles()) {
                    targetList.add(file.getAbsolutePath());
                }
//                FLogger.d(targetList.toString());
                for (String needCopyDir : targetList) {
                    FLogger.d(FileUtil.getFilePath(sdkJniPath, sdkLibs.get(0)));
                    FLogger.d(needCopyDir);
                    FileUtil.copyDir(FileUtil.getFilePath(sdkJniPath, sdkLibs.get(0)), needCopyDir);

                }
            }


//            if (new File(FileUtil.getFilePath(targetApkPath, "lib", "armeabi-v7a")).exists() && !new File(FileUtil.getFilePath(targetApkPath, "lib", "armeabi")).exists()) {
//                new File(FileUtil.getFilePath(targetApkPath, "lib", "armeabi")).mkdirs();
//                FileUtil.copyDir(FileUtil.getFilePath(targetApkPath, "lib", "armeabi-v7a"), FileUtil.getFilePath(targetApkPath, "lib", "armeabi"));
//            }
//
//            copySo(originJniPath, FileUtil.getFilePath(targetApkPath, "lib"));


    }

    /**
     * @param sourcePath 要复制的lib路径
     * @param targetPath 反编译目录的lib路径
     */
    private void copySo(String sourcePath, String targetPath) {
        //复制so文件
        try {
            if (!new File(sourcePath).exists()) {
//                PrintUtil.print("渠道sdk不存在lib,跳过...");
                return;
            }
            if (!new File(targetPath).exists()) {
//                PrintUtil.print("游戏不存在lib,全部复制...");
                FileUtil.copyDir(sourcePath, targetPath);
                return;
            }
            List<String> sourceList = new ArrayList<String>();
            List<String> targetList = new ArrayList<String>();

            //列出lib目录下的第一级目录 armeabi armeabi-v7a
            for (String filePath : new File(sourcePath).list()) {
                sourceList.add(filePath);
//                PrintUtil.print("lib目录下的第一级目录:" + filePath);
            }
            for (String filePath : new File(targetPath).list()) {
                targetList.add(filePath);
//                PrintUtil.print("解包目录下的lib:" + filePath);
            }
            //交集处理，已由上一步完成
            sourceList.retainAll(targetList);
            for (String needCopyDir : sourceList) {
                FileUtil.copyDir(sourcePath + File.separator + needCopyDir, targetPath + File.separator + needCopyDir);
            }
        } catch (Exception e) {
            CrashUtil.writelog(e, true);
        }
    }
}
