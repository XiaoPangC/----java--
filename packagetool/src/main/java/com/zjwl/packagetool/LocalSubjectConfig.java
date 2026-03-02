package com.zjwl.packagetool;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PropertiesUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.TextUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.util.HashMap;
import java.util.Map;

/**
 * 主体配置，SDK写死的必须配置
 */
public class LocalSubjectConfig {
    //文件名以及配置key名
    final private static String SUBJECT_CONFIG = "SDKSubject.properties";
    final private static String APPLICATION_NAME = "application";
    final private static String KEY_STORE_PATH = "keyStorePath";
    final private static String KEY_STORE_ALIAS_NAME = "keyStoreAliasName";
    final private static String KEY_STORE_PASSWORD = "keyStorePassword";
    final private static String SDK_KEY_PARAMS = "sdkKeyParams";
    final private static String NEED_PACK_TOOL_COMMON_SDK = "needToolCommonSDK";
    final private static String SDK_PACKAGE_PATH = "sdkPackagePath";
    final private static String SDK_CHANNEL_CENTER_PATH = "sdkChannelCenterPath";
    final private static String DELETE_ALI_PAY_MANIFEST = "deleteAlipayManifest";
    final private static String SPLASH_META_NAME = "splashMetaName";
    final private static String SPLASH_CLASS_COMMON = "splashClassCommon";
    final private static String SPLASH_CLASS_CHANNEL = "splashClassChannel";

    final private static String JARSIGNER_PATH_NAME = "jarsignerLinuxPath";
    final private static String RES_ADAPTER_CLASS_NAME = "resAdapterClassName";
    final private static String SDK_CONFIG_NAME = "sdkConfigName";
    final private static String LAUNCH_CLASS = "LAUNCH_CLASS";

    final private static String SDK_CHANNEL_DIR_NAME = "sdkChannelDirName";// 打包工具的渠道文件夹名字

    //======================================================================
    // 接入渠道时候的application名
    public String applicationName;// = "com.huayang.channel.ChannelApplication";
    //是否需要放在打包工具里面的融合SDK
    public boolean needPackToolCommonSDK = false;
    //是否需要删除支付宝配置（部分渠道会检测）
    public boolean deleteAliPayManifest = false;
    //签名
    public String keyStorePath;
    public String keyStoreAliasName;
    public String keyStorePassword;
    //主体sdk的参数名称
    String[] sdkKeyParams;
    //需要配置的闪屏metadata的key名
    public String splashMetaName;
    //闪屏类路径
    public String splashClassCommon;
    public String splashClassChannel;

    public String jarsignerLinuxPath;
    public String resAdapterClassName;
    public String sdkConfigFileName;//sdk参数配置
    public String sdkPackagePath;//sdk的包名路径，识别到有就查到原包内的路径进行替换更新
    public String sdkChannelCenterPath;//sdk的包名路径，识别到有就查到原包内的路径进行替换更新
    public String sdkChannelDirName;// 打包工具的渠道文件夹名字

    //=======================================================================
    private static Map<String, String> caches;
    private LocalSubjectConfig() {
        if (SingletonHolder.localCache != null) {
            throw new RuntimeException("不允许实现多个实例");
        }
        caches = new HashMap<>();
    }

    public static LocalSubjectConfig getInstance() {
        return SingletonHolder.localCache;
    }

    private static class SingletonHolder {
        private static final LocalSubjectConfig localCache = new LocalSubjectConfig();
    }

    /**
     * 初始化配置
     */
    public void initSDKSubject() {

        String configPath =  TextUtil.isEmpty(PackControlVO.getInstance().getSdkSubjectPath())?FileUtil.getFilePath(ConfigLocalConsts.getBaseLocalPath(), SUBJECT_CONFIG): PackControlVO.getInstance().getSdkSubjectPath();//FileUtil.getFilePath(ConfigLocalConsts.getBaseLocalPath(), SUBJECT_CONFIG);

        sdkChannelDirName = PropertiesUtil.loadConfig(configPath, SDK_CHANNEL_DIR_NAME);
        FLogger.d("配置的主体路径和渠道文件夹路径为："+configPath+"  "+sdkChannelDirName);
        applicationName = PropertiesUtil.loadConfig(configPath, APPLICATION_NAME);
        keyStorePath = PropertiesUtil.loadConfig(configPath, KEY_STORE_PATH);
        keyStoreAliasName = PropertiesUtil.loadConfig(configPath, KEY_STORE_ALIAS_NAME);
        keyStorePassword = PropertiesUtil.loadConfig(configPath, KEY_STORE_PASSWORD);
        sdkKeyParams=StringUtil.getStrings(PropertiesUtil.loadConfig(configPath, SDK_KEY_PARAMS), ",");
        needPackToolCommonSDK = PropertiesUtil.loadConfig(configPath, NEED_PACK_TOOL_COMMON_SDK).equals("1")?true:false;
        deleteAliPayManifest = PropertiesUtil.loadConfig(configPath, DELETE_ALI_PAY_MANIFEST).equals("1")?true:false;
        splashMetaName = PropertiesUtil.loadConfig(configPath, SPLASH_META_NAME);
        splashClassCommon = PropertiesUtil.loadConfig(configPath, SPLASH_CLASS_COMMON);
        splashClassChannel = PropertiesUtil.loadConfig(configPath, SPLASH_CLASS_CHANNEL);


        jarsignerLinuxPath = PropertiesUtil.loadConfig(configPath, JARSIGNER_PATH_NAME);
        resAdapterClassName= PropertiesUtil.loadConfig(configPath, RES_ADAPTER_CLASS_NAME);
        sdkConfigFileName = PropertiesUtil.loadConfig(configPath, SDK_CONFIG_NAME);
        sdkPackagePath= PropertiesUtil.loadConfig(configPath, SDK_PACKAGE_PATH);
        sdkChannelCenterPath= PropertiesUtil.loadConfig(configPath, SDK_CHANNEL_CENTER_PATH);


    }



    /**
     * SDK参数信息
     *
     * @param matchStr
     * @return
     */
    public boolean matchSDKConfigData(String matchStr) {
        if (sdkKeyParams != null && sdkKeyParams.length > 0) {
            for (String key : sdkKeyParams) {
                if (matchStr.equals(key)) {
                    return true;
                }
            }
        }

        return false;

//        switch (key) {
//            case "HYG_GameId":
//            case "HYG_ChannelId":
//            case "HYG_AppKey":
//                return true;
//            default:
//                return false;
//        }
    }

    /**
     * 配置文件参数meta
     */
    public void setManifestMetaData(String key, String value) {
        caches.put(key, value);
    }

    public Map getManifestMetaData() {
        return caches;
    }
}
