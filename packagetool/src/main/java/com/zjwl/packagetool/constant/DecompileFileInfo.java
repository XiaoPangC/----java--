package com.zjwl.packagetool.constant;

import com.zjwl.packagetool.model.PackControlVO;

import java.io.File;

/**
 * @version: V2.4.9
 * @author: 11
 * @className: DecompileFileInfo
 * @packageName: com.zjwl.packagetool.model
 * @description: 解包目录文件展示
 * @data: 2020-08-11
 **/
public class DecompileFileInfo {
    public static final String ASSETS= PackControlVO.getInstance().getDecompileApkPath()+ File.separator +"assets";
}
