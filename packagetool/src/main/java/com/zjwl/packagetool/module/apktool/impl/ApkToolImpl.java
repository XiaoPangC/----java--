package com.zjwl.packagetool.module.apktool.impl;

import java.io.File;

import brut.androlib.ApkBuilder;
import brut.androlib.ApkDecoder;
import brut.androlib.Config;
import brut.directory.ExtFile;

import com.android.apksigner.ApkSignerTool;
import com.zjwl.packagetool.module.apktool.IApkTool;
import com.zjwl.packagetool.module.resource.module.yml.ApkToolYmlApi;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.StringUtil;

import static com.zjwl.packagetool.util.PrintUtil.print;

public class ApkToolImpl implements IApkTool {
    private static String apkName;
    public static String apktoolYmlApkName;

    /**
     * 解包
     */
//    public static void decompilePackage(String path) {
//        print("____开始反编译___");
//        print("解包后路径为："+ PackControlVO.getInstance().getDecompileApkPath());
//        if (!PackControlVO.getInstance().getApkPath().contains(".apk")) {
//            print("非apk文件不能进行处理");
//            return;
//        }
//        File inFile = new File(PackControlVO.getInstance().getApkPath());
//        apkName = inFile.getName();
//        //解包文件夹
//        File decompileFile;
//        if (PackControlVO.getInstance().getAssignOutPutApkPath()!=null){
//            decompileFile=new File(PackControlVO.getInstance().getAssignOutPutApkPath());
//            PackControlVO.getInstance().setDecompileApkPath(PackControlVO.getInstance().getAssignOutPutApkPath());
//        }else{
//            decompileFile=new File(PackControlVO.getInstance().getDecompileApkPath());
//        }
//        if (!decompileFile.exists()){
//            decompileFile.mkdirs();
//        }
//        ApkDecoder decoder = new ApkDecoder();
//        try {
//            decoder.setDecodeSources((short)16);
//            decoder.setForceDelete(true);
//            decoder.setFrameworkDir(ConfigLocalConsts.getLocalResPathFramework());
//            decoder.setOutDir(decompileFile);
//            decoder.setApkFile(inFile);
//            decoder.setAnalysisMode(false, false);
//            decoder.decode();
//        } catch (Exception ex) {
//            print("反编译出现异常!!!");
//            CrashUtil.writelog(ex, true);
//        }
//    }

//    public static void __repackage() {
//        /**
//         * 回编译
//         */
//        try {
//            print("____重打包开始____");
//            ApkOptions apkOptions=new ApkOptions();
//            apkOptions.frameworkFolderLocation=ConfigLocalConsts.getLocalResPathFramework();
//            apkOptions.forceBuildAll=true;
//            apkOptions.debugMode=true;
//            apkOptions.resourcesAreCompressed=true;
//            apkOptions.forceDeleteFramework=true;
//            apkOptions.noCrunch=true;
//            Androlib androlib = new Androlib(apkOptions);
//
////默认在Dist
//            androlib.build(new File(PackControlVO.getInstance().getDecompileApkPath()), null);
//            System.out.println("Repackage Done!");
//
//        } catch (Exception e) {
//            print("重打包出现异常!!!");
//            CrashUtil.writelog(e, true);
//        }
//    }

//    /**
//     * 给应用签名
//     */
//    public static void __signature() {
//
//        try {
//            print("______签名开始_______");
//            //签名文件的名称
//            File keyFile = new File(PackInfo.getInstance().getKeyStorePath());
//            String keystore_name = keyFile.getName();
//            //签名参数
//            String aliasName = PackInfo.getInstance().getKeyStoreAliasName();//signInfo[1]
//            //签名密码
//            String storePass = PackInfo.getInstance().getKeyStorePwd();//signInfo[2]
//
//            print("使用的签名文件为" + keystore_name + " aliasName:" +
//                    aliasName + " storePass:" + storePass);
//            String keystore_file_path = PackInfo.getInstance().getKeyStorePath();// fileUtils.getKey_storePath(keystore_name)
//            File keystore_file = new File(keystore_file_path);
//            if (keystore_file.exists()) {
//                print("签名文件路径为" + keystore_file_path);
//            } else {
//                print("打包工具没有此签名文件!!!");
//                System.exit(0);
//            }
//            //未签名apk的路径
//            String unsignedapk_path = PackControlVO.getInstance().getDecompileApkPath() + File.separator + "unsigned_apk" + File.separator + "unsigned.apk";
//
//            //获取当前文件包名
//            if (PackControlVO.getInstance().getApkPath()==null){
//                apkName= PackControlVO.getInstance().getDecompileApkPath().substring(PackControlVO.getInstance().getDecompileApkPath().lastIndexOf(File.separator)+1);
//            }else {
//                File inFile = new File(PackControlVO.getInstance().getApkPath());
//                apkName = inFile.getName();
//            }
//            print("当前文件包名为："+apkName);
//            //输出签名apk的目录
//            String[] apkNameStrs = apkName.split("\\.");
//            String apkNamePrefix = apkNameStrs[0];
//            String target_apk_dir = PackControlVO.getInstance().getDecompileApkPath();
//            File apkDirPath = new File(target_apk_dir);//
//
//
//            File target_apk_dir_file = new File(target_apk_dir);
//            if (target_apk_dir_file.isDirectory()) {
//                target_apk_dir_file.mkdirs();
//            }
//
//            String target_apkpath = null;
//            //如果没有指定输出目录
//            if (PackControlVO.getInstance().getApkOutPutPath() == null) {
//                File apkDirParentPath = new File(apkDirPath.getParent() + File.separator + apkNamePrefix + "_channel");
//                if (!apkDirParentPath.exists()) {
//                    apkDirParentPath.mkdirs();
//                }
//                print("没有指定输出目录为" + apkDirParentPath.getPath());
//                PackControlVO.getInstance().setApkOutPutPath(apkDirParentPath.getPath());
//            } else {
//                File apkDirParentPath = new File(PackControlVO.getInstance().getApkOutPutPath());
//                if (!apkDirParentPath.exists()) {
//                    apkDirParentPath.mkdirs();
//                    print("创建输出目录为" + apkDirParentPath.getAbsolutePath());
//
//                }
//                print("输出目录为" + PackControlVO.getInstance().getApkOutPutPath());
//            }
//
//            //输出签名apk的路径
//            if (PackControlVO.getInstance().getPlatformId().equals(0)) {
//                target_apkpath = PackControlVO.getInstance().getApkOutPutPath() + File.separator + apkNamePrefix + "_" + PackControlVO.getInstance().getPlatformName() + PackControlVO.getInstance().getPackageId() + ".apk";
//            } else {
//                target_apkpath = PackControlVO.getInstance().getApkOutPutPath() + File.separator + apkNamePrefix + "_" + PackControlVO.getInstance().getPackageId() + ".apk";
//            }
//            File apkpath = new File(target_apkpath);
//            if (apkpath.exists()) {
//                apkpath.delete();
//            }
//            print("输出包为" + target_apkpath);
//            //签名命令
//
//
//            String cmd = String.format("sign --v1-signing-enabled true --v2-signing-enabled false --ks %s --key-pass pass:%s --ks-pass pass:%s --ks-key-alias %s --out %s %s",
//                    keystore_file_path, storePass, storePass, aliasName, target_apkpath, unsignedapk_path);
//            String cut = " ";    // 分割串，此处为一个空格
//            String[] newStr = cmd.split(cut);    // 分割成数组
////            String jarsign_path = FileUtil.getTool_path("jarsigner.exe");
//            //获取系统名
//            String osName = System.getProperties().getProperty("os.name");
//            String jarsigncmd;
//            if (osName.equals("Linux")) {
//                //适配php调用
//                jarsigncmd = String.format("/usr/lib/jvm/jdk1.8.0_161/bin/jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %s -storepass %s -keypass %s -signedjar %s %s %s ", keystore_file_path, storePass, storePass, target_apkpath, unsignedapk_path, aliasName);
//            } else {
//                jarsigncmd = String.format("jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore %s -storepass %s -keypass %s -signedjar %s %s %s ", keystore_file_path, storePass, storePass, target_apkpath, unsignedapk_path, aliasName);
//            }
//
//            //系统命令
//            ExeCmdInSubProcessUtil cmdInSubProcess = new ExeCmdInSubProcessUtil();
//            cmdInSubProcess.execWindowsCmd(jarsigncmd);
//            //暂时不能用这个apksigner
////            try {
////                ApkSignerTool.main(newStr);
////            } catch (Exception e) {
////                CrashUtil.writelog(e, true);
////            }
//
//
//            //zipalign
//            //zipalign要求的包名对齐前和对齐后不能重复，所以要另设名字
//            String align_target_apkpath = PackControlVO.getInstance().getApkOutPutPath() + File.separator + "align_" + apkNamePrefix + "_" + PackControlVO.getInstance().getPlatformName() + "_" + PackControlVO.getInstance().getPackageId() + ".apk";
//
//
//            String aligncmd;
//            print("当前打包环境：" + osName);
//            if (osName.equals("Linux")) {
//                String zipalign_path = FileUtil.getTool_path("zipalign");
//
//                aligncmd = String.format("%s -f 4 %s %s", zipalign_path, target_apkpath, align_target_apkpath);
//            } else {
//                String zipalign_path = FileUtil.getTool_path("zipalign.exe");
//
//                aligncmd = String.format("%s -f 4 %s %s", zipalign_path, target_apkpath, align_target_apkpath);
//            }
//            ExeCmdInSubProcessUtil cmdInSubProcess2 = new ExeCmdInSubProcessUtil();
//
//            cmdInSubProcess2.execWindowsCmd(aligncmd);
//
//            print("______对齐完成_______");
//            //删除缓存包
//            String unSignedApkDirPath = PackControlVO.getInstance().getDecompileApkPath() + File.separator + "unsigned_apk";
//            FileUtil.deleteDirectory(unSignedApkDirPath);
//            FileUtil.delete(target_apkpath);
//
//
//            apkVerify(align_target_apkpath);
//            print("______验证完成_______");
////            print("v1签名apk优化成功！")
////            if os.path.exists(target_apkpath):
////            os.remove(target_apkpath)
////            target_apkpath = align_target_apkpath
////            //v2签名
////            //例子java - jar D:\package_tool\enviroment\decompilelib\apksigner.jar sign --ks D:\
////            package_tool\enviroment\keystore\gowan.keystore-- ks - pass pass:
////            zjwl8888-- ks - key - alias gowan_alias-- out D:\z_gowan\三国计\sgjwd_channel\aa.apk D:\
////            z_gowan\三国计\sgjwd_channel\aa.apk
////            //apksigner_path = fileUtils.getTool_path("apksigner.jar")
////            //
////            signcmd2 = "java -jar %s sign --ks %s --key-pass pass:%s --ks-pass pass:%s --ks-key-alias %s  --out %s %s" % (apksigner_path, keystore_file_path, storePass, storePass, aliasName, target_apkpath, target_apkpath)
////            exeCmdInSubProcess.exec_windows_cmd(signcmd2)
////            print("v2签名apk优化成功！")
//        } catch (Exception e) {
//            print("签名异常!!!");
//            CrashUtil.writelog(e, true);
//        }
//    }

