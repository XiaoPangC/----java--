package com.zjwl.packagetool.task.build.impl.manager;

import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.PrintUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionLevel;
import net.lingala.zip4j.model.enums.CompressionMethod;

import org.apache.commons.io.FileUtils;

import static com.zjwl.packagetool.util.PrintUtil.print;

/**
 * 通过metainf改变参数的类
 *
 */
public class AddAdvertFileManager {

    // 渠道文件地址
    private static final String CHANNEL_FILE_PATH = "./channel.txt";

    private static final String CHARSET_NAME = "UTF-8";
    // 当前要打包的apk的路径
    private static String APK_PATH = "./";
    // 渠道打包后输出的apk文件夹前缀
    private static String APK_OUT_PATH_PREFIX = "./out_apk_";

    private static final String APK_SUFFIX = ".apk";

    /**
     * 从文件中读取channel
     *
     * @return
     */
    public static List<String> getChannel() {
        List<String> channelList = new ArrayList<>();
        InputStream inputStream = null;
        BufferedReader reader = null;
        try {
            inputStream = new FileInputStream(CHANNEL_FILE_PATH);
            reader = new BufferedReader(new InputStreamReader(inputStream,
                    CHARSET_NAME));
            String buffer;
            while ((buffer = reader.readLine()) != null && buffer.length() != 0) {
                System.out.println("发现已有渠道 : " + buffer);
                channelList.add(buffer);
            }
        } catch (FileNotFoundException e) {
            System.out.println("当前目录下未找到channel.txt");
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return channelList;
    }

    /**
     * 得到当前目录下的所有apk
     *
     * @param file
     * @return
     */
    public static List<String> getApk(File file) {
        List<String> apkList = new ArrayList<>();
        File[] childFiles = file.listFiles();
        for (File childFile : childFiles) {
            if (!childFile.isDirectory()
                    && childFile.getName().endsWith(APK_SUFFIX)) {
                System.out.println("发现已有apk : " + childFile.getName());
                apkList.add(childFile.getName());
            }
        }
        return apkList;
    }

    /**
     * 打包apk，解压放文件到metainf，再回到apk
     */
    public static void buildApk(String apkPath,String apkOutPutPath) {
        PrintUtil.print("正在打入广告参数");
        APK_PATH = apkPath;
        String name = APK_PATH;//apkList.get(i);
        // apk输出目录
//        APK_OUT_PATH_PREFIX = PackControlVO.getInstance().getApkOutPutPath();
        File dictionary = new File(apkOutPutPath);
        if (!dictionary.exists()) {
            dictionary.mkdir();
        }
        String channel = PackControlVO.getInstance().getPackageId();
        try {
            File file = new File(name);
            String apkName = file.getName();

            print("当前文件包名为：" + apkName);
            //输出签名apk的目录
            String[] apkNameStrs = apkName.split("\\.");
            String apkNamePrefix = apkNameStrs[0];
            // 输出的apk名字
            String outApkName = PackControlVO.getInstance().getApkOutPutPath() + File.separator + apkNamePrefix + "_" + PackControlVO.getInstance().getPackageId() + ".apk";//baseName + "_" + channel + APK_SUFFIX;
            // apk包的路径
//            String outApkFileName = dictionary.getName() + "/" + outApkName;
            PrintUtil.print("原包:"+APK_PATH+"  输出后："+outApkName);
            // 复制要打包的apk
            copy(APK_PATH, outApkName);
            System.out.println("正在打 " + channel + " 的广告分包 : " + outApkName);
            //以免多进程在同目录下操作同样的文件，先创建不同文件夹存放文件，命名规则 包id作为文件夹
            File channelFloder = new File(apkOutPutPath+File.separator+channel);
            if (!channelFloder.exists()) {
                channelFloder.mkdir();
            }
            // 在独立文件夹内创建一个channel文件
            File channelFile = new File(channelFloder.getPath()  + File.separator  +"gowanConfig.properties");
            PrintUtil.print("创建文件："+channelFloder.getPath() + File.separator   + "gowanConfig.properties");
            if (!channelFile.exists()) {
                channelFile.createNewFile();
            }
            FileWriter fileWriter = null;
            try {
                fileWriter = new FileWriter(channelFile);

                BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
                bufferedWriter.write("gowan_advert_params="+ PackControlVO.getInstance().getSdkParams());
                bufferedWriter.newLine();
                bufferedWriter.write("gowan_package_id="+ PackControlVO.getInstance().getPackageId());
                bufferedWriter.flush();
                bufferedWriter.close();
                System.out.println("正在添加到apk里面meta-inf,gowan_package_id="+ PackControlVO.getInstance().getPackageId());
                ZipFile zipFile = new ZipFile(outApkName);
                ZipParameters parameters = new ZipParameters();
                parameters
                        .setCompressionMethod(CompressionMethod.DEFLATE);
                parameters
                        .setCompressionLevel(CompressionLevel.NORMAL);
                parameters.setRootFolderNameInZip("META-INF/");
                // 在META-INF文件夹中添加channel文件
                zipFile.addFile(channelFile, parameters);
                // 删除channel文件
            } catch (IOException e) {
                e.printStackTrace();
            }
            // 删除channel文件
            channelFile.delete();
            channelFloder.delete();

//            channelFile.delete();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void setFileInZipFile(File channelFile,String channelId, String putFileName){
        FileWriter fileWriter = null;
        try {
            fileWriter = new FileWriter(channelFile);

        BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
        bufferedWriter.write("gowan_advert_params="+ PackControlVO.getInstance().getSdkParams());
        bufferedWriter.newLine();
        bufferedWriter.write("gowan_package_id="+ PackControlVO.getInstance().getPackageId());
        bufferedWriter.flush();
        bufferedWriter.close();
        System.out.println("正在添加到apk里面meta-inf,gowan_package_id="+ PackControlVO.getInstance().getPackageId());
        ZipFile zipFile = new ZipFile(putFileName);
        ZipParameters parameters = new ZipParameters();
        parameters
                .setCompressionMethod(CompressionMethod.DEFLATE);
        parameters
                .setCompressionLevel(CompressionLevel.NORMAL);
        parameters.setRootFolderNameInZip("META-INF/");
        // 在META-INF文件夹中添加channel文件
        zipFile.addFile(channelFile, parameters);
        // 删除channel文件
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void putMetaInfData(String apkPath){
        try {
            File apkFile = new File(apkPath);

            ZipFile zipFile = new ZipFile(apkPath);
            ZipParameters parameters = new ZipParameters();
            parameters
                    .setCompressionMethod(CompressionMethod.DEFLATE);
            parameters
                    .setCompressionLevel(CompressionLevel.NORMAL);
            parameters.setRootFolderNameInZip("META-INF/");
            // 创建一个channel文件
            File channelFile = new File(apkFile.getParent()  + File.separator +  "gowanConfig.properties");
            if (!channelFile.exists()) {
                channelFile.createNewFile();
            }
            FileWriter fileWriter = new FileWriter(channelFile);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            bufferedWriter.write("gowan_advert_params="+ PackControlVO.getInstance().getSdkParams());
            bufferedWriter.newLine();
            bufferedWriter.write("gowan_package_id="+ PackControlVO.getInstance().getPackageId());
            bufferedWriter.flush();
            bufferedWriter.close();

            // 在META-INF文件夹中添加channel文件
            zipFile.addFile(channelFile, parameters);
            // 删除channel文件
            channelFile.delete();
        } catch (ZipException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /**
     * 写入配置的值
     */
    public static void setFileConfig(File file, String value) {
        PrintUtil.print("正在写入配置："+value);
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            FileWriter fileWriter = new FileWriter(file);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            bufferedWriter.write(value);
            bufferedWriter.newLine();
            bufferedWriter.flush();
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * 复制文件
     *
     * @param sourceFilePath
     * @param copyFilePath
     */
    private static void copy(String sourceFilePath, String copyFilePath) {
        try {
            // 这里使用的是 common-io.jar 中的文件复制方法，比原生Java I/O API操作速度要快
            FileUtils.copyFile(new File(sourceFilePath), new File(copyFilePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    public static void main(String[] args) {
//        long preTime = System.currentTimeMillis();
//        buildApk();
//        System.out.println("多渠道打包完成，耗时 " + (System.currentTimeMillis() - preTime)/1000 + " s");
//    }

}
