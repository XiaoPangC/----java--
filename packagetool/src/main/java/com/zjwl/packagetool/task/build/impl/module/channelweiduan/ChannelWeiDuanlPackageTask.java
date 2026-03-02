package com.zjwl.packagetool.task.build.impl.module.channelweiduan;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.apktool.ApkToolApi;
import com.zjwl.packagetool.module.movepack.MovePackApi;
import com.zjwl.packagetool.module.resource.ResourceApi;
import com.zjwl.packagetool.module.resource.module.fileparamschange.FileParamsChangeApi;
import com.zjwl.packagetool.module.resource.module.manifest.ManifestApi;
import com.zjwl.packagetool.module.resource.module.signer.SignerApi;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.task.build.impl.BasePackageTask;
import com.zjwl.packagetool.task.build.impl.manager.AddAdvertFileManager;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.print.FLogger;

/**
 * Create by Fsp on 2020-04-09
 * Use for 需要进行解包的任务
 */
public class ChannelWeiDuanlPackageTask extends BasePackageTask {
    /**
     * 1、反编译打包版本1、包含普通功能
     */
    public static int version = 1;
    private static ChannelWeiDuanlPackageTask packageTask;

    public static ChannelWeiDuanlPackageTask getInstance() {
        if (packageTask == null) {
            packageTask = new ChannelWeiDuanlPackageTask();
        }
        return packageTask;
    }

    private ChannelWeiDuanlPackageTask() {
    }

    public void startApkToolPackageTask() {
        //用于渠道微端包重编译用，无渠道则直接不走
        if (PackControlVO.getInstance().getPlatformName() == null) {
            return;
        }
        //每个渠道都配置了一个打好的微端包Channels/channel/weiduan/base.apk
        String apkPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), "weiduan", "base.apk");
        PackControlVO.getInstance().setApkPath(apkPath);
        if (!FileUtil.getFileExist(PackControlVO.getInstance().getApkPath())) {
            PrintUtil.print("需要处理的文件" + PackControlVO.getInstance().getApkPath() + "不存在，请检查");
            return;
        }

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
//        //处理母包SDK资源文件（方便更新）
//        ResourceApi.getInstance().addCommonSdkRes();
//        //处理广告资源文件
//        ResourceApi.getInstance().addAdvertRes();


        FileParamsChangeApi.getInstance().ReplaceFilePrams(PackControlVO.getInstance().getPlatformName(), PackControlVO.getInstance().getDecompileApkPath(), null);
        FileParamsChangeApi.getInstance().ReplaceFiles();


        //处理参数修改
        ManifestApi.getInstance().configManifestParams();


        //重打包
        apkToolApi.apkBuild();
        String unSignedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", ApkToolYmlApi.getInstance().getApktoolYmlApkName());
        String signedApkPath = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "dist", "Signed" + ApkToolYmlApi.getInstance().getApktoolYmlApkName());

        //签名
        SignerApi.getInstance().signApk(unSignedApkPath, signedApkPath, PackInfo.getInstance().getKeyStorePath(), PackInfo.getInstance().getKeyStoreAliasName(), PackInfo.getInstance().getKeyStorePwd());

        MovePackApi.getInstance().moveFinalPack(signedApkPath);

        //运行完删除不同的解包目录
        if (PackControlVO.getInstance().getAssignOutPutApkPath() != null) {
            FileUtil.deleteDirectory(PackControlVO.getInstance().getAssignOutPutApkPath());
        }

        System.exit(0);
    }

}
