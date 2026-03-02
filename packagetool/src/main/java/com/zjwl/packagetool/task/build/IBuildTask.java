package com.zjwl.packagetool.task.build;

/**
 * Create by f on 2020-06-16
 * Use for
 */
public interface IBuildTask {
    /**
     * 渠道打包
     */
    void TaskChannelRePackage();

    /**
     * 华为改变assets的包Id打包
     */
    void taskMegerAPK();

    /**
     * 只修改metainf的参数解压打包
     */
    void TaskAdvertReZip();

    void TaskUpDateMainPackage();
    void TaskChangePlatfromId();
}
