package com.zjwl.packagetool.task.build.impl.module.changeplatformid;

import com.zjwl.packagetool.module.apktool.ApkToolApi;
import com.zjwl.packagetool.module.movepack.MovePackApi;
import com.zjwl.packagetool.module.resource.module.manifest.ManifestApi;
import com.zjwl.packagetool.module.resource.module.signer.SignerApi;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.task.build.impl.BasePackageTask;
import com.zjwl.packagetool.task.build.impl.manager.AddAdvertFileManager;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.Utils;
import com.zjwl.packagetool.util.print.FLogger;

import java.util.HashMap;
import java.util.Map;

/**
 * Create by Fsp on 2020-04-09
 * Use for
 */
public class ChangePlatformIdTask extends BasePackageTask {
    /**
     * 1、反编译打包版本1、包含普通功能
     */
    public static int version = 1;
    private static ChangePlatformIdTask packageTask;

    public static ChangePlatformIdTask getInstance() {
        if (packageTask == null) {
            packageTask = new ChangePlatformIdTask();
        }
        return packageTask;
    }

    public void startApkToolPackageTask() {

        if (!FileUtil.getFileExist(PackControlVO.getInstance().getApkPath())) {
            PrintUtil.print("需要处理的文件" + PackControlVO.getInstance().getApkPath() + "不存在，请检查");
            return;
        }
        ApkToolApi apkToolApi=ApkToolApi.getInstance();
        //是否已经被反编译了
        if (!PackControlVO.getInstance().isDecompile()) {
//调用apktool进行反编译
            if (removeApkExitPath()) {
                FLogger.d("删除旧解包文件成功");
                apkToolApi.apkDecode();
            } else {
                FLogger.d("删除旧解包文件失败");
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


//        //处理广告资源文件
//        ResourceApi.getInstance().addAdvertRes();
//        //如果不是渠道包，则资源都不用动
//        if (PackControlVO.getInstance().getPlatformName() != null) {
//            //删除文件
//            ManifestApi.getInstance().DeleteSensitiveFile();
//            //处理融合资源文件
//            ResourceApi.getInstance().addCommonSdkRes();
//            //处理渠道资源文件
//            ResourceApi.getInstance().addPlatromRes();
//            ChannelConfigApi channelConfigApi = new ChannelConfigApi();
//            channelConfigApi.init();
//        }
            Map<String, String> paramsMap = new HashMap<String, String>();
            paramsMap.put("GOWAN_Platform_ChanleId", "8");

        //处理参数修改
        ManifestApi.getInstance().setManifestMetas(paramsMap);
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
        if (PackControlVO.getInstance().getAssignOutPutApkPath()!=null){
            FileUtil.deleteDirectory(PackControlVO.getInstance().getAssignOutPutApkPath());
        }
    }


    @Override
    protected void startTaskWithNoChangePackageId() {
        super.startTaskWithListPackageId();
        startApkToolPackageTask();
    }

    @Override
    protected void startTaskBefore() {
        super.startTaskBefore();
        removeApkExitPath();
//        String outApkName = PackControlVO.getInstance().getApkOutPutPath() + File.separator + apkNamePrefix + "_" + PackControlVO.getInstance().getPackageId() + ".apk";//baseName + "_" + channel + APK_SUFFIX;

        Utils.deleteFileBeforeDecodeApk(PackControlVO.getInstance().getApkPath(), PackControlVO.getInstance().getApkOutPutPath(), "assets", "A3AEECD8.dex");
        ApkToolApi.getInstance().apkDecode();
    }

    @Override
    protected void startTaskWithListPackageId() {
        super.startTaskWithListPackageId();
        startTaskBefore();
        startApkToolPackageTask();
    }

    @Override
    protected void startTaskWithSinglePackageId() {
        super.startTaskWithSinglePackageId();
        startApkToolPackageTask();
    }
}
