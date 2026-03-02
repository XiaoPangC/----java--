package com.zjwl.packagetool.module.rjava;

import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.module.rjava.impl.RJavaImpl;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Create by f on 2020-08-10
 * Use for 将R.id的16进制转成用反射找资源的方式
 */
public class RJavaApi {
    private static volatile RJavaApi api;
    private RJavaImpl impl = null;

    public static RJavaApi getInstance() {
        if (api == null) {
            synchronized (RJavaApi.class) {
                api = new RJavaApi();
                RJavaImpl ml = new RJavaImpl();
                if ((ml instanceof IRJava)) {
                    api.impl = ml;
                }
            }
        }
        return api;
    }

    public void changeJavaCode(String path) {
        if (impl != null) {
            impl.changeJavaCode(path);
        }
    }

    /**
     * 构建打包工具使用的R文件
     * 参数：R文件夹
     * 参数2：R（基本写死）
     */
    public void buildR(String path, String fileName) {
        if (impl != null) {
            impl.buildR(path, fileName);
        }
    }

    /**
     * 扩展方法自定义类名,一定要在smali里面
     * 将R文件的源码修改成，动态查找id的源码
     * @param filepath 每个smali路径
     */
    public void changeRPackNameForClassName(String filepath,String resPackageName) {
//        System.out.println("正在处理布局R文件"+filepath);
        if (filepath.contains("smali")) {
            String dirName[] = filepath.split(Pattern.quote(File.separator));
            boolean catchName = false;
            StringBuilder stringBuilder = new StringBuilder();

            for (String dir : dirName) {
                if (dir.contains("smali")) {
                    catchName = true;
                    continue;
                }
                if (dir.contains("R") && dir.contains(".smali")) {
                    catchName = false;
                    break; // Stop the loop when encountering the smali file
                }
                if (catchName) {
                    stringBuilder.append(dir).append("/");
                }
            }

            String packageName = stringBuilder.toString().replaceAll( "/$", ""); // Remove trailing dot
            String sdkResPackageName=packageName;
//                System.out.println(packageName);
            FLogger.d("调整R文件当前执行的路径："+filepath+" 当前分裂出来的包名："+packageName+" 资源包名："+ resPackageName.replaceAll("\\.", "/"));
            if (!TextUtil.isEmpty(resPackageName)){
                sdkResPackageName=resPackageName.replaceAll("\\.", "/");
            }
            if (filepath.contains("R.smali")){
                impl.changeRPackName(new File(filepath),packageName,packageName);
            }else{
                impl.changeRPackName(new File(filepath),sdkResPackageName,packageName);
            }

        }

    }

    //单元测试
//    public static void main(String[] args) {
//        RJavaApi.getInstance().changeRPackNameForClassName("E:\\company_androidstudio_workspace\\gowan\\qianxi_android_sdk\\library_platform_plugin\\xiao7\\build\\outputs\\apk\\release\\xiao7-release\\smali\\com\\shyl\\yxxls\\test\\R$animator.smali");
//
//    }
}
