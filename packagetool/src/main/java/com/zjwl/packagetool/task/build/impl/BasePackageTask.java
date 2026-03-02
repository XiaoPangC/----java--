package com.zjwl.packagetool.task.build.impl;

import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TextUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Create by Fsp on 2020-04-09
 * Use for 任务类型接口抽象类
 */
public abstract class BasePackageTask {

    /**
     * 多channelid，排队打包使用
     */
    public void startBaseTask(){
        startTaskBefore();
//        //先删除旧的
//        removeApkExitPath();
        //获取包id数量
        List<Integer> list = null;
        String packageId = PackControlVO.getInstance().getPackageId();
        if (packageId == null) {
            startTaskWithNoChangePackageId();
            return;
        }
        if (packageId.contains("-")) {
            String[] packageIds = packageId.split("-");
            String startId = packageIds[0];
            String endId = packageIds[1];
            int startIdInt = Integer.parseInt(startId);
            int endIdInt = Integer.parseInt(endId);
            list = getPackageId(startIdInt, endIdInt);
            PrintUtil.print(list.toString());
        }
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                PackControlVO.getInstance().setPackageId(list.get(i) + "");
                startTaskWithListPackageId();
            }
        } else {
            startTaskWithSinglePackageId();
        }
    }

    /**
     * 删除原有的解包目录
     */
    public boolean removeApkExitPath() {
        //获取系统名
        String osName = System.getProperties().getProperty("os.name");
        if (osName.equals("Linux")) {
            return true;
        } else {
            //适配php调用
            if (PackControlVO.getInstance().getAssignOutPutApkPath()!=null){
                PackControlVO.getInstance().setDecompileApkPath(PackControlVO.getInstance().getAssignOutPutApkPath());
            }
            File file = new File(PackControlVO.getInstance().getDecompileApkPath());
            if (file.exists()) {
                return FileUtil.deleteDirectory(PackControlVO.getInstance().getDecompileApkPath());
            }else {
                return true;
            }
        }


    }


    /**
     * 通过传值 获取list包id
     * @param startIdInt
     * @param endIdInt
     * @return
     */
    public static List<Integer> getPackageId(int startIdInt, int endIdInt) {
        List<Integer> packageIdAll = new ArrayList<Integer>();
        if (endIdInt - startIdInt > 0) {
            packageIdAll.add(startIdInt);
            startIdInt = startIdInt + 1;
            packageIdAll.addAll(getPackageId(startIdInt, endIdInt));
        } else {
            packageIdAll.add(startIdInt);

        }
        return packageIdAll;
    }

    protected void startTaskBefore() {

    }

    protected void startTaskWithNoChangePackageId() {

    }

    protected void startTaskWithListPackageId() {

    }

    protected void startTaskWithSinglePackageId() {

    }
}
