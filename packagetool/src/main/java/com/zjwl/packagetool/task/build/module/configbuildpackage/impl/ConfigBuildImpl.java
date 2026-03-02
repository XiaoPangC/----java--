package com.zjwl.packagetool.task.build.module.configbuildpackage.impl;

import com.zjwl.packagetool.Main;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.apktool.ApkToolApi;
import com.zjwl.packagetool.module.movepack.MovePackApi;
import com.zjwl.packagetool.module.resource.ResourceApi;
import com.zjwl.packagetool.module.resource.module.fileparamschange.FileParamsChangeApi;
import com.zjwl.packagetool.module.resource.module.manifest.ManifestApi;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer;
import com.zjwl.packagetool.module.resource.module.signer.SignerApi;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.module.tempconfig.ConfigApi;
import com.zjwl.packagetool.task.build.impl.manager.AddAdvertFileManager;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.OptionsParserUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.PropertiesUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

/**
 * 通过配置列表来依次打包
 */
public class ConfigBuildImpl {
    String decompileApk=ConfigLocalConsts.LOCAL_WEIDUAN_PATH+File.separator+"WeiDuan.apk";
    //默认解包路径名字WeiDuan
    String decompileApkPath=ConfigLocalConsts.LOCAL_WEIDUAN_PATH+File.separator+"WeiDuan";
    /**
     *
     * @param configPath 配置路径
     */
//    public void startTask(String configPath){
//        ArrayList<String> list = new ArrayList<>();
//        FileUtil.listAllFile(configPath, list);
//        for (String path:list){
//            excute(path);
//        }
//    }

    /**
     *
     * @param configPath 配置文件的路径
     */
//    private void excute(String configPath){
//        HashMap<String, String> paramsMap = PropertiesUtil.loadAllConfig(configPath);
//        FLogger.d("替换参数" + paramsMap.toString());
//        String configName=new File(configPath).getName();
//        String[] configNames= configName.split("\\.");
//        FLogger.d("配置渠道名：" + configNames[0]);
//        PackControlVO.getInstance().setPlatformName(configNames[0]);
//
//        if (!FileUtil.getFileExist(decompileApk)) {
//            PrintUtil.print("需要处理的文件" + PackControlVO.getInstance().getApkPath() + "不存在，请检查");
//            return;
//        }
//        ApkToolApi apkToolApi = ApkToolApi.getInstance();
//        //看解包存不存在
//        if (new File(decompileApkPath).exists()){
//            PackControlVO.getInstance().setDecompileApkPath(decompileApkPath);
//            PackControlVO.getInstance().setDecompile(true);
//        }else {
//            PackControlVO.getInstance().setApkPath(decompileApk);
//            PackControlVO.getInstance().setDecompileApkPath(decompileApkPath);
//            apkToolApi.apkDecode();
//        }
//
//        ApkToolYmlApi.getInstance().init();
//        ManifestManager.getInstance().platformParams=paramsMap;
//        PlatformServer.platformParams=paramsMap;
//        //如果不是渠道包，则资源都不用动
//        if (PackControlVO.getInstance().getPlatformName() != null) {
//            //删除文件
//            ManifestApi.getInstance().DeleteSensitiveFile();
//            //处理融合资源文件
//            ResourceApi.getInstance().addCommonSdkRes();
//            //处理渠道资源文件
//            ResourceApi.getInstance().addPlatromRes();
//
//            FileParamsChangeApi.getInstance().ReplaceFilePrams(PackControlVO.getInstance().getPlatformName(), PackControlVO.getInstance().getDecompileApkPath(), null);
//            FileParamsChangeApi.getInstance().ReplaceFiles();
//        }
//
//        //处理参数修改
//        ManifestApi.getInstance().configManifestParams();
//
//
//        //重打包
//        apkToolApi.apkBuild();
//        String unSignedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", ApkToolYmlApi.getInstance().getApktoolYmlApkName());
//        String signedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", "Signed" + ApkToolYmlApi.getInstance().getApktoolYmlApkName());
//
//        //签名
//        SignerApi.getInstance().signApk(unSignedApkPath, signedApkPath, PackInfo.getInstance().getKeyStorePath(), PackInfo.getInstance().getKeyStoreAliasName(), PackInfo.getInstance().getKeyStorePwd());
//
//        MovePackApi.getInstance().moveFinalPack(signedApkPath);
//
//        //运行完删除不同的解包目录
//        if (PackControlVO.getInstance().getAssignOutPutApkPath() != null) {
//            FileUtil.deleteDirectory(PackControlVO.getInstance().getAssignOutPutApkPath());
//        }
//
//        System.exit(0);
//    }

}
