package com.zjwl.packagetool.module.resource.module.yml;

import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

//import brut.androlib.Androlib;
//import brut.androlib.AndrolibException;
import brut.androlib.apk.ApkInfo;
//import brut.androlib.meta.MetaInfo;
import brut.androlib.exceptions.AndrolibException;
import brut.directory.ExtFile;

/**
 * Create by Fsp on 2020-04-15
 * Use for 打包的的文件名
 */
public class ApkToolYmlApi {
    public String decompile_path;
    public String decompileManifestPath;
    //android的命名空间
    public String androidNS = "http://schemas.android.com/apk/res/android";
    public String decompilePackageName;
    private String apktoolYmlApkName;
    private static final ApkToolYmlApi apkToolYml = new ApkToolYmlApi();

    private ApkToolYmlApi() {

    }

    public static ApkToolYmlApi getInstance() {
        return apkToolYml;
    }

    public void init() {
        this.decompile_path = PackControlVO.getInstance().getDecompileApkPath();
        this.decompileManifestPath = PackControlVO.getInstance().getDecompileApkPath() + File.separator + "apktool.yml";

        //TODO yml的 assets过多会打不了包
//        TextUtil.modifyTextLineInFile(decompileManifestPath, "- assets/", "");
        //读取apktool.yml的信息
//        Androlib androlib = new Androlib();
//        ApkInfo apkInfo=new ApkInfo(new ExtFile(new File(PackControlVO.getInstance().getDecompileApkPath())));
//        FLogger.d("=========开始合并资源===========\n\n" );
        try {

            ApkInfo apkInfo;
            Path yml = Paths.get(this.decompile_path, "apktool.yml");
            if (!Files.exists(yml)) {
                throw new FileNotFoundException("apktool.yml 不存在: " + yml);
            }
            try (InputStream in = Files.newInputStream(yml)) {
                apkInfo = ApkInfo.load(in);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

//                ApkInfo apkInfo=ApkInfo.load(new FileInputStream(new File(this.decompile_path)));
            FLogger.d("ApkToolYmlApi.apkFileName:"+apkInfo.apkFileName );
            FLogger.d("ApkToolYmlApi.versionName:"+apkInfo.versionInfo.versionName );
            FLogger.d("ApkToolYmlApi.versionCode:"+apkInfo.versionInfo.versionCode );
            if (TextUtil.isEmpty(PackInfo.getInstance().getAppVersionName())){
                PackInfo.getInstance().setAppVersionName(apkInfo.versionInfo.versionName);
            }
            if (TextUtil.isEmpty(PackInfo.getInstance().getAppVersionCode())){
                PackInfo.getInstance().setAppVersionCode(apkInfo.versionInfo.versionCode);
            }
//            setApktoolYmlApkName(apkInfo.apkFileName);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        setApktoolYmlApkName(new File(this.decompile_path).getName()+  ".apk");

    }

    public String getApktoolYmlApkName() {
        return apktoolYmlApkName;
    }

    public void setApktoolYmlApkName(String apktoolYmlApkName) {
        this.apktoolYmlApkName = apktoolYmlApkName;
        FLogger.d("当前apktoolYmlApkName:" + apktoolYmlApkName);
    }
}
