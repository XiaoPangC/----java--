package com.zjwl.packagetool.module.resource.module.manifest.impl.server;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.module.resource.module.manifest.impl.ManifestImpl;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PropertiesUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 广告渠道打包一般只需要替换一个广告渠道SDK和替换参数，参数放在meta-inf中
 * 所属参数，广告名与上报最低限度金额
 */
public class AdvertServer {

    ManifestImpl impl;

    public AdvertServer(ManifestImpl impl) {
        this.impl = impl;
    }

    /**
     * 处理广告渠道
     */
    public void dealAdvertChannelManifest() {
        if (PackControlVO.getInstance().getAdvertName() == null) {
            return;
        }
//渠道资源路径
        FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getAdvertName());
        Map<String, String> paramsMap = new HashMap<String, String>();
        String configPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelAdvertResPath(), PackControlVO.getInstance().getAdvertName(), PlatformServer.SDK_CONFIG);
        String currentAdvert = PropertiesUtil.loadConfig(configPath, "sdk.name");
//        paramsMap.put("GOWAN_ADVERT_CHANNEL", currentAdvert);

//            switch (PackControlVO.getInstance().getAdvertName()){
//                case "GDT":
//                    paramsMap.put("GOWAN_ADVERT_CHANNEL","GDT");
//                    break;
//                case "TOUTIAO":
//                    paramsMap.put("GOWAN_ADVERT_CHANNEL","toutiao");
//                    break;
//                case "BAIDU":
//                    paramsMap.put("GOWAN_ADVERT_CHANNEL","baidu");
//                    break;
//        }

        //最小金额
        if (PackControlVO.getInstance().getAdvertMinMoney() != null) {
//            paramsMap.put("GOWAN_ADVERT_MONEY_MIN", PackControlVO.getInstance().getAdvertMinMoney());
        }
        //部分广告包需要修改配置文件
        ManifestManager.getInstance().dealManifestReplaceApplication(null);

        impl.setManifestMetas(paramsMap);

        //后台打包工具用
//        String content = "";
////        if (PackControlVO.getInstance().getPackageId()!=null) {
////            content=addStrings(content,PackControlVO.getInstance().getPackageId());
////        }
//        if (PackControlVO.getInstance().getSdkParams()!=null) {
//            for (String param:PackControlVO.getInstance().getSdkParams()){
//                content=addStrings(content,param);
//            }
//        }
//        if (content.endsWith(",")){
//            content=content.substring(0, content.length() - 1);
//        }

    }

    /**
     * 添加字符串 带空格
     *
     * @param originContent
     * @param addcontent
     * @return
     */
    private String addStrings(String originContent, String addcontent) {
        originContent = originContent + addcontent + ",";
        return originContent;
    }

    /**
     * 判断是否有配置文件
     *
     * @return
     */
    private void initsdkParam(String content) {
        try {
            File file = new File(PackControlVO.getInstance().getDecompileApkPath() + File.separator + "assets" + File.separator + "channelInfo.ini");
            if (!file.exists()) {
                file.createNewFile();
            }
            FileWriter fw = null;
            BufferedWriter bw = null;
            try {
                fw = new FileWriter(file);
                bw = new BufferedWriter(fw);
                bw.write(content);
                bw.flush();
                System.out.println("数据写入完成");
            } catch (Exception e) {
                CrashUtil.writelog(e, true);
            } finally {
                try {
                    bw.close();
                    fw.close();
                } catch (Exception e) {
                    CrashUtil.writelog(e, true);
                }
            }
        } catch (IOException e) {
            CrashUtil.writelog(e, true);
        }
    }

    public List<Integer> getPackageId(int startIdInt, int endIdInt) {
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
}
