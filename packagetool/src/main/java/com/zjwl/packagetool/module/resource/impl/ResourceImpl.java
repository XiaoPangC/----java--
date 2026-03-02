package com.zjwl.packagetool.module.resource.impl;

import static com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer.SDK_CONFIG;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.model.QxConfig;
import com.zjwl.packagetool.model.SdkParams;
import com.zjwl.packagetool.module.resource.IResource;
import com.zjwl.packagetool.module.resource.constant.ResConstant;
import com.zjwl.packagetool.module.resource.impl.manager.Aapt2Manager;
import com.zjwl.packagetool.module.resource.impl.manager.ResourceManager;
import com.zjwl.packagetool.module.resource.module.assets.AssetsApi;
import com.zjwl.packagetool.module.resource.module.jarsmali.SmaliApi;
import com.zjwl.packagetool.module.resource.module.jarsmali.impl.SmaliImpl;
import com.zjwl.packagetool.module.resource.module.jni.JniSoApi;
import com.zjwl.packagetool.module.resource.module.manifest.ManifestApi;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.FolderSizeChecker;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.impl
 * @description: 实现类业务层
 * @data: 2020-08-20
 **/
public class ResourceImpl implements IResource {
    public String decompile_path;
    public PackControlVO entryModel;

    public ResourceImpl() {
        this.decompile_path = PackControlVO.getInstance().getDecompileApkPath();
        entryModel = PackControlVO.getInstance();
    }

    public void addModuleRes(String rootFileName,String moduleName) {
        //示例：C:\work_git\qx_package_tool\Data\Res_Module\Ads\Ald
        String moduleSdkPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalModulesResPath(), rootFileName,moduleName, PlatformServer.MODULE_RESOURCE_NAME);
//        addSmali(advertSdkPath);//C:\work_git\qx_package_tool\Data\Res_Module
//        addAssets(advertSdkPath);
//        addRes(advertSdkPath);
//        addJni(advertSdkPath);
//        //处理渠道manifest
//        addManifest(advertSdkPath, false);

//需要处理R文件，所以要排在资源添加完之后才能处理
        addSmali(moduleSdkPath);
        addAssets(moduleSdkPath);
        addRes(moduleSdkPath);
        addJni(moduleSdkPath);
        //处理渠道manifest
        addManifest(moduleSdkPath, false);
        //其他文件unknown
        addOtherFile(moduleSdkPath, "unknown");
        addOtherFile(moduleSdkPath, "kotlin");

        //R文件
        //先获取到Manifest的包名才好找原宿主的R文件
//        String sdkManifestPath = FileUtil.getFilePath(advertSdkPath, "AndroidManifest.xml");
//        if (!FileUtil.getFileExist(sdkManifestPath)) {
//            return;
//        }
//        String resPackageName = ManifestApi.getInstance().getResPackageName(sdkManifestPath);
//        SmaliApi.getInstance().addRSmali(resPackageName);
    }
    @Override
    public void addAdvertRes(String advertName) {
//        deleteOriginalPlatformSDK();
        String advertSdkPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelAdvertResPath(), advertName, "channelsdk");
        addSmali(advertSdkPath);
        addAssets(advertSdkPath);
        addRes(advertSdkPath);
        addJni(advertSdkPath);
        //处理渠道manifest
        addManifest(advertSdkPath, false);

        //TODO 新增一个改assets json的功能临时
        dealAssetsJsonConfig(advertName);
        //R文件
        //先获取到Manifest的包名才好找原宿主的R文件
        String sdkManifestPath = FileUtil.getFilePath(advertSdkPath, "AndroidManifest.xml");
        if (!FileUtil.getFileExist(sdkManifestPath)) {
            return;
        }
        String resPackageName = ManifestApi.getInstance().getResPackageName(sdkManifestPath);
        SmaliApi.getInstance().addRSmali(resPackageName);
    }

    private void dealAssetsJsonConfig(String advertName) {
        String jsonAdvertName = "";
        switch (advertName) {
            case "GDT":
                jsonAdvertName = "gdt";
                break;
            case "TOUTIAO":
                jsonAdvertName = "toutiao";
                break;
        }
        //获取需要修改的assets里面的文件
//        String assetsPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "assets", "qxConfig.json");
//        String configStr = FileUtil.readInFile(assetsPath);
//        // 使用JSON对象 将JSON字符串反序列化为JavaBean
//        JSONObject data = JSON.parseObject(configStr);
//        if (data.containsKey("common_advert_data_conversion_channel_name")) {
//            data.put("common_advert_data_conversion_channel_name", jsonAdvertName);
//        }
//        FileUtil.writeInFile(assetsPath, data.toString());
    }

    @Override
    public void addPlatromRes(String platformName) {
        String platformSdkPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), platformName, "channelsdk");


        try {
            FileUtil.copyFile(FileUtil.getFilePath(decompile_path, "res", "values", "public.xml"), FileUtil.getFilePath(decompile_path, "public.xml"));
        } catch (IOException e) {
            e.printStackTrace();
        }

