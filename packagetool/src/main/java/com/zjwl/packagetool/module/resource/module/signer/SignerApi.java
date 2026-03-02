package com.zjwl.packagetool.module.resource.module.signer;

import com.zjwl.packagetool.module.resource.module.signer.impl.SignerImpl;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.module.signer
 * @description:
 * @data: 2020-08-20
 **/
public class SignerApi {
    private static volatile SignerApi api;
    private SignerImpl impl = null;

    public static SignerApi getInstance() {
        if (api == null) {
            synchronized (SignerApi.class) {
                api = new SignerApi();
                SignerImpl mi = new SignerImpl();
                if ((mi instanceof ISigner)) {
                    api.impl =  mi;
                }
            }
        }
        return api;
    }
    public void signApk(String unSignedApkPath, String signedApkPath, String keyStoreFilePath, String aliasName, String storePass) {
        if (impl!=null){
            impl.signApk(unSignedApkPath,signedApkPath,keyStoreFilePath,aliasName,storePass);
        }
    }
}
