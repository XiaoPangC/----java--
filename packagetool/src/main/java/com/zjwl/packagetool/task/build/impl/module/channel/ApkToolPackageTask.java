package com.zjwl.packagetool.task.build.impl.module.channel;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.SdkParams;
import com.zjwl.packagetool.module.resource.ResourceApi;
import com.zjwl.packagetool.module.apktool.ApkToolApi;
import com.zjwl.packagetool.module.resource.impl.manager.ResourceManager;
import com.zjwl.packagetool.module.resource.module.assets.AssetsApi;
import com.zjwl.packagetool.module.resource.module.fileparamschange.FileParamsChangeApi;
import com.zjwl.packagetool.module.resource.module.jarsmali.impl.SmaliSplitter;
import com.zjwl.packagetool.module.resource.module.manifest.ManifestApi;
import com.zjwl.packagetool.module.movepack.MovePackApi;
import com.zjwl.packagetool.module.resource.module.fileparamschange.IFileParamsChange;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.module.resource.module.signer.SignerApi;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.zip.ZipApi;
import com.zjwl.packagetool.task.build.impl.BasePackageTask;
import com.zjwl.packagetool.task.build.impl.manager.AddAdvertFileManager;
import com.zjwl.packagetool.module.resource.module.fileparamschange.impl.FileParamsChangeImpl;
import com.zjwl.packagetool.util.ChannelArchiveScanner;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TimeTracker;
import com.zjwl.packagetool.util.Utils;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.io.IOException;

/**
 * Create by Fsp on 2020-04-09
 * Use for 需要进行解包的任务
 */
public class ApkToolPackageTask extends BasePackageTask {
    /**
     * 1、反编译打包版本1、包含普通功能
     */
    public static int version = 1;
    private static ApkToolPackageTask packageTask;

    public static ApkToolPackageTask getInstance() {
        if (packageTask == null) {
            packageTask = new ApkToolPackageTask();
        }
        return packageTask;
    }

    private ApkToolPackageTask() {
    }

    public void startApkToolPackageTask() {
        if (!FileUtil.getFileExist(PackControlVO.getInstance().getApkPath())) {
            PrintUtil.print("需要处理的文件" + PackControlVO.getInstance().getApkPath() + "不存在，请检查");
            return;
        }
        TimeTracker.start("打包任务");

        //首先要检查渠道资源是否有更新,检查得是Channels压缩包是否存在，这样可以在git得忽略那忽略Channels里面所有得文件，不用一个一个渠道的添加到忽略文件里面，有压缩资源包就压缩
        PrintUtil.print("正在检查Data目录是否有zip资源解压");
        File channelFile=new File(ConfigLocalConsts.getLocalDataDirPath());
        ChannelArchiveScanner.scanAndUnpackArchives(channelFile,true);
//        File channelFile=new File(ConfigLocalConsts.getLocalDataDirPath());
//        if (channelFile.exists()){
//            File[] files= channelFile.listFiles();
//            for (File file:files){
//                if(file.getName().contains(".zip") ||file.getName().contains(".rar")){
//                    try {
//                        PrintUtil.print("渠道资源有更新，正在解压，请稍后");
//                        ZipApi.unZip(file,channelFile.getAbsolutePath(),true);
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                }
//            }
//        }

        //开始反编译
        ApkToolApi apkToolApi = ApkToolApi.getInstance();
        //是否已经被反编译了
        if (!PackControlVO.getInstance().isDecompile()) {
            //调用apktool进行反编译
            if (removeApkExitPath()) {
                apkToolApi.apkDecode();
            } else {
                PrintUtil.print("自动删除旧解包文件失败，请关闭已打开并重新尝试");
                System.exit(0);
                new Thread() {
                    public void run() {
                        try {
                            Thread.sleep(1000);
                            FLogger.d("等待旧文件删除");
                            startApkToolPackageTask();
                        } catch (InterruptedException e) {
                        }
                    }
                }.start();
                return;
            }
        }
        ApkToolYmlApi.getInstance().init();
        //处理母包SDK资源文件（方便更新）
        ResourceApi.getInstance().addCommonSdkRes();
        //处理广告资源文件
//        ResourceApi.getInstance().addAdvertRes();
        //模块资源添加
        ResourceApi.getInstance().addModuleRes();
        //如果不是渠道包，则资源都不用动
        if (PackControlVO.getInstance().getPlatformName() != null) {
            //删除文件
            ManifestApi.getInstance().DeleteSensitiveFile();

            //处理渠道资源文件
            ResourceApi.getInstance().addPlatromRes();

            FileParamsChangeApi.getInstance().ReplaceFilePrams(PackControlVO.getInstance().getPlatformName(), PackControlVO.getInstance().getDecompileApkPath(), null);
            FileParamsChangeApi.getInstance().ReplaceFiles();


        }
        //SDK参数配置复制进去
        AssetsApi.getInstance().copySDKConfigToAssets(SdkParams.getInstance().getConfigPath(), PackControlVO.getInstance().getDecompileApkPath());

        //处理参数修改
        ManifestApi.getInstance().configManifestParams();

