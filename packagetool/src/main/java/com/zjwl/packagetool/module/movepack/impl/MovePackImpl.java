package com.zjwl.packagetool.module.movepack.impl;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.module.movepack.IMovePack;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TextUtil;

import java.io.File;
import java.text.SimpleDateFormat;

/**
 * Create by f on 2020-06-16
 * Use for 生成最终包文件以及目录
 */
public class MovePackImpl implements IMovePack {
    private static final String defaultPackPath = ConfigLocalConsts.LOCAL_PACK_PATH;

    /**
     * 转移最终的包到指定路径或者默认路径
     * 时间-包
     * @param oriFilePath 原包路径
     */
    public void moveFinalPack(String oriFilePath) {
        StringBuffer stringBuffer = new StringBuffer();
        SimpleDateFormat df1 = new SimpleDateFormat("yyyyMMdd-hhmm");
        Long nowLong = Long.valueOf(System.currentTimeMillis());
        String dirData = df1.format(nowLong);

        String dirNameData = new SimpleDateFormat("yyyyMMdd").format(Long.valueOf(System.currentTimeMillis()));
        if (!TextUtil.isEmpty(PackControlVO.getInstance().getOutPutApkName())){
            stringBuffer.append(PackControlVO.getInstance().getOutPutApkName());
        }else {
            //20250519-包名_版本号_日期
            //自動生成的文件名
            if (PackInfo.getInstance().getPackageName() != null && !PackInfo.getInstance().getPackageName().contains("/")) {
                stringBuffer.append(PackInfo.getInstance().getPackageName());
            }
//            else {
//                stringBuffer.append(ApkToolYmlApi.getInstance().getApktoolYmlApkName().split(".apk")[0]);
//            }
            if (PackControlVO.getInstance().getPlatformName() != null) {
                stringBuffer.append("_渠道" + PackControlVO.getInstance().getPlatformName());
            }
//            if (PackControlVO.getInstance().getTaskType() == 4 && PackInfo.getInstance().getPackageName() != null) {
//                stringBuffer.append("_" + PackInfo.getInstance().getPackageName());
//            }
            String versionName=PackInfo.getInstance().getAppVersionName();
            if (versionName!= null) {
                stringBuffer.append("_版本名" +versionName);
            }
            String versionCode=PackInfo.getInstance().getAppVersionCode();
            if (versionName!= null) {
                stringBuffer.append("_版本号" +versionCode);
            }
            if (PackControlVO.getInstance().getAdvertName() != null) {
                stringBuffer.append("_" + PackControlVO.getInstance().getAdvertName());
            }
            stringBuffer.append("_" + dirData + ".apk");
        }
        String tarApkName = stringBuffer.toString();
        //目标文件夹目录
        String tarPackPath;
        //目标文件路径
        String tarDirPath;
        if (PackControlVO.getInstance().getApkOutPutPath() == null) {
            //无指定放包目录，则放到默认地址
            tarPackPath = FileUtil.getFilePath(defaultPackPath, dirNameData, tarApkName);
            tarDirPath = FileUtil.getFilePath(defaultPackPath, dirNameData);

            if (!FileUtil.getFileExist(tarDirPath)) {
                new File(tarDirPath).mkdirs();
            }
            try {
                FileUtil.copyQuickFile(oriFilePath, tarPackPath);
                PrintUtil.print("最终包目录为：" + tarPackPath);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            //有指定的目录地址
//            tarDirPath = FileUtil.getFilePath(PackControlVO.getInstance().getApkOutPutPath(), dirData);
            tarPackPath = FileUtil.getFilePath(PackControlVO.getInstance().getApkOutPutPath(), tarApkName);

            if (!FileUtil.getFileExist(PackControlVO.getInstance().getApkOutPutPath())) {
                new File(PackControlVO.getInstance().getApkOutPutPath()).mkdirs();
            }
            try {

                FileUtil.copyQuickFile(oriFilePath, tarPackPath);
                PrintUtil.print("最终包目录为：" + tarPackPath);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }
}
