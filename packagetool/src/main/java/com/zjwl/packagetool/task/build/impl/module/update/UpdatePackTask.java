package com.zjwl.packagetool.task.build.impl.module.update;

import com.zjwl.packagetool.module.movepack.MovePackApi;
import com.zjwl.packagetool.module.resource.ResourceApi;
import com.zjwl.packagetool.module.apktool.ApkToolApi;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.module.resource.module.signer.SignerApi;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.task.build.impl.BasePackageTask;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.Utils;
import com.zjwl.packagetool.util.print.FLogger;

/**
 * Create by Fsp on 2020-07-15
 * Use for 更新母包
 * --in 指定包即可
 */
public class UpdatePackTask extends BasePackageTask {
    /**
     * 1、反编译打包版本1、包含普通功能
     */
    public static int version = 1;
    private static UpdatePackTask packageTask;

    public static UpdatePackTask getInstance() {
        if (packageTask == null) {
            packageTask = new UpdatePackTask();
        }
        return packageTask;
    }
    public void startApkToolPackageTask() {

        if (!FileUtil.getFileExist(PackControlVO.getInstance().getApkPath())) {
            PrintUtil.print("需要处理的文件" + PackControlVO.getInstance().getApkPath() + "不存在，请检查");
            return;
        }
        ApkToolApi apkToolApi = ApkToolApi.getInstance();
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


        //删除文件
//        ManifestApi.getInstance().DeleteSensitiveFile();
        //处理融合资源文件
        ResourceApi.getInstance().addCommonSdkRes();
        ResourceApi.getInstance().addBaseGowanSDKRes();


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
//        ApkToolApi.getInstance().apkDecode();
////        ApkToolImpl.decompilePackage();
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
