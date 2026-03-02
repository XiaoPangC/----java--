package com.zjwl.packagetool.task;

import com.zjwl.packagetool.ITask;
import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.Main;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.model.SdkParams;
import com.zjwl.packagetool.module.resource.module.mergeicon.MergeIconApi;
import com.zjwl.packagetool.module.resource.module.mergeicon.impl.MergeIconImpl;
import com.zjwl.packagetool.module.rjava.RJavaApi;
import com.zjwl.packagetool.module.zip.ZipApi;
import com.zjwl.packagetool.task.build.BuildTaskApi;
import com.zjwl.packagetool.util.OptionsParserUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TimeTracker;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;


/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool
 * @description:任务详细
 * @data: 2020-08-21
 **/
public class TaskImpl implements ITask {
    @Override
    public void startPackageTask(String[] params) throws Exception {
        if (params.length == 0) {
            printUsage("help.txt");
        } else {

            OptionsParserUtil optionsParser = new OptionsParserUtil(params);
            PackControlVO entryModel = PackControlVO.getInstance();
            String optionName;
            Map<String ,String > configParamsMap=null;
            while ((optionName = optionsParser.nextOption()) != null) {
//               byte[] b= optionName.getBytes(ConfigLocalConsts.LOCAL_CHARSET);
//                optionName=new String(b);
//                optionOriginalForm = optionsParser.getOptionOriginalForm();
                if ("help".equals(optionName) || "h".equals(optionName)) {
                    printUsage("help.txt");
                    return;
                }

                if ("conf_file_path".equals(optionName)) {
                    String confPath=optionsParser.getRequiredValue("打包配置文件存放位置");
                     configParamsMap=ConfigApplier.applyFromIni(confPath);

                    // 如果配置文件里没配 platform-name，尝试用文件名（去掉后缀）兜底
                    if (PackControlVO.getInstance().getPlatformName() == null || PackControlVO.getInstance().getPlatformName().isEmpty()) {
                        File confFile = new File(confPath);
                        String name = confFile.getName();
                        int dot = name.lastIndexOf('.');
                        if (dot > 0) name = name.substring(0, dot);
                        PackControlVO.getInstance().setPlatformName(name);
                        System.out.println("Auto-detected platform-name from filename: " + name);
                    }
                }

                /** 打包基类参数，不可修改 **/
//                if ("out".equals(optionName)) {
//                    //指定解包目录
//                    PackControlVO.getInstance().setAssignOutPutApkPath(optionsParser.getRequiredValue("指定解包目录"));
//                } else if ("decompile_path".equals(optionName)) {
//                    PackControlVO.getInstance().setDecompileApkPath(optionsParser.getRequiredValue("解包目录"));
//                    PackControlVO.getInstance().setDecompile(true);
//                } else if ("in".equals(optionName)) {
//                    PackControlVO.getInstance().setApkPath(optionsParser.getRequiredValue("导入的包，必传"));
//                } else if ("sdk-subject-path".equals(optionName)) {
//                    PackControlVO.getInstance().setSdkSubjectPath(optionsParser.getRequiredValue("不是必传，主体配置路径"));
//                }
//                else if ("debug".equals(optionName)) {
//                    PackControlVO.getInstance().setDebug(optionsParser.getRequiredIntValue("是否开启debug查看日志模式"));
//                } else if ("out-apk-path".equals(optionName)) {
//                    PackControlVO.getInstance().setApkOutPutPath(optionsParser.getRequiredValue("Output file dir"));
//                } else if ("out-apk-name".equals(optionName)) {
//                    PackControlVO.getInstance().setOutPutApkName(optionsParser.getRequiredValue("輸出的文件名"));
//                } else if ("package-name".equals(optionName)) {
//                    PackInfo.getInstance().setPackageName(optionsParser.getRequiredValue("Package name"));
//                } else if ("app-name".equals(optionName)) {
//                    PackInfo.getInstance().setAppName(optionsParser.getRequiredValue("手机桌面显示的应用名称"));
//                    if (PackInfo.getInstance().getAppName().contains("-")){
//                        PackInfo.getInstance().setAppName(PackInfo.getInstance().getAppName().replaceAll("-"," "));
//                        FLogger.d("app-name自带“-”号，自动转成空格符输出，有疑问请在工具修改兼容");
//                        FLogger.d("app-name："+PackInfo.getInstance().getAppName());
//                    }
//                } else if ("app-icon".equals(optionName)) {
//                    PackInfo.getInstance().setAppIcon(optionsParser.getRequiredValue("手机桌面显示的icon名字（可带路径，不带路径就会从默认路径里面找）"));
//                } else if ("app-icon-conner".equals(optionName)) {
//                    PackInfo.getInstance().setAppIconConner(optionsParser.getRequiredValue("手机桌面显示的icon角标（可带路径，不带路径就会从默认路径里面找）"));
//                } else if ("app-splash".equals(optionName)) {
//                    PackInfo.getInstance().setAppSplash(optionsParser.getRequiredValue("闪屏（可带路径，不带路径就会从默认路径里面找）"));
//                } else if ("app-version-code".equals(optionName)) {
//                    PackInfo.getInstance().setAppVersionCode(optionsParser.getRequiredValue("应用版本号"));
//                } else if ("app-version-name".equals(optionName)) {
//                    PackInfo.getInstance().setAppVersionName(optionsParser.getRequiredValue("应用版本名"));
//                } else if ("target-sdk".equals(optionName)) {
//                    PackInfo.getInstance().setTargetSdkVersion(optionsParser.getRequiredValue("系统兼容最高版本sdk"));
//                } else if ("min-sdk".equals(optionName)) {
//                    PackInfo.getInstance().setMinSdkVersion(optionsParser.getRequiredValue("系统兼容最低版本sdk"));
//                }
//                /** 密钥配置 **/
//                else if ("ks-path".equals(optionName)) {
//                    PackInfo.getInstance().setKeyStorePath(optionsParser.getRequiredValue("KeyStore file"));
//                } else if ("ks-key-alias".equals(optionName)) {
//                    PackInfo.getInstance().setKeyStoreAliasName(optionsParser.getRequiredValue("KeyStore key alias"));
//                } else if ("ks-pass".equals(optionName)) {
//                    PackInfo.getInstance().setKeyStorePwd(optionsParser.getRequiredValue("KeyStore password"));
//                }
//                /** 打包类型参数 可定制 **/
//                else if ("task".equals(optionName)) {
//                    PackControlVO.getInstance().setTaskType(optionsParser.getRequiredIntValue("打包任务类型"));
//                }
//                /** 渠道参数 **/
                else if ("platform-id".equals(optionName)) {
                    PackControlVO.getInstance().setPlatformId(optionsParser.getRequiredValue("Platform id"));
                } else if ("platform-name".equals(optionName)) {
                    PackControlVO.getInstance().setPlatformName(optionsParser.getRequiredValue("渠道名"));
                } else if ("platform-res-path".equals(optionName)) {
                    PackControlVO.getInstance().setPlatformResPath(optionsParser.getRequiredValue("渠道资源库存放路径,无则使用默认"));
                }
//                /** 媒体参数 **/
//                else if ("advert-name".equals(optionName)) {
//                    PackControlVO.getInstance().setAdvertName(optionsParser.getRequiredValue("广告sdk名"));
//                } else if ("advert-min".equals(optionName)) {
//                    PackControlVO.getInstance().setAdvertMinMoney(optionsParser.getRequiredValue("广告最小的上报金额，低于等于不上报"));
//                } else if ("sdkParams".equals(optionName)) {
//                    PackControlVO.getInstance().setSdkParams(optionsParser.getRequiredValue("广告参数"));
//                    PrintUtil.print("广告参数：" + PackControlVO.getInstance().getSdkParams());
//                } else if ("channelParams".equals(optionName)) {
//                    PackControlVO.getInstance().setChannelParams(optionsParser.getRequiredValue("渠道参数"));
//                    PrintUtil.print("渠道参数：" + PackControlVO.getInstance().getChannelParams());
//                }
//                /** 主体参数 **/
//                else if ("sdk-pid".equals(optionName)) {
//                    //包id，和以下的"sdk-packageId"一样.
//                    String packageId = optionsParser.getRequiredValue("Gowan packageId参数");
//                    SdkParams.getInstance().setPackageId(packageId);
//                    //兼容
//                    PackControlVO.getInstance().setPackageId(packageId);
//                    PrintUtil.print("包ID：" + PackControlVO.getInstance().getPackageId());
//                } else if ("sdk-appId".equals(optionName)) {
//                    SdkParams.getInstance().setAppId(optionsParser.getRequiredValue("Gowan appid参数"));
//                } else if ("sdk-appKey".equals(optionName)) {
//                    SdkParams.getInstance().setAppKey(optionsParser.getRequiredValue("Gowan appKey 参数"));
//                } else if ("sdk-gameId".equals(optionName)) {
//                    SdkParams.getInstance().setGameId(optionsParser.getRequiredValue("Gowan gameId 参数"));
//                } else if ("sdk-gameName".equals(optionName)) {
//                    SdkParams.getInstance().setGameName(optionsParser.getRequiredValue("Gowan gameName参数"));
//                } else if ("sdk-packageId".equals(optionName)) {
//                    String packageId = optionsParser.getRequiredValue("Gowan packageId参数");
//                    SdkParams.getInstance().setPackageId(packageId);
//                    //兼容
//                    PackControlVO.getInstance().setPackageId(packageId);
//                } else if ("sdk-config".equals(optionName)) {//sdk配置文件路径
//                    SdkParams.getInstance().setConfigPath(optionsParser.getRequiredValue("sdk配置文件-改成的最后放在包里的文件名由打包工具的配置文件配置定"));
//                }else if ("sign".equals(optionName)) {//sdk配置文件路径
//                    if (optionsParser.getRequiredIntValue("sdk签名版本v1 v2")==2){
//                        PackInfo.getInstance().setUseV2Sign(true);
//                    }else{
//                        PackInfo.getInstance().setUseV2Sign(false);
//                    }
//                }else if ("need-sdk-privacy-activity".equals(optionName)) {//
//                    if (optionsParser.getRequiredIntValue("是否需要SDK的隐私页面")==1){
//                        PackInfo.getInstance().setNeedSDKPrivacyActivity(true);
//                    }else{
//                        PackInfo.getInstance().setNeedSDKPrivacyActivity(false);
//                    }
//                }

                /**
                 * 其他主体也可配置
                 */
//                else if (LocalSubjectConfig.getInstance().matchSDKConfigData(optionName)) {
//                    LocalSubjectConfig.getInstance().setManifestMetaData(optionName, optionsParser.getRequiredValue("值"));
//                }
                else {
                    System.out.println("Unknown option: " + optionName);
                    LocalSubjectConfig.getInstance().setManifestMetaData(optionName, optionsParser.getRequiredValue("值"));
                }
            }
            //读取本地配置
            LocalSubjectConfig.getInstance().initSDKSubject();
            //缓存本次参数
            PackControlVO.getInstance().setCurrentParams(params);
if (configParamsMap!=null){
    PackControlVO.getInstance().setCurrentParamsMap(configParamsMap);
}
            /** 配置本次出包路径 **/
            if (PackControlVO.getInstance().getDecompileApkPath() == null || PackControlVO.getInstance().getDecompileApkPath().equals("")) {
                File apkFile = new File(PackControlVO.getInstance().getApkPath());
                if (apkFile.getName().endsWith(".apk")) {
                    String currentApkDir = apkFile.getParent();
                    String decompilePath = currentApkDir + File.separator + apkFile.getName().substring(0, apkFile.getName().length() - 4);
                    PackControlVO.getInstance().setDecompileApkPath(decompilePath);
                } else {
                    System.out.println(new Object[]{apkFile.getPath()} + "%s is not an apk, dex, odex or oat file.");
                }
            }
            if (!entryModel.isDebug()) {
                FLogger.init(false);
//                PrintUtil.print("开启debug模式");
            }

            switch (PackControlVO.getInstance().getTaskType()) {
                case 0:
                    System.out.println("正在执行渠道包打包任务...");
                    BuildTaskApi.getInstance().TaskChannelRePackage();
                    break;
                case 1:
                    System.out.println("正在执行合并打包任务...");
                    BuildTaskApi.getInstance().taskMegerAPK();
                    break;
                case 2:
                    //广告分包
                    System.out.println("正在执行广告包打包任务...");
                    BuildTaskApi.getInstance().TaskAdvertReZip();
                    break;
                case 3:
                    //更新母包
                    System.out.println("正在更新母包...");
                    BuildTaskApi.getInstance().TaskUpDateMainPackage();

                    break;
                case 4:
                    //多个包改同一文件打包
                    System.out.println("换渠道标识打包...");
                    BuildTaskApi.getInstance().TaskChangePlatfromId();

                    break;
                case 5:
                    //TODO 微端打包
                    System.out.println("微端渠道打包...");
                    BuildTaskApi.getInstance().TaskChannelWeiDuan();

                    break;
                default:
                    break;
            }

        }
    }

