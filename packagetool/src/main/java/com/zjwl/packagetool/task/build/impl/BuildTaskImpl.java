package com.zjwl.packagetool.task.build.impl;

import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.task.build.IBuildTask;
import com.zjwl.packagetool.task.build.impl.module.advert.metainf.AdvertPackageTaskApi;
import com.zjwl.packagetool.task.build.impl.module.changeplatformid.ChangePlatformIdTask;
import com.zjwl.packagetool.task.build.impl.module.channel.ApkToolPackageTask;
import com.zjwl.packagetool.task.build.impl.module.channelweiduan.ChannelWeiDuanlPackageTask;
import com.zjwl.packagetool.task.build.impl.module.update.UpdatePackTask;

import java.io.File;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.task.build.impl
 * @description:
 * @data: 2020-08-21
 **/
public class BuildTaskImpl implements IBuildTask {
    @Override
    public void TaskChannelRePackage() {
        ApkToolPackageTask.getInstance().startApkToolPackageTask();
    }

    @Override
    public void taskMegerAPK() {
        ApkToolPackageTask.getInstance().startApkToolPackageTaskMerge();
    }

    @Override
    public void TaskAdvertReZip() {
        AdvertPackageTaskApi.getInstance().startBaseTask();
    }

    @Override
    public void TaskUpDateMainPackage() {
        UpdatePackTask.getInstance().startApkToolPackageTask();
    }

    @Override
    public void TaskChangePlatfromId() {
        if (new File(PackControlVO.getInstance().getApkPath()).isDirectory()) {
            String dirPath = PackControlVO.getInstance().getApkPath();
            for (File pack : new File(dirPath).listFiles()) {
                PackControlVO.getInstance().setApkPath(pack.getAbsolutePath());
                PackControlVO.getInstance().setAssignOutPutApkPath(PackControlVO.getInstance().getDecompileApkPath() + System.currentTimeMillis() / 1000);
                ChangePlatformIdTask.getInstance().startApkToolPackageTask();
            }
        } else {
            ChangePlatformIdTask.getInstance().startApkToolPackageTask();
        }
    }

    public void TaskChannelWeiDuan() {
        ChannelWeiDuanlPackageTask.getInstance().startApkToolPackageTask();
    }
}
