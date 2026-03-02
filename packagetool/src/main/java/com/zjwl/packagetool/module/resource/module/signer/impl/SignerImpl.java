package com.zjwl.packagetool.module.resource.module.signer.impl;

import com.android.apksigner.ApkSignerTool;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.module.signer.ISigner;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.ExeCmdInSubProcessUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.File;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static com.zjwl.packagetool.util.PrintUtil.print;

public class SignerImpl implements ISigner {
    /**
     * 应用签名
     *
     * @param unSignedApkPath  未签名包的路径
     * @param signedApkPath    签名后路径
     * @param keyStoreFilePath 签名文件路径
     * @param aliasName        别名
     * @param storePass        密码
     */
    @Override
    public void signApk(String unSignedApkPath, String signedApkPath, String keyStoreFilePath, String aliasName, String storePass) {

        try {
            print("______签名开始_______");
            //签名文件的名称
            File keyFile = new File(keyStoreFilePath);//TODO 这里可能未来做区分，填在配置文件夹内的签名文件和 自定义路径的区别
            String keystore_name = keyFile.getName();
            print("使用的签名文件路径：" + keyFile.getAbsolutePath() );
            print("使用的签名文件为" + keystore_name + " aliasName:" +
                    aliasName + " storePass:" + storePass);

//            File keystore_file = new File(keyStoreFilePath);
            if (keyFile.exists()) {
                print("签名文件路径为" + keyFile.getPath());
            } else {
                print("打包工具没有此签名文件!!!");
                System.exit(0);
            }
            keyStoreFilePath=keyFile.getPath();
            //获取系统名
            String osName = System.getProperties().getProperty("os.name");

            //判断使用的v1还是V2签名 TODO 目前渠道还不支持V3，所以命令行要写明V3 false
            if (PackInfo.getInstance().isUseV2Sign()){
                //V2先对齐再签名
                File signedFile = new File(signedApkPath);
                if (signedFile.getParentFile() != null && !signedFile.getParentFile().exists()) {
                    signedFile.getParentFile().mkdirs();
                }

                List<String> alignCmdList = new ArrayList<>();
                alignCmdList.add(ConfigLocalConsts.getZipAlignPath());
                alignCmdList.add("-f");
                alignCmdList.add("4");
                alignCmdList.add(unSignedApkPath);
                alignCmdList.add(signedApkPath);

                //系统命令
                ExeCmdInSubProcessUtil cmdInSubProcess = new ExeCmdInSubProcessUtil();
                cmdInSubProcess.execWindowsCmd(alignCmdList,true);
                print("______对齐完成_______");
                String jarsigncmd;
                if (!ConfigLocalConsts.isWindows()) {
                    //适配php调用

                    jarsigncmd = String.format("sign --ks %s --ks-key-alias %s --ks-pass pass:%s --key-pass pass:%s --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled false --out %s %s", keyStoreFilePath, aliasName,storePass, storePass, signedApkPath, signedApkPath );
                    String[] jarsigns=jarsigncmd.split(" ");
                    print(jarsigncmd);

                    ApkSignerTool.main(jarsigns);
                } else {
                    jarsigncmd = String.format(
                            "%s sign --ks %s --ks-key-alias %s --ks-pass pass:%s --key-pass pass:%s --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled false --out %s %s",
                            ConfigLocalConsts.getApkSignerPath(),
                            keyStoreFilePath,
                            aliasName,
                            storePass,
                            storePass,
                            signedApkPath,
                            signedApkPath
                    );
                    print(jarsigncmd);
                    //系统命令
                    cmdInSubProcess.execWindowsCmd(jarsigncmd,true);
                }
                print("______签名完成_______");
            }else {
                //V1签名
                String jarsigncmd;
//                if (!ConfigLocalConsts.isWindows()) {
                    //适配php调用
                    jarsigncmd = String.format("sign --ks %s --ks-key-alias %s --ks-pass pass:%s --key-pass pass:%s --v2-signing-enabled false --v3-signing-enabled false --v4-signing-enabled false --out %s %s", keyStoreFilePath, aliasName,storePass, storePass, signedApkPath, unSignedApkPath );
//                jarsigncmd = String.format("--version");
                    String[] jarsigns=jarsigncmd.split(" ");
                    print(jarsigncmd);
                    ApkSignerTool.main(jarsigns);
//                    jarsigncmd = String.format("/usr/local/java/bin/jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %s -storepass %s -keypass %s -signedjar %s %s %s ", keyStoreFilePath, storePass, storePass, signedApkPath, unSignedApkPath, aliasName);
//                } else {
//                    jarsigncmd = String.format("%s -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %s -storepass %s -keypass %s -signedjar %s %s %s ", ConfigLocalConsts.JARSIGNER, keyStoreFilePath, storePass, storePass, unSignedApkPath, unSignedApkPath, aliasName);
//                    print(jarsigncmd);
//                    //系统命令
//                    ExeCmdInSubProcessUtil cmdInSubProcess = new ExeCmdInSubProcessUtil();
//                    cmdInSubProcess.execWindowsCmd(jarsigncmd);
//                }
                print("______签名完成_______");

                //zipalign
                //zipalign要求的包名对齐前和对齐后不能重复，所以要另设名字
//            String align_target_apkpath = PackControlVO.getInstance().getApkOutPutPath() + File.separator + "align_" + apkNamePrefix + "_" + PackControlVO.getInstance().getPlatformName() + "_" + PackControlVO.getInstance().getPackageId() + ".apk";


                List<String> alignCmdList = new ArrayList<>();
                alignCmdList.add(ConfigLocalConsts.getZipAlignPath());
                alignCmdList.add("-f");
                alignCmdList.add("4");
                alignCmdList.add(signedApkPath);
                alignCmdList.add(unSignedApkPath);

                ExeCmdInSubProcessUtil cmdInSubProcess2 = new ExeCmdInSubProcessUtil();
                cmdInSubProcess2.execWindowsCmd(alignCmdList,true);

                print("______对齐完成_______");
            }
//            apkVerify(signedApkPath);
            String verifyCmd;
//            print("当前打包环境：" + osName);
            if (!ConfigLocalConsts.isWindows()) {
                verifyCmd = String.format("verify --verbose --print-certs %s",  signedApkPath);
                String[] jarsigns=verifyCmd.split(" ");
                print(verifyCmd);
                ApkSignerTool.main(jarsigns);

            } else {//apksigner verify --verbose --print-certs signed-app.apk
                List<String> verifyCmdList = new ArrayList<>();
                verifyCmdList.add(ConfigLocalConsts.getApkSignerPath());
                verifyCmdList.add("verify");
                verifyCmdList.add("--verbose");
                verifyCmdList.add("--print-certs");
                verifyCmdList.add(signedApkPath);

                ExeCmdInSubProcessUtil cmdInSubProcess2 = new ExeCmdInSubProcessUtil();
                cmdInSubProcess2.execWindowsCmd(verifyCmdList,true);
            }

            print("______验证完成_______");
//            print("v1签名apk优化成功！")
//            if os.path.exists(target_apkpath):
//            os.remove(target_apkpath)
//            target_apkpath = align_target_apkpath
//            //v2签名
//            //例子java - jar D:\package_tool\enviroment\decompilelib\apksigner.jar sign --ks D:\
//            package_tool\enviroment\keystore\gowan.keystore-- ks - pass pass:
//            zjwl8888-- ks - key - alias gowan_alias-- out D:\z_gowan\三国计\sgjwd_channel\aa.apk D:\
//            z_gowan\三国计\sgjwd_channel\aa.apk
//            //apksigner_path = fileUtils.getTool_path("apksigner.jar")
//            //
//            signcmd2 = "java -jar %s sign --ks %s --key-pass pass:%s --ks-pass pass:%s --ks-key-alias %s  --out %s %s" % (apksigner_path, keyStoreFilePath, storePass, storePass, aliasName, target_apkpath, target_apkpath)
//            exeCmdInSubProcess.exec_windows_cmd(signcmd2)
//            print("v2签名apk优化成功！")
        } catch (Exception e) {
            print("签名异常!!!");
            CrashUtil.writelog(e, true);
        }
    }

