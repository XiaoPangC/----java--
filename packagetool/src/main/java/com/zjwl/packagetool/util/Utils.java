/**
 * Copyright (C), 2017-2020, 千禧游戏
 * FileName: Utils
 * Author: Administrator
 * Date: 2020-01-15 17:26
 * Description: 通用特殊的工具类
 * History:
 * <author> <time> <version> <desc>
 */
package com.zjwl.packagetool.util;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionLevel;
import net.lingala.zip4j.model.enums.CompressionMethod;

import java.io.File;
import java.util.HashMap;

public class Utils {
    /**
     * 解析包前将assets的dex转移出来，防止apktool找dex解析的时候解析是不了（原因是因为dex文件加入了无效字节码做了保护）
     * @return
     */
    public static void deleteFileBeforeDecodeApk(String apkPath, String temporaryPath,String folder,String fileName){

        File channelFile = new File(apkPath  + File.separator + folder+ File.separator + fileName);

        ZipFile zipFile = new ZipFile(apkPath);
        ZipParameters parameters = new ZipParameters();
        parameters
                .setCompressionMethod(CompressionMethod.DEFLATE);
        parameters
                .setCompressionLevel(CompressionLevel.NORMAL);
        parameters.setRootFolderNameInZip(folder+"/");
        try {
            PrintUtil.print(channelFile.getPath());
            zipFile.extractFile("assets/A3AEECD8.dex", "D:\\apk\\gowan\\xfhx");
            zipFile.removeFile("assets/A3AEECD8.dex");
        } catch (ZipException e) {
            e.printStackTrace();
        }
    }
    public static String getAppPath(Class cls) {
        //检查用户传入的参数是否为空
        if (cls == null)
            throw new java.lang.IllegalArgumentException("参数不能为空！");
        ClassLoader loader = cls.getClassLoader();
        //获得类的全名，包括包名
        String clsName = cls.getName() + ".class";
        //获得传入参数所在的包
        Package pack = cls.getPackage();
        String path = "";
        //如果不是匿名包，将包名转化为路径
        if (pack != null) {
            String packName = pack.getName();
            //此处简单判定是否是Java基础类库，防止用户传入JDK内置的类库
            if (packName.startsWith("java.") || packName.startsWith("javax."))
                throw new java.lang.IllegalArgumentException("不要传送系统类！");
            //在类的名称中，去掉包名的部分，获得类的文件名
            clsName = clsName.substring(packName.length() + 1);
            //判定包名是否是简单包名，如果是，则直接将包名转换为路径，
            if (packName.indexOf(".") < 0)
                path = packName + "/";
            else {//否则按照包名的组成部分，将包名转换为路径
                int start = 0, end = 0;
                end = packName.indexOf(".");
                while (end != -1) {
                    path = path + packName.substring(start, end) + "/";
                    start = end + 1;
                    end = packName.indexOf(".", start);
                }
                path = path + packName.substring(start) + "/";
            }
        }

        //调用ClassLoader的getResource方法，传入包含路径信息的类文件名
        java.net.URL url = loader.getResource(path + clsName);
        //从URL对象中获取路径信息

        String realPath = url.getPath();
        //去掉路径信息中的协议名"file:"
        int pos = realPath.indexOf("file:");
        if (pos > -1)
            realPath = realPath.substring(pos + 5);


        //去掉路径信息最后包含类文件信息的部分，得到类所在的路径
        pos = realPath.indexOf(path + clsName);
        realPath = realPath.substring(0, pos - 1);

        //如果类文件被打包到JAR等文件中时，去掉对应的JAR等打包文件名
        if (realPath.endsWith("!"))
            realPath = realPath.substring(0, realPath.lastIndexOf("/"));


        //结果字符串可能因平台默认编码不同而不同。因此，改用 decode(String,String) 方法指定编码。
        try {
            realPath = java.net.URLDecoder.decode(realPath,  ConfigLocalConsts.LOCAL_CHARSET);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        System.out.println(realPath);
        return realPath;
    }//getAppPath定义结束
//    /**
//     * 获取sdk参数的map 含参数名和值
//     *
//     * @param params
//     * @return
//     */
//    public static HashMap<String, String> getString2Map(String params) {
//        if (params == null) {
//            return null;
//        }
////        PrintUtil.print("正在创建meta-data渠道参数");
//        String[] keys = StringUtil.getStrings(params, ",");
//        HashMap<String, String> paramsMap = new HashMap<String, String>();
//        try {
//            //读取渠道参数
//            OptionsParserUtil optionsParser = new OptionsParserUtil(PackControlVO.getInstance().getCurrentParams());
//            String optionName;
//            boolean isParser = false;
//            while ((optionName = optionsParser.nextOption()) != null) {
//                for (String key : keys) {
//                    if (key.equals(optionName)) {
//                        isParser = true;
//                        paramsMap.put(key, optionsParser.getRequiredValue(key));
//                    }
//                }
//                if (!isParser) {
//                    optionsParser.nextParamsOption();
//                }
//                isParser = false;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return paramsMap;
//
//
//    }
}
