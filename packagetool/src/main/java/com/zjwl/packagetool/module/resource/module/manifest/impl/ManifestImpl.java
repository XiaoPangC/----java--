package com.zjwl.packagetool.module.resource.module.manifest.impl;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.module.resource.module.manifest.IManifest;
import com.zjwl.packagetool.module.resource.module.manifest.impl.constant.OriginConfig;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.MegerManifestManager;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.module.resource.module.manifest.impl.model.OriginInfo;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.AdvertServer;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.BasePackServer;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Attribute;
import org.dom4j.Element;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.manifest.impl
 * @description: 实现类
 * @data: 2020-08-20
 **/
public class ManifestImpl implements IManifest {
    /**
     * 解包路径
     */
    public static String decompile_path;
    public static String decompileManifestPath;

    public static String decompilePackageName;
    public static boolean isLandspace = false;
    public static String gameMainActivity;//游戏主入口

    public ManifestManager manager;

    public ManifestImpl() {

    }

    /**
     * 初始化manifest配置
     */
    public void initManifest() {
        decompile_path = PackControlVO.getInstance().getDecompileApkPath();
        decompileManifestPath = PackControlVO.getInstance().getDecompileApkPath() + File.separator + "AndroidManifest.xml";
        manager = ManifestManager.getInstance();
        init();
    }
    public String getResPackageName(String path) {
        MegerManifestManager megerManifestManager=new MegerManifestManager();
        return megerManifestManager.getOriginManifestPackageName(path);
    }
    @Override
    public void setManifestMetas(Map<String, String> stringMap) {
        ManifestManager.getInstance().setManifestMetas(stringMap);
    }

    /**
     * 两个清单合并
     * @param originManifestPath
     * @param targetManifestPath
     * @param replace
     */
    @Override
    public void setManifestMergeStart(String originManifestPath, String targetManifestPath,boolean replace) {

        //四大组件处理
        MegerManifestManager componments = new MegerManifestManager();
        componments.copyComponment(originManifestPath, targetManifestPath,replace);

    }

    @Override
    public void configManifestParams() {
        //##3. 包名 应用名, icon, 版本号等gowan配置的信息修改
        BasePackServer.getInstance(this).init();

        // 渠道处理类
        PlatformServer.getInstance(this).dealPlatformChannelManifest();

        // 广告处理类
        new AdvertServer(this).dealAdvertChannelManifest();
        //暂时一个一个判断
        if (!TextUtil.isEmpty(PackControlVO.getInstance().getModuleAdsName())) {
            // 模块处理类
            PlatformServer.getInstance(this).dealModuleManifest("Ads",PackControlVO.getInstance().getModuleAdsName());
        }
        if (!TextUtil.isEmpty(PackControlVO.getInstance().getModulePayExtendName())) {
            // 模块处理类
            PlatformServer.getInstance(this).dealModuleManifest("PayExtend",PackControlVO.getInstance().getModulePayExtendName());
        }
    }

    @Override
    public void deleteSensitiveFile() {
        delAlipayFile();
    }

    /**
     * 删除支付宝
     */
    private void delAlipayFile() {
        if (!LocalSubjectConfig.getInstance().deleteAliPayManifest){
            return;
        }
        FileUtil.deleteDirectory(FileUtil.getFilePath(decompile_path, "smali", "com", "alipay"));
        FileUtil.deleteDirectory(FileUtil.getFilePath(decompile_path, "smali", "org", "json", "alipay"));
        //TODO 这里看怎么优化识别com.alipay就删
        manager.delElement("activity", "name", "com.alipay.sdk.app.H5PayActivity");
        manager.delElement("activity", "name", "com.alipay.sdk.app.H5AuthActivity");
        manager.delElement("activity", "name", "com.alipay.sdk.app.PayResultActivity");
        manager.delElement("activity", "name", "com.alipay.sdk.app.AlipayResultActivity");
        manager.delElement("activity", "name", "com.alipay.sdk.app.H5OpenAuthActivity");
        manager.delElement("activity", "name", "com.alipay.sdk.app.APayEntranceActivity");


    }

    /**
     * 初始化
     */
    private static void init() {
        //获取原包名
        decompilePackageName = ManifestManager.getInstance().elementRoot.attributeValue("package");

        if (PackInfo.getInstance().getPackageName() == null) {
            //不修改包名
            PackInfo.getInstance().setPackageName(decompilePackageName);
        }
        //通过当前主入口获取配置参数
        List<Element> elementList = ManifestManager.getInstance().elementApplication.elements("activity");
        for (Element element : elementList) {
            if (element.asXML().contains("android.intent.action.MAIN")) {
                //获取横竖屏(修复)
                //TODO 35的包没有了这个横竖屏
                Attribute attr = element.attribute("screenOrientation");
                if (attr != null) {
                    String currentOri = attr.getValue();
                    if (currentOri != null &&
                            (currentOri.contains("landscape") || currentOri.contains("sensorLandscape"))) {
                        isLandspace = true;
                    }
                }
                //获取主入口名
                gameMainActivity = element.attributeValue("name");
                FLogger.d("主界面：" + gameMainActivity);
                break;
            }
        }
        //获取原包内参数
        for (Element meta : ManifestManager.getInstance().elementApplication.elements("meta-data")) {
            if (meta.attributeValue("name").equals(OriginConfig.META_PACKAGE_ID)) {
                OriginInfo.getInstance().setOriginPackageId(meta.attributeValue("value"));
                FLogger.d("原包id" + OriginInfo.getInstance().getOriginPackageId());
            }
        }

        //通过获取到的原参数加入到配置参数中
        //1、包id
        if (PackControlVO.getInstance().getPackageId() == null) {
            PackControlVO.getInstance().setPackageId(OriginInfo.getInstance().getOriginPackageId());
        }
        //2、桌面名字
        OriginInfo.getInstance().setOriginGameName(ManifestManager.getInstance().elementApplication.attributeValue("label"));
        if (PackInfo.getInstance().getAppName() == null) {
            PackInfo.getInstance().setAppName(OriginInfo.getInstance().getOriginGameName());
        }
    }


}