    private static void printUsage(String page) {
        try {
            FLogger.d("page:" + page);
//            FileReader fileReader=new FileReader(page);
            BufferedReader in = new BufferedReader(new InputStreamReader(Main.class.getResourceAsStream("help.txt")));
            try {
                String line;
                try {
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (Throwable var8) {
                    throw var8;
                }
            } finally {
                in.close();
            }
        } catch (IOException var10) {
            throw new RuntimeException("Failed to read " + page + " resource");
        }
    }

    @Override
    public void unZipFile(String[] params) throws Exception {
        OptionsParserUtil optionsParser = new OptionsParserUtil(params);
        String optionName;
        String filePath = null;
        String outputPath = null;
        int deleteOrigin = 1;
        while ((optionName = optionsParser.nextOption()) != null) {
            if ("in".equals(optionName)) {
                //指定解包目录
                filePath = optionsParser.getRequiredValue("指定文件");
            } else if ("out".equals(optionName)) {
                outputPath = optionsParser.getRequiredValue("解压路径");
            } else if ("delete-origin".equals(optionName)) {
                deleteOrigin = optionsParser.getRequiredIntValue("解压后删除原文件");
            } else {
                optionsParser.nextParamsOption();
            }
        }

        if (filePath == null) {
            System.out.println("当前需要解压的路径错误，请重新输入");
            return;
        }
        ZipApi.unZip(filePath, outputPath, deleteOrigin == 1 ? true : false);
    }

    @Override
    public void megerIcon(String[] params) throws Exception {
        OptionsParserUtil optionsParser = new OptionsParserUtil(params);
        String optionName;
        String icon = null;
        String conner = null;
        //任务类型 0、普通合并一个角标 1、合并文件夹内角标
        int taskType = 0;
        while ((optionName = optionsParser.nextOption()) != null) {
            if ("icon".equals(optionName)) {
                //指定解包目录
                icon = optionsParser.getRequiredValue("合并的icon");
            } else if ("conner".equals(optionName)) {
                conner = optionsParser.getRequiredValue("合并的角标");
            } else {
                optionsParser.nextParamsOption();
            }
        }

        if (icon == null) {
            System.out.println("缺少icon，请重新输入");
            return;
        }
        String connerPath = null;
        //无自带角标则使用当前目录内固定文件夹遍历
        if (conner == null) {
            connerPath = ConfigLocalConsts.getBaseLocalPath() + "/" + MergeIconImpl.connerDirName;
            taskType = 1;
        }
        switch (taskType) {
            case 0:
                //普通合并单个角标
                MergeIconApi.getInstance().MergeIcon(icon, conner, 0);
                break;
            case 1:
                File connerPathDir = new File(connerPath);
                if (!connerPathDir.exists()) {
                    System.out.println("当前无角标icon_conner文件夹，请重新输入");
                    return;
                }
                if (connerPathDir.isDirectory()) {
                    if (connerPathDir.listFiles().length < 1) {
                        System.out.println("当前文件夹内无角标，请重新输入");
                        return;
                    }

                    for (File connerFile : connerPathDir.listFiles()) {
//                      System.out.println("开始遍历"+connerFile.getAbsolutePath());
                        MergeIconApi.getInstance().MergeIcon(icon, connerFile.getAbsolutePath(), 1);
                    }
                }
                break;
        }

    }

    @Override
    public void RJava(String[] params) throws Exception {
        if (params[1] == null) {
            PrintUtil.print("请传入路径");
            System.exit(0);
        }

        if (params.length > 2 && params[2] != null) {
            RJavaApi.getInstance().buildR(params[1], params[2]);
            System.exit(0);
        }
        RJavaApi.getInstance().changeJavaCode(params[1]);
    }

    /**
     * 根据配置打包
     *
     * @param params
     * @throws Exception
     */
//    public void configBuildPackage(String[] params) throws Exception {
//        OptionsParserUtil optionsParser = new OptionsParserUtil(params);
//        String optionName;
//        String configDirPath = null;
//        //任务类型 0、普通合并一个角标 1、合并文件夹内角标
//        int taskType = 0;
//        while ((optionName = optionsParser.nextOption()) != null) {
//            if ("configDirPath".equals(optionName)) {
//                //指定解包目录
//                configDirPath = optionsParser.getRequiredValue("配置的文件夹路径");
//            } else {
//                optionsParser.nextParamsOption();
//            }
//        }
//        if (configDirPath == null) {
//            configDirPath = ConfigLocalConsts.getBaseLocalPath() + "/" + "build_config";
//        }
//        ConfigBuildApi.getInstance().startTask(configDirPath);
//    }


}