    /**
     * 验证
     *
     * @param apkPath
     */
    public static void apkVerify(String apkPath) {
//        String cmd = String.format("sign --v1-signing-enabled true --v2-signing-enabled false --ks %s --key-pass pass:%s --ks-pass pass:%s --ks-key-alias %s --out %s %s",
//                keystore_file_path, storePass, storePass, aliasName, target_apkpath, unsignedapk_path);
//        String cut = " ";    // 分割串，此处为一个空格
//        String[] newStr = cmd.split(cut);    // 分割成数组
        String cmd = String.format("verify -v %s", apkPath);

        try {
            ApkSignerTool.main(StringUtil.getStrings(cmd));
        } catch (Exception e) {
            CrashUtil.writelog(e, true);
        }
    }



    @Override
    public void apkDecode(File apk,File decompileDir) {
        print("____开始反编译___");
        print("解包后路径为："+ decompileDir.getAbsolutePath());
        apkName = apk.getName();
        if (!apkName.contains(".apk")) {
            print("非apk文件不能进行处理");
            return;
        }
        if (!decompileDir.exists()){
            decompileDir.mkdirs();
        }


        try {
            // 创建 ExtFile 实例
            ExtFile apkFile = new ExtFile(apk);
            Config c=new Config();
//            Config c=Config.getDefaultConfig();
//            c.setDecodeResources((short)16);
            c.mForceDelete=true;
            c.mFrameworkDirectory=ConfigLocalConsts.getLocalResPathFramework();
            ApkDecoder decoder = new ApkDecoder(apkFile,c);
            decoder.decode(decompileDir);
        } catch (Exception ex) {
            print("反编译出现异常!!!");
            CrashUtil.writelog(ex, true);
        }
    }