//需要处理R文件，所以要排在资源添加完之后才能处理
        addSmali(platformSdkPath);
        //防止单个smali出现65535问题
//        dealSmaliSize();
        addAssets(FileUtil.getFilePath(platformSdkPath));
        addRes(platformSdkPath);
        addJni(platformSdkPath);
        //处理渠道manifest
        addManifest(platformSdkPath, false);
        //其他文件unknown
        addOtherFile(platformSdkPath, "unknown");
        addOtherFile(platformSdkPath, "kotlin");
        //R文件
        //先获取到Manifest的包名才好找原宿主的R文件
        String sdkManifestPath = FileUtil.getFilePath(platformSdkPath, "AndroidManifest.xml");
        if (!FileUtil.getFileExist(sdkManifestPath)) {
            return;
        }


//        SmaliApi.getInstance().addRSmali(resPackageName);
        //部分入口activity，需要根据包名填入
        addEntryActivitySmali();
        //处理渠道需要继承自己的applicaion
        addChannelApplication();

        //最后生成aapt 因为要等manifest全部处理完先
//        aapt2ChangeIds();
    }
    public void mergeResAll(String decompile_path,String readyCopyDirPath) {
        String platformSdkPath = readyCopyDirPath;//FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), platformName, "channelsdk");

        try {
            FileUtil.copyFile(FileUtil.getFilePath(decompile_path, "res", "values", "public.xml"), FileUtil.getFilePath(decompile_path, "public.xml"));
        } catch (IOException e) {
            e.printStackTrace();
        }

//需要处理R文件，所以要排在资源添加完之后才能处理
        addSmali(platformSdkPath);
        //防止单个smali出现65535问题
//        dealSmaliSize();
        addAssets(FileUtil.getFilePath(platformSdkPath));
        addRes(platformSdkPath);
        // 复制 res / values 完成后
        LayoutIdFixer.applyFixes(FileUtil.getFilePath(decompile_path), FileUtil.getFilePath(FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), SDK_CONFIG), "layout-id-fixes.conf"));
// 如果没有配置文件，会使用默认规则：只修 columbus_splash_slogan_layout.xml 的 app_name

        addJni(platformSdkPath);
        //处理渠道manifest
        addManifest(platformSdkPath, false);
        //其他文件unknown
        addOtherFile(platformSdkPath, "unknown");
        addOtherFile(platformSdkPath, "kotlin");
        //R文件
        //先获取到Manifest的包名才好找原宿主的R文件
        String sdkManifestPath = FileUtil.getFilePath(platformSdkPath, "AndroidManifest.xml");
        if (!FileUtil.getFileExist(sdkManifestPath)) {
            return;
        }


//        SmaliApi.getInstance().addRSmali(resPackageName);
        //部分入口activity，需要根据包名填入
//        addEntryActivitySmali();
        //处理渠道需要继承自己的applicaion
        addChannelApplication();

        //最后生成aapt 因为要等manifest全部处理完先
