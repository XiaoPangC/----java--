package com.zjwl.packagetool.module.resource.module.mergeicon;

import com.zjwl.packagetool.module.resource.module.manifest.IManifest;
import com.zjwl.packagetool.module.resource.module.mergeicon.impl.MergeIconImpl;

/**
 * Create by f on 2020-07-17
 * Use for 合并角标
 */
public class MergeIconApi {
    private static volatile MergeIconApi api;
    private MergeIconImpl impl = null;

    private MergeIconApi(){}
    public static MergeIconApi getInstance() {
        if (api == null) {
            synchronized (MergeIconApi.class) {
                api = new MergeIconApi();
                MergeIconImpl mi = new MergeIconImpl();
                if ((mi instanceof IMergeIcon)) {
                    api.impl =  mi;
                }
            }
        }
        return api;
    }
    public void MergeIcon(String pic1, String pic2,int taskType) {
        if (impl!=null){
            impl.MergeIcon(pic1,pic2,taskType);
        }
    }
    public String getMergeIconPath(String pic1, String pic2) {
        if (impl!=null){
            return impl.getMergeIconPath(pic1,pic2);
        }
        return "";
    }
}