    @Override
    public void apkBuild(File decompileDir) {
        File originalDecompileDir = decompileDir;
        /**
         * 回编译
         */
        try {
            print("____重打包开始____");

            // 检查是否存在修复后的资源目录 resapk
            File resApkDir = new File(decompileDir, "resapk");
            if (resApkDir.exists() && new File(resApkDir, "AndroidManifest.xml").exists()) {
                print("检测到修复后的资源目录 resapk，将使用该目录进行重打包: " + resApkDir.getAbsolutePath());
                decompileDir = resApkDir;
            } else {
                print("未检测到修复后的资源目录 resapk，使用原始目录: " + decompileDir.getAbsolutePath());
            }

//            ApkOptions apkOptions=new ApkOptions();
//            apkOptions.frameworkFolderLocation=ConfigLocalConsts.getLocalResPathFramework();
//            apkOptions.aaptPath="E:\\work\\sdk\\build-tools\\30.0.3\\aapt2.exe";
//            apkOptions.aaptVersion=2;
////            apkOptions.forceBuildAll=true;
////            apkOptions.debugMode=true;
////            apkOptions.resourcesAreCompressed=true;
////            apkOptions.forceDeleteFramework=true;
////            apkOptions.noCrunch=true;
//            Androlib androlib = new Androlib(apkOptions);
////            Androlib androlib = new Androlib();
////默认在Dist
//            androlib.build(decompileDir, null);
            Config c=new Config();
            c.mFrameworkDirectory=ConfigLocalConsts.getLocalResPathFramework();
            c.mAaptVersion=2;
            
            // 使用反射设置 aaptPath，避免编译错误
            String aaptPath = ConfigLocalConsts.getAapt2Path();
            print("准备设置 aaptPath: " + aaptPath);
            boolean setSuccess = false;
            try {
                java.lang.reflect.Field f = c.getClass().getDeclaredField("mAaptPath");
                f.setAccessible(true);
                f.set(c, aaptPath);
                setSuccess = true;
                print("成功通过反射设置 mAaptPath");
            } catch (Exception e) {
//                print("设置 aaptPath 失败，尝试备用字段名: " + e.getMessage());
                try {
                    java.lang.reflect.Field f = c.getClass().getDeclaredField("aaptPath");
                    f.setAccessible(true);
                    f.set(c, aaptPath);
                    setSuccess = true;
                    print("成功通过反射设置 aaptPath");
                } catch (Exception e2) {
//                    print("无法设置 aaptPath，将使用默认值: " + e2.getMessage());
                }
            }
            
            if (!setSuccess) {
                 print("警告: 无法设置 aaptPath，将使用默认值。Config 类可用字段如下:");
                 for(java.lang.reflect.Field f : c.getClass().getDeclaredFields()) {
                     print(" - " + f.getName());
                 }
            }
            
            // 创建 ApkBuilder 实例
            ApkBuilder apkBuilder = new ApkBuilder( new ExtFile(decompileDir),c);
            File outFile = new File(originalDecompileDir, "dist" + File.separator + ApkToolYmlApi.getInstance().getApktoolYmlApkName() );
            if (!outFile.getParentFile().exists()) {
                outFile.getParentFile().mkdirs();
            }
            apkBuilder.build(outFile);

            System.out.println("APK Repackage Done!");

        } catch (Exception e) {
            print("重打包出现异常!!!");
            CrashUtil.writelog(e, true);
        }
    }
}
