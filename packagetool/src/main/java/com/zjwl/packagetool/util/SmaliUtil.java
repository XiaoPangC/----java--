package com.zjwl.packagetool.util;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.util.regex.Matcher;

public class SmaliUtil {
    public static String findRealSmali(String findDirPath, String currentClassName) {
        if (currentClassName.endsWith(".smali")) {
            currentClassName = currentClassName.substring(0, currentClassName.length() - 6);
        }
        currentClassName = currentClassName.replaceAll("/", Matcher.quoteReplacement(File.separator));
        String realSmaliPath;
        //先找smali的
        realSmaliPath = FileUtil.getClassFilePath(findDirPath + File.separator + "smali", currentClassName) + ".smali";
        if (FileUtil.getFileExist(realSmaliPath)) {
            FLogger.d("找到所需类:" + realSmaliPath);
            //可能在smali2里面
            return realSmaliPath;
        }
        File findDir = new File(findDirPath);
        FLogger.d("SmaliUtil查找路径："+findDirPath);
        if (!findDir.exists() || !findDir.isDirectory()) {
            return "";
        }
        File[] files = findDir.listFiles();
        if (files == null) {
            return "";
        }
        for (File smaliFile : files) {
            if (smaliFile.getName().startsWith("smali_classes")) {
                String tempSmaliPath = FileUtil.getSuffixFilePath(findDirPath, ".smali", smaliFile.getName(), currentClassName);
                if (new File(tempSmaliPath).exists()) {
                    FLogger.d("找到所需类:" + tempSmaliPath);
                    return tempSmaliPath;
                }
            }
        }
        return "";
    }
}
