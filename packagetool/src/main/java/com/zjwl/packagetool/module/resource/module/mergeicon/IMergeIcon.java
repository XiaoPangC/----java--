package com.zjwl.packagetool.module.resource.module.mergeicon;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.mergeicon
 * @description:
 * @data: 2020-08-20
 **/
public interface IMergeIcon {
    /**
     * 合并icon，产生新的icon图
     * @param pic1
     * @param pic2
     */
    void MergeIcon(String pic1, String pic2,int taskType);

    /**
     * 获取合并icon后的路径
     * @param pic1
     * @param pic2
     * @return
     */
    String getMergeIconPath(String pic1, String pic2);
}
