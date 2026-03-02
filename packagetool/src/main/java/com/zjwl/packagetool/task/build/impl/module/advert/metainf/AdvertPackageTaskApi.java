package com.zjwl.packagetool.task.build.impl.module.advert.metainf;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.task.build.impl.BasePackageTask;
import com.zjwl.packagetool.task.build.impl.manager.AddAdvertFileManager;

/**
 * Create by Fsp on 2020-04-09
 * Use for 广告包打包，主要添加apk内meta-inf里面的属性文件进行修改参数
 * 使用的参数，包id，广告参数，任务类型2 in打进的包
 */
public class AdvertPackageTaskApi extends BasePackageTask {
    private static AdvertPackageTaskApi packageTask;

    public static AdvertPackageTaskApi getInstance() {
        if (packageTask == null) {
            packageTask = new AdvertPackageTaskApi();
        }
        return packageTask;
    }

    public void startTask() {
        if (PackControlVO.getInstance().getApkOutPutPath()==null){
            PackControlVO.getInstance().setApkOutPutPath(ConfigLocalConsts.getDefaultApkOutputPath());
        }
        AddAdvertFileManager.buildApk(PackControlVO.getInstance().getApkPath(), PackControlVO.getInstance().getApkOutPutPath());
    }

    @Override
    public void startTaskWithListPackageId() {
        super.startTaskWithListPackageId();
        startTask();
    }

    @Override
    public void startTaskWithSinglePackageId() {
        super.startTaskWithSinglePackageId();
        startTask();
    }
}


