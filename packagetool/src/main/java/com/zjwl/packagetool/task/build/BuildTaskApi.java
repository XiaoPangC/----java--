package com.zjwl.packagetool.task.build;

import com.zjwl.packagetool.task.build.impl.BuildTaskImpl;


/**
 * 打包任务
 */
public class BuildTaskApi {
    private static volatile BuildTaskApi api;
    private BuildTaskImpl impl = null;

    public static BuildTaskApi getInstance() {
        if (api == null) {
            synchronized (BuildTaskApi.class) {
                api = new BuildTaskApi();
                BuildTaskImpl ml = new BuildTaskImpl();
                if ((ml instanceof IBuildTask)) {
                    api.impl = ml;
                }
            }
        }
        return api;
    }

    /**
     * 渠道打包
     */
    public void TaskChannelRePackage() {
        if (impl != null) {
            impl.TaskChannelRePackage();
        }
    }

    /**
     * 任务类型 ：1（华为投放包打包，修改位置assets，不在签名文件上改是因为怕渠道会重打包）
     */
    public void taskMegerAPK() {
        if (impl != null) {
            impl.taskMegerAPK();
        }

    }

    /**
     * 任务类型：2 （广告包打包，解压打包）不用重打包
     */
    public void TaskAdvertReZip() {
        if (impl != null) {
            impl.TaskAdvertReZip();
        }

    }

    /**
     * 更新母包
     */
    public void TaskUpDateMainPackage() {
        if (impl != null) {
            impl.TaskUpDateMainPackage();
        }

    }
    //多个包改同一文件打包
    public void TaskChangePlatfromId() {
        if (impl != null) {
            impl.TaskChangePlatfromId();
        }
    }

    /**
     * 微端渠道打包，直接反编译已有的渠道微端包再改参数即可
     */
    public void TaskChannelWeiDuan() {
        if (impl != null) {
            impl.TaskChannelWeiDuan();
        }
    }
}