        //拆分smali
        try {
            SmaliSplitter.distributeSmaliFiles(ConfigLocalConsts.BASE_APK_OUTPUT_PATH,LocalSubjectConfig.getInstance().sdkPackagePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //2025.03.28发现部分隐私官方color，@android:color/Pink_700，需要改成@*android:color/Pink_700才可以编译成功,放在这里的原因是要处理完其他资源先，否则会占用
        File gameRes = new File(FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "res"));
        ResourceManager.modifyAllColorsXmlFiles(gameRes);
        // 需要验证因为aapt2生成需要用到androidmanifest.xml验证， 所以需要等待配置文件完成
        //最后生成aapt 因为要等manifest全部处理完先
        TimeTracker.start("AAPT2构建RID及替换全局代码");
        ResourceApi.getInstance().buildAAPT2();
        TimeTracker.end("AAPT2构建RID及替换全局代码");
        System.out.println("耗时: " + TimeTracker.getDuration("AAPT2构建RID及替换全局代码"));

        //重打包
        apkToolApi.apkBuild();

        String unSignedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", ApkToolYmlApi.getInstance().getApktoolYmlApkName());
        String signedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", "Signed" + ApkToolYmlApi.getInstance().getApktoolYmlApkName());

        //签名
        SignerApi.getInstance().signApk(unSignedApkPath, signedApkPath, PackInfo.getInstance().getKeyStorePath(), PackInfo.getInstance().getKeyStoreAliasName(), PackInfo.getInstance().getKeyStorePwd());
//        //如果是广告包
        if (PackControlVO.getInstance().getAdvertName() != null) {
            AddAdvertFileManager.putMetaInfData(signedApkPath);
        }
        MovePackApi.getInstance().moveFinalPack(signedApkPath);

        //运行完删除不同的解包目录
        if (PackControlVO.getInstance().getAssignOutPutApkPath() != null) {
            FileUtil.deleteDirectory(PackControlVO.getInstance().getAssignOutPutApkPath());
        }
        TimeTracker.end("打包任务");
        // 获取耗时
        System.out.println("耗时: " + TimeTracker.getDuration("打包任务"));
        System.exit(0);
    }

    public void startApkToolPackageTaskMerge() {
        if (!FileUtil.getFileExist(PackControlVO.getInstance().getApkPath())) {
            PrintUtil.print("需要处理的文件" + PackControlVO.getInstance().getApkPath() + "不存在，请检查");
            return;
        }
        //开始反编译
        ApkToolApi apkToolApi = ApkToolApi.getInstance();
        //是否已经被反编译了
        if (!PackControlVO.getInstance().isDecompile()) {
            //调用apktool进行反编译
            if (removeApkExitPath()) {
                apkToolApi.apkDecode();
            } else {
                PrintUtil.print("自动删除旧解包文件失败，请关闭已打开并重新尝试");
                System.exit(0);
                new Thread() {
                    public void run() {
                        try {
                            Thread.sleep(1000);
                            FLogger.d("等待旧文件删除");
                            startApkToolPackageTask();
                        } catch (InterruptedException e) {
                        }
                    }
                }.start();
                return;
            }
        }
        ApkToolYmlApi.getInstance().init();
        //处理母包SDK资源文件（方便更新）
//        ResourceApi.getInstance().addCommonSdkRes();
        //处理广告资源文件
//        ResourceApi.getInstance().addAdvertRes();
        //如果不是渠道包，则资源都不用动
        ResourceApi.getInstance().mergeResAll( PackControlVO.getInstance().getPlatformResPath());

        //SDK参数配置复制进去
        AssetsApi.getInstance().copySDKConfigToAssets(SdkParams.getInstance().getConfigPath(), PackControlVO.getInstance().getDecompileApkPath());

        //处理参数修改
        ManifestApi.getInstance().configManifestParams();

            //拆分smali
        try {
            SmaliSplitter.distributeSmaliFiles(ConfigLocalConsts.BASE_APK_OUTPUT_PATH,"com/ald");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // 需要验证因为aapt2生成需要用到androidmanifest.xml验证， 所以需要等待配置文件完成
        //最后生成aapt 因为要等manifest全部处理完先
        ResourceApi.getInstance().buildAAPT2();
        //重打包
        apkToolApi.apkBuild();

        String unSignedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", ApkToolYmlApi.getInstance().getApktoolYmlApkName());
        String signedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", "Signed" + ApkToolYmlApi.getInstance().getApktoolYmlApkName());

        //签名
        SignerApi.getInstance().signApk(unSignedApkPath, signedApkPath, PackInfo.getInstance().getKeyStorePath(), PackInfo.getInstance().getKeyStoreAliasName(), PackInfo.getInstance().getKeyStorePwd());
//        //如果是广告包
        if (PackControlVO.getInstance().getAdvertName() != null) {
            AddAdvertFileManager.putMetaInfData(signedApkPath);
        }
        MovePackApi.getInstance().moveFinalPack(signedApkPath);

        //运行完删除不同的解包目录
        if (PackControlVO.getInstance().getAssignOutPutApkPath() != null) {
            FileUtil.deleteDirectory(PackControlVO.getInstance().getAssignOutPutApkPath());
        }

        System.exit(0);
    }
//    @Override
//    protected void startTaskWithNoChangePackageId() {
//        super.startTaskWithListPackageId();
//        startApkToolPackageTask();
//    }
//
//    @Override
//    protected void startTaskBefore() {
//        super.startTaskBefore();
//        removeApkExitPath();
////        String outApkName = PackControlVO.getInstance().getApkOutPutPath() + File.separator + apkNamePrefix + "_" + PackControlVO.getInstance().getPackageId() + ".apk";//baseName + "_" + channel + APK_SUFFIX;
//
//        Utils.deleteFileBeforeDecodeApk(PackControlVO.getInstance().getApkPath(), PackControlVO.getInstance().getApkOutPutPath(), "assets", "A3AEECD8.dex");
////        ApkToolImpl.decompilePackage();
//        ApkToolApi.getInstance().apkDecode();
//    }
//
//    @Override
//    protected void startTaskWithListPackageId() {
//        super.startTaskWithListPackageId();
//        startTaskBefore();
//        startApkToolPackageTask();
//    }
//
//    @Override
//    protected void startTaskWithSinglePackageId() {
//        super.startTaskWithSinglePackageId();
//        startApkToolPackageTask();
//    }
}