    /**
     * 验证
     *
     * @param apkPath
     */
    public void apkVerify(String apkPath) {
//        String cmd = String.format("sign --v1-signing-enabled true --v2-signing-enabled false --ks %s --key-pass pass:%s --ks-pass pass:%s --ks-key-alias %s --out %s %s",
//                keyStoreFilePath, storePass, storePass, aliasName, target_apkpath, unsignedapk_path);
//        String cut = " ";    // 分割串，此处为一个空格
//        String[] newStr = cmd.split(cut);    // 分割成数组
        String cmd = String.format("verify -v %s", apkPath);

        try {
            ApkSignerTool.main(StringUtil.getStrings(cmd));
        } catch (Exception e) {
            FLogger.d("apkVerify验证异常，验证的是manifest文件，通常是白包无配置");
//            CrashUtil.writelog(e, true);
        }
    }

    public static Key getKeyStoreKey(KeyStore ks, String keyAlias, List<char[]> passwords) throws UnrecoverableKeyException, NoSuchAlgorithmException, KeyStoreException {
        UnrecoverableKeyException lastFailure = null;
        Iterator var4 = passwords.iterator();

        while (var4.hasNext()) {
            char[] password = (char[]) var4.next();

            try {
                return ks.getKey(keyAlias, password);
            } catch (UnrecoverableKeyException var7) {
                lastFailure = var7;
            }
        }

        if (lastFailure == null) {
            throw new RuntimeException("No key passwords");
        } else {
            throw lastFailure;
        }
    }
}