//        aapt2ChangeIds();
    }
    private void dealSmaliSize() {
        File decompileDir = new File(decompile_path);
        int folderIndex = 1;
        for (File smaliFile : decompileDir.listFiles()) {
            if (smaliFile.getName().startsWith("smali")) {
                if (smaliFile.exists() && smaliFile.isDirectory()) {
                    try {
                        handleSmaliFolder(smaliFile, 57,++folderIndex);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else {
                    System.out.println("The provided path is not a valid directory.");
                }
            }
        }
    }

    private void handleSmaliFolder(File currentDir, int maxMB,int folderIndex) throws IOException {

//        File currentDir = new File(baseDir, "smali");

        while (currentDir.exists()) {
            if (FolderSizeChecker.isFolderSizeGreaterThan(currentDir, maxMB)) {
                System.out.println(currentDir.getName() + " folder size is greater than " + maxMB + "MB.");

                File[] smaliFiles = currentDir.listFiles();
                if (smaliFiles != null && smaliFiles.length > 0) {
                    for (File smaliFile : smaliFiles) {
                        if (!smaliFile.isDirectory()) {
                            //有可能smali里面第一个就是java文件
                            continue;
                        } else {
                            File nextDir = getNextSmaliDir(currentDir.getParentFile(), folderIndex);
                            while (FolderSizeChecker.isFolderSizeGreaterThan(nextDir, maxMB)) {
                                nextDir=getNextSmaliDir(currentDir.getParentFile(), ++folderIndex);
                            }
                            FileUtil.moveFolder(smaliFile, nextDir);
                            break;
                        }
                    }

                }
            } else {
                System.out.println(currentDir.getName() + " folder size is within limits.");
                break;
            }
        }
    }

    private File getNextSmaliDir(File baseDir, int folderIndex) {
        File nextDir;
        do {
            nextDir = new File(baseDir, "smali_classes" + folderIndex);
            if (!nextDir.exists()) {
                nextDir.mkdir();
            }
            folderIndex++;
        } while (FolderSizeChecker.isFolderSizeGreaterThan(nextDir, 70));

        return nextDir;
    }

    /**
     * TODO 先放融合再放渠道，然后问题是 放了渠道里面有融合就会代替掉
     * 一般用于顺带更新sdk
     */
    @Override
    public void addCommonSdkRes() {
        if (!LocalSubjectConfig.getInstance().needPackToolCommonSDK) {
            return;
        }
        String commonSdkPath = ConfigLocalConsts.getLocalResPathCommonSdk;
        if (!new File(commonSdkPath).exists()) {
            return;
        }
        PrintUtil.print("正在处理融合sdk资源");
        addSmali(commonSdkPath);
        addAssets(commonSdkPath);
        addRes(commonSdkPath);
        addJni(commonSdkPath);
        addManifest(commonSdkPath, true);

    }

    @Override
    public void addBaseGowanSDKRes() {
        String gowanSdkPath = ResConstant.GOWAN_SDK_RES_PATH;

        if (!new File(gowanSdkPath).exists()) {
            return;
        }
        addSmali(gowanSdkPath);
        addAssets(gowanSdkPath);
        addRes(gowanSdkPath);
        addJni(gowanSdkPath);
        addManifest(gowanSdkPath, true);

    }

    /**
     * 修改application的继承，暂时弃置，好像不用特意做这个了
     */
    private void addChannelApplication() {
        return;
//        //改为先找到游戏的继承类，再去继承接入渠道的application
//      //  String sdkApplicationSmaliFilePath = FileUtil.getSuffixFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), ".smali", PackControlVO.getInstance().getPlatformName(), "channelsdk", "smali", LocalSubjectConfig.getInstance().applicationName);
//        String sdkApplicationSmaliFilePath = FileUtil.getSuffixFilePath(PackControlVO.getInstance().getDecompileApkPath(), ".smali", "smali",LocalSubjectConfig.getInstance().applicationName);
//        String gameSmaliFilePath = FileUtil.getSuffixFilePath(PackControlVO.getInstance().getDecompileApkPath(), ".smali", "smali", ManifestManager.getInstance().elementApplication.attribute("name").getValue());
////        System.out.println("sdkApplicationSmaliFilePath:"+sdkApplicationSmaliFilePath);
////        System.out.println("gameSmaliFilePath:"+gameSmaliFilePath);
//        //如果主smali没有代码的话去其他文件夹搜 只能在主smali有这个application
////       if (!new File(gameSmaliFilePath).exists()){
////           File gameDecompileFile = new File(FileUtil.getFilePath(decompile_path));
////           for (File smaliFile : gameDecompileFile.listFiles()) {
////               if (smaliFile.getName().startsWith("smali_classes")) {
////                   gameSmaliFilePath= FileUtil.getSuffixFilePath(PackControlVO.getInstance().getDecompileApkPath(), ".smali", smaliFile.getName(), ManifestManager.getInstance().elementApplication.attribute("name").getValue());
////                   if (new File(gameSmaliFilePath).exists()){
////                       FLogger.d("最新继承类入口路径是"+gameSmaliFilePath);
////                    break;
////                   }
////               }
////           }
////       }
//        gameSmaliFilePath=findRealSmali(gameSmaliFilePath,ManifestManager.getInstance().elementApplication.attribute("name").getValue());
//        File commonAppFile = new File(gameSmaliFilePath);
//        File sdkAppFile = new File(sdkApplicationSmaliFilePath);
////        findSuperClass(gameSmaliFilePath, "android/app/Application");
//        boolean notReplace=false;
//        // 找到那个类，再继续往里面找
//        boolean notFount = true;
//        String currentClassName;
//        while (notFount) {
//            FLogger.d("游戏Application类是："+gameSmaliFilePath);
//            currentClassName = FileUtil.findSuperClass(gameSmaliFilePath, "android/app/Application");
//            FLogger.d("找到当前的Application类是："+currentClassName);
//            if (currentClassName.equals("android/app/Application")) {
//                notFount = false;
//                continue;
//            }
//            //有继承我们的目标类就不用改了
//            String objApplication = "";
//            if (LocalSubjectConfig.getInstance().applicationName.contains(".")) {
//                objApplication = LocalSubjectConfig.getInstance().applicationName.replace(".", "/");
//            }
//            if (currentClassName.contains(objApplication)) {
//                notReplace = true;
//                break;
//            }
//            //replaceAll是正则表达式，File.separator要转义
//            currentClassName = currentClassName.replaceAll("/", Matcher.quoteReplacement(File.separator));
//            //有可能继承的类不在同一个smali文件夹
//
//            gameSmaliFilePath = FileUtil.getSuffixFilePath(PackControlVO.getInstance().getDecompileApkPath(), ".smali", "smali", currentClassName);
//            gameSmaliFilePath=findRealSmali(gameSmaliFilePath,currentClassName);
//
//        }
//        if (commonAppFile.exists() && sdkAppFile.exists() && !notReplace) {
//            String fileContent = FileUtil.readInFile(gameSmaliFilePath);
//            String regex = "[^(]Landroid/app/Application;";
//            Pattern p = Pattern.compile(regex);
//            Matcher matcher = p.matcher(fileContent);
//            String applicationName = "";
//            if (LocalSubjectConfig.getInstance().applicationName.contains(".")) {
//                applicationName = LocalSubjectConfig.getInstance().applicationName.replace(".", "/");
//            }
//            System.out.println("需要换的application: "+applicationName);
//            System.out.println("需要换的gameSmaliFilePath: "+gameSmaliFilePath);
//
//            //防止同个类自己继承自己
//            if (!gameSmaliFilePath.replace("\\", "/").contains(applicationName)){
//                FileUtil.writeInFile(gameSmaliFilePath, matcher.replaceAll(" L" + applicationName + ";"));
//                System.out.println(matcher.replaceAll(" L"+applicationName+";"));
//            }
//
//        }
    }
private String findRealSmali(String gameSmaliFilePath,String currentApplicationName){
    if (!new File(gameSmaliFilePath).exists()){
        File gameDecompileFile = new File(FileUtil.getFilePath(decompile_path));
        for (File smaliFile : gameDecompileFile.listFiles()) {
            if (smaliFile.getName().startsWith("smali_classes")) {
                gameSmaliFilePath= FileUtil.getSuffixFilePath(PackControlVO.getInstance().getDecompileApkPath(), ".smali", smaliFile.getName(),currentApplicationName );
                if (new File(gameSmaliFilePath).exists()){
                    FLogger.d("最新继承类入口路径是"+gameSmaliFilePath);
                    break;
                }
            }
        }
    }
    return gameSmaliFilePath;
}
    /**
     * 目的：找到最顶层是官方api的类，从而不影响途中有继承过的类
     */
    public String findSuperClass(String classPath, String finalClassName) {
        FLogger.d(classPath);
        String fileContent = FileUtil.readInFile(classPath);
        FLogger.d(fileContent);
//        .super Lcom/fqwl/hycommonsdk/FQApplication;
        String regex = "(\\.super L)(.+)(;)";
        Pattern p = Pattern.compile(regex);
        Matcher matcher = p.matcher(fileContent);
        if (matcher.matches()) {// 关键是这一行代码 . 加上就好了 .
            FLogger.d("获取super类：" + matcher.group(2));
            if (matcher.group(2).contains(finalClassName)) {
                return finalClassName;
            } else {
                return matcher.group(2);
            }
        }
        return finalClassName;
    }

    /**
     * 添加入口smali文件如：wxentryactivty
     * 默认放在sdk资源与smali文件夹同级目录中
     */
    private void addEntryActivitySmali() {
        String path = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), "channelsdk");
        //1、先遍历出那些smali的文件，不是文件夹
        File sdkDir = new File(path);
        for (File file : sdkDir.listFiles()) {
            if (file.getName().endsWith(".smali")) {
                ResourceManager.configEntrySmali(file.getAbsolutePath(), PackControlVO.getInstance().getDecompileApkPath(), "{{$packNamePath}}", PackInfo.getInstance().getPackageName());
            }
        }
    }



    public void aapt2ChangeIds() {
        File smaliDir = new File(decompile_path);
        for (File smaliFile : smaliDir.listFiles()) {
            if (smaliFile.getName().startsWith("smali")) {
                //需要额外处理R文件的ID,要删除原先的public.xml不然会影响aapt2 compile命令的进行，会报错
                FileUtil.deleteFile(FileUtil.getFilePath(decompile_path, "res", "values", "public.xml"));
                try {
                    Aapt2Manager.changeRIds(FileUtil.getFilePath(decompile_path, "public.xml"), FileUtil.getFilePath(decompile_path, "publicsdk.xml"), smaliFile.getAbsolutePath(), decompile_path);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    /**
     * 复制smali
     *
     * @param sdkPath Sdk的路径
     */
    public void addSmali(String sdkPath) {
        // 移除严格的smali目录检查，交给SmaliOnlyMerger处理（支持smali_classesN等情况）
        // String sdkSmaliPath = FileUtil.getFilePath(sdkPath, "smali");
        
        // 增加对Jar/Libs的检查提示
        File libsDir = new File(sdkPath, "libs");
        File smaliDir = new File(sdkPath, "smali");
        // 简单检查：如果有libs但没有smali，提示用户
        if (libsDir.exists() && !smaliDir.exists()) {
             FLogger.d("【警告】检测到libs目录但没有smali目录。本工具仅合并smali代码，请确保jar包已转换为smali！SDK路径: " + sdkPath);
        }

//        //广告SDK只能在smali 否则不能被成功检测（头条）
//        if (PackControlVO.getInstance().getAdvertName() != null) {
//            String decompilePathSmali = FileUtil.getFilePath(decompile_path, "smali");
//            try {
//                PrintUtil.print("复制smali文件" + sdkSmaliPath + " 到：" + decompilePathSmali);
//                FileUtil.copyDir(sdkSmaliPath, decompilePathSmali);
//            } catch (IOException e) {
//                FLogger.d("准备复制渠道sdk的smali文件失败");
//                e.printStackTrace();
//            }
//        } else {
        //有其他smali_classes
        // File smaliDir = new File(sdkPath);
        //TODO 未完美处理，如果渠道SDK里面有自己的SDK，证明需要更新，暂时先替换到smali里面
        //TODO 目前删掉SDK文件目录先
        //好像用了深度路径替换之后，就不用去删sdk整个文件夹先了
//        for (File smaliFile : smaliDir.listFiles()) {
//            if (smaliFile.getName().startsWith("smali")) {
//
//                if (!TextUtil.isEmpty(LocalSubjectConfig.getInstance().sdkPackagePath)) {
//                    try {
//                        boolean result = FileUtil.containsSubDirectory(sdkSmaliPath, LocalSubjectConfig.getInstance().sdkPackagePath);
//                        if (result) {
//                            File gameSdkFile = new File(FileUtil.getFilePath(decompile_path, smaliFile.getName()), LocalSubjectConfig.getInstance().sdkPackagePath);
//                            FLogger.d("删除原SDK文件夹"+ LocalSubjectConfig.getInstance().sdkPackagePath);
//                            FileUtil.deleteDirectory(gameSdkFile.getAbsolutePath());
//                        } else {
////                    System.out.println("The folder does not contain the sub-directory "+LocalSubjectConfig.getInstance().sdkPackagePath);
//                        }
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }
//        }
//                for (File smaliFile : smaliDir.listFiles()) {
//            if (smaliFile.getName().startsWith("smali")) {
//
//                if (!TextUtil.isEmpty(LocalSubjectConfig.getInstance().sdkChannelCenterPath)) {
//                    try {
//                        boolean result = FileUtil.containsSubDirectory(sdkSmaliPath, LocalSubjectConfig.getInstance().sdkChannelCenterPath);
//                        if (result) {
////                     System.out.println("The folder contains the sub-directory "+LocalSubjectConfig.getInstance().sdkPackagePath);
//                            File gameSdkFile = new File(FileUtil.getFilePath(decompile_path, smaliFile.getName()), LocalSubjectConfig.getInstance().sdkChannelCenterPath);
//                            if (!gameSdkFile.exists()) {
//                                gameSdkFile.mkdirs();
//                            }
////                    System.out.println("FileUtil.copyDir "+new File(sdkSmaliPath,LocalSubjectConfig.getInstance().sdkPackagePath).getAbsolutePath()+" To: "+gameSdkFile.getAbsolutePath());
////                            FileUtil.copyDir(new File(sdkSmaliPath, LocalSubjectConfig.getInstance().sdkPackagePath).getAbsolutePath(), gameSdkFile.getAbsolutePath());
//                            FileUtil.deleteDirectory(gameSdkFile.getAbsolutePath());
//                        } else {
////                    System.out.println("The folder does not contain the sub-directory "+LocalSubjectConfig.getInstance().sdkPackagePath);
//                        }
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                    }
//                }
//            }
//        }

        System.out.println("正在复制smali文件 源文件夹："+sdkPath+" 目标文件夹："+decompile_path);

        try {
            SmaliOnlyMerger.merge(new File(sdkPath),new File(decompile_path));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

//        for (File smaliFile : smaliDir.listFiles()) {
//            if (smaliFile.getName().startsWith("smali_classes")) {
//                autoCopySmali(FileUtil.getFilePath(sdkPath, smaliFile.getName()));
//            }
//        }


    }

    /**
     * 自动+1合并smali
     *
     * @param sdkSmaliPath
     */
    private void autoCopySmali(String sdkSmaliPath) {
        //默认会放在smali_classes2起步
        int num = 1;
        File gameDecompileFile = new File(FileUtil.getFilePath(decompile_path));
        for (File smaliFile : gameDecompileFile.listFiles()) {
            if (smaliFile.getName().startsWith("smali_classes")) {
                char lastChar = smaliFile.getName().charAt(smaliFile.getName().length() - 1);
                int lastNumber = Character.getNumericValue(lastChar);
                if (num < lastNumber) {
                    num = lastNumber;
                }
            }
        }
        //sdk还是只能放在第一层，否则找不到application会有问题
        if (!TextUtil.isEmpty(LocalSubjectConfig.getInstance().sdkPackagePath)) {
            try {
                boolean result = FileUtil.containsSubDirectory(sdkSmaliPath, LocalSubjectConfig.getInstance().sdkPackagePath);
                if (result) {

                    File gameSdkSmali = new File(FileUtil.getFilePath(decompile_path, "smali"));
                    if (!gameSdkSmali.exists()) {
                        gameSdkSmali.mkdir();
                    }
                    SmaliApi.getInstance().addSmali(sdkSmaliPath, gameSdkSmali.getAbsolutePath());
                    return;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        File gameSdkSmali = new File(FileUtil.getFilePath(decompile_path, "smali_classes" + (num + 1)));
        if (!gameSdkSmali.exists()) {
            gameSdkSmali.mkdir();
        }
        PrintUtil.print("复制smali文件" + sdkSmaliPath + " 到：" + gameSdkSmali.getAbsolutePath());
        SmaliApi.getInstance().addSmali(sdkSmaliPath, gameSdkSmali.getAbsolutePath());


    }

    /**
     * 复制渠道assets
     */
    public void addAssets(String sdkPath) {
        String sdkAssetsPath = FileUtil.getFilePath(sdkPath, "assets");
        String decompilePathAssets = FileUtil.getFilePath(decompile_path, "assets");

        File sdkAssets = new File(sdkAssetsPath);
        if (sdkAssets.exists()) {
            try {
                FileUtil.copyDir(sdkAssetsPath, decompilePathAssets);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 复制渠道Unknown
     */
    public void addOtherFile(String sdkPath, String unknownFile) {
        String filePath = FileUtil.getFilePath(sdkPath, unknownFile);
        if (!FileUtil.getFileExist(filePath)) {
            return;
        }

        String decompileFilePath = FileUtil.getFilePath(decompile_path, unknownFile);

        File sdkAssets = new File(filePath);
        if (sdkAssets.exists()) {
            try {
                FileUtil.copyDir(filePath, decompileFilePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 添加res相关文件
     *
     * @param sdkPath 目标SDK资源路径
     */
    public void addRes(String sdkPath) {
        String sdkResPath = FileUtil.getFilePath(sdkPath, "res");
        //处理values里面的文件
        if (!FileUtil.getFileExist(FileUtil.getFilePath(sdkResPath))) {
            return;
        }
        PrintUtil.print("正在复制sdk资源文件");
        File gameRes = new File(FileUtil.getFilePath(decompile_path, "res"));
        try {
            //先复制除特殊文件夹values之外的资源
            ResourceManager.addResWithOutValues(sdkResPath, gameRes.getAbsolutePath(), FileUtil.getFilePath(sdkResPath, "values"));

            //开始处理values文件夹里面的内容 TODO 这里要包含values的分支资源
            //遍历RES里面的所有包含values的文件夹
            PrintUtil.print("正在复制values文件");
            ArrayList<File> sourceList = FileUtil.listAllDirectory(sdkResPath, "values");
            ArrayList<File> allValuesDirs = sourceList != null ? new ArrayList<>(sourceList) : new ArrayList<>();
            for (int i = 0; i < allValuesDirs.size(); i++) {
                ResourceManager.addResValueFile(FileUtil.getFilePath(sdkResPath, allValuesDirs.get(i).getName()), FileUtil.getFilePath(gameRes.getAbsolutePath(), allValuesDirs.get(i).getName()));
            }
        } catch (IOException e) {
            FLogger.d("复制Res文件失败");
            e.printStackTrace();
        }

    }

    public void addJni(String sdkPath) {
        String sdkJniPath = FileUtil.getFilePath(sdkPath, "lib");
        if (!FileUtil.getFileExist(sdkJniPath)) {
            return;
        }
        String soDir = FileUtil.getFilePath(sdkJniPath);
        JniSoApi.getInstance().dealJniSo(soDir, decompile_path);
        PrintUtil.print("渠道jni处理成功");

    }

    public void addManifest(String sdkPath, boolean replace) {
        String sdkManifestPath = FileUtil.getFilePath(sdkPath, "AndroidManifest.xml");
        if (!FileUtil.getFileExist(sdkManifestPath)) {
            return;
        }
        /**
         * Manifest复制合并
         */
        try {
            ManifestApi.getInstance().setManifestMergeStart(sdkManifestPath, decompile_path + File.separator + "AndroidManifest.xml", replace);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
