package com.zjwl.packagetool.module.resource;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.module.resource.module.jarsmali.impl.SmaliImpl;
import com.zjwl.packagetool.module.resource.module.jni.JniSoApi;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.module.resource.constant.ResConstant;
import com.zjwl.packagetool.module.resource.impl.ResourceImpl;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.module.manifest.IManifest;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Create by Fsp on 2020-04-15
 * Use for 工具复制资源文件模块
 */
public class ResourceApi {
    public String decompile_path;
    public PackControlVO entryModel;
    private static volatile ResourceApi api;
    private ResourceImpl impl = null;

    public static ResourceApi getInstance() {
        if (api == null) {
            synchronized (ResourceApi.class) {
                api = new ResourceApi();
                ResourceImpl ml = new ResourceImpl();
                if ((ml instanceof IResource)) {
                    api.impl = ml;
                }
            }
        }
        return api;
    }

    public ResourceApi() {
        this.decompile_path = PackControlVO.getInstance().getDecompileApkPath();
        entryModel = PackControlVO.getInstance();
    }

    /**
     * 复制模块化的Sdk
     */
    public void addModuleRes() {
        //暂时一个一个判断
        if (!TextUtil.isEmpty(PackControlVO.getInstance().getModuleAdsName())) {
            if (impl != null) {
                impl.addModuleRes("Ads",PackControlVO.getInstance().getModuleAdsName());
            }
        }
        if (!TextUtil.isEmpty(PackControlVO.getInstance().getModulePayExtendName())) {
            if (impl != null) {
                impl.addModuleRes("PayExtend",PackControlVO.getInstance().getModulePayExtendName());
            }
        }
    }


    /**
     * 复制广告Sdk
     */
    public void addAdvertRes() {
        if (PackControlVO.getInstance().getAdvertName() == null) {
            return;
        }
        if (impl != null) {
            impl.addAdvertRes(PackControlVO.getInstance().getAdvertName());
        }
    }

    /**
     * 处理渠道sdk资源
     */
    public void addPlatromRes() {
        if (PackControlVO.getInstance().getPlatformName() == null) {
            return;
        }
        PrintUtil.print("正在处理渠道sdk资源");
        if (impl != null) {
            impl.addPlatromRes(PackControlVO.getInstance().getPlatformName());
        }

    }
    public void mergeResAll(String readyCopyDirPath) {
        PrintUtil.print("正在合并资源，资源路径："+readyCopyDirPath);
        if (impl != null) {
            impl.mergeResAll(decompile_path,readyCopyDirPath);
        }

    }
    public void buildAAPT2() {
        if (impl != null) {
            impl.aapt2ChangeIds();
        }
    }
    /**
     * 处理融合sdk资源
     */
    public void addCommonSdkRes() {
        if (impl != null) {
            impl.addCommonSdkRes();
        }
    }

    /**
     * 复制Gowansdk资源
     */
    public void addBaseGowanSDKRes() {
        PrintUtil.print("处理母包Gowansdk资源");
        if (impl != null) {
            impl.addBaseGowanSDKRes();
        }
    }


}
