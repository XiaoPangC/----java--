package com.zjwl.packagetool.module.zip;


import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.print.ExceptionUtils;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/**
 * zip解压示例
 *
 * @author : ydfind
 * @date : 2019-06-06
 */
public class ZipApi {


    /**
     * 解压zip
     *
     * @param sourceFilename
     * @param targetDir
     * @throws IOException
     */
    public static void unZip(String sourceFilename, String targetDir,boolean delete) throws IOException {
        if (!sourceFilename.contains("\\")) {
            sourceFilename= FileUtil.getFilePath(ConfigLocalConsts.getBaseLocalPath(),sourceFilename);
        }
        if (targetDir == null) {
            targetDir = new File(sourceFilename).getParent();
        }
        FLogger.d(sourceFilename+"  "+targetDir);
        unZip(new File(sourceFilename), targetDir,delete);
    }

    /**
     * 将sourceFile解压到targetDir
     *
     * @param sourceFile
     * @param targetDir
     * @throws RuntimeException
     */
    public static void unZip(File sourceFile, String targetDir,boolean delete) throws IOException {
        long start = System.currentTimeMillis();
        if (!sourceFile.exists()) {
            PrintUtil.print("需要解压文件不存在");
            return;
//            throw new FileNotFoundException("cannot find the file = " + sourceFile.getPath());
        }
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(sourceFile,Charset.forName("GBK"));
            Enumeration<?> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = (ZipEntry) entries.nextElement();
                if (entry.isDirectory()) {
                    String dirPath = targetDir + "/" + entry.getName();
                    createDirIfNotExist(dirPath);
                } else {
                    File targetFile = new File(targetDir + "/" + entry.getName());
                    createFileIfNotExist(targetFile);
                    InputStream is = null;
                    FileOutputStream fos = null;
                    try {
                        is = zipFile.getInputStream(entry);
                        fos = new FileOutputStream(targetFile);
                        int len;
                        byte[] buf = new byte[1024];
                        while ((len = is.read(buf)) != -1) {
                            fos.write(buf, 0, len);
                        }
                    } finally {
                        try {
                            fos.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            is.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            FLogger.d("解压完成，耗时：" + (System.currentTimeMillis() - start) + " ms");

        } catch (Exception e){
            CrashUtil.writelog(e,false);
        }
        finally {
            if (zipFile != null) {
                try {
                    zipFile.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        if (delete){
            FLogger.d("删除zip");
            FileUtil.delete(sourceFile.getAbsolutePath());
        }
    }

    /**
     * 解压所需文件
     * @param sourceFile
     * @param targetDir
     * @throws IOException
     * return 是否单独的只存放文件的jar
     */
    public static boolean unZipJar(File sourceFile, String targetDir,String prefixType)  {
        long start = System.currentTimeMillis();
        if (!sourceFile.exists()) {
            PrintUtil.print("需要解压文件不存在");
            return true;
        }
        ZipFile zipFile = null;
//        FLogger.d("目前解压Jar："+sourceFile.getName());
        boolean libJar=false;
        try {
            zipFile = new ZipFile(sourceFile,Charset.forName("GBK"));
            Enumeration<?> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = (ZipEntry) entries.nextElement();
//                FLogger.d("解压文件："+entry.getName());
                //以指定文件夹开头复制进去
                if (entry.getName().startsWith(prefixType)){

                    String tarFileName=entry.getName().substring(prefixType.length());
//                    FLogger.d("需要复制的文件："+tarFileName);
                    if (tarFileName.equals("")){
                        continue;
                    }
                    if (tarFileName.endsWith("/")){
                        File file = new File(targetDir + File.separator +tarFileName );
                        if (!file.exists()) {
                            file.mkdirs();
                        }
                        continue;
                    }

                    //获取文件夹内文件复制
                    File targetFile = new File(targetDir + File.separator + entry.getName().substring(prefixType.length()-1));
//                    FLogger.d("需要从jar里面复制的文件："+targetFile.getName());
                    createFileIfNotExist(targetFile);
                    InputStream is = null;
                    FileOutputStream fos = null;
                    try {
                        is = zipFile.getInputStream(entry);
                        fos = new FileOutputStream(targetFile);
                        int len;
                        byte[] buf = new byte[1024];
                        while ((len = is.read(buf)) != -1) {
                            fos.write(buf, 0, len);
                        }
                    } finally {
                        try {
                            fos.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        try {
                            is.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    libJar=true;
                }else {
                    libJar=false;
                }

            }
        } catch (Exception e){
            CrashUtil.writelog(e,false);
        }
        finally {
            if (zipFile != null) {
                try {
                    zipFile.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return libJar;
    }
    public static void createDirIfNotExist(String path) {
        File file = new File(path);
        createDirIfNotExist(file);
    }

    public static void createDirIfNotExist(File file) {
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    public static void createFileIfNotExist(File file) throws IOException {
        createParentDirIfNotExist(file);
//        FLogger.d(file.getAbsolutePath());
        file.createNewFile();
    }

//    public static void createParentDirIfNotExist(String filename){
//        File file = new File(filename);
//        createParentDirIfNotExist(file);
//    }

    public static void createParentDirIfNotExist(File file) {
        createDirIfNotExist(file.getParentFile());
    }

    public static void writeApk(String file, String comment) {
        FLogger.d("正在写入APK:" + file + " 内容是：" + comment);
        ZipFile zipFile = null;
        ByteArrayOutputStream outputStream = null;
        RandomAccessFile accessFile = null;
        try {
            zipFile = new ZipFile(file);

            // 如果已有comment，则不进行写入操作（其实可以先擦除再写入）
            String zipComment = zipFile.getComment();
            if (zipComment != null) {
                return;
            }

            byte[] byteComment = comment.getBytes("utf-8");
            outputStream = new ByteArrayOutputStream();

            // comment内容
            outputStream.write(byteComment);
            // comment长度（方便读取）
            outputStream.write(short2Stream((short) byteComment.length));
            FLogger.d(" 内容长度是：" + byteComment.length);
            byte[] data = outputStream.toByteArray();

            accessFile = new RandomAccessFile(file, "rw");
            accessFile.seek(accessFile.length() - 2);

            // 重写comment实际长度
            accessFile.write(short2Stream((short) data.length));
            // 写入comment内容
            accessFile.write(data);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (zipFile != null) {
                    zipFile.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
                if (accessFile != null) {
                    accessFile.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static String readApk(String path) {
        FLogger.d("正在读取APK:" + path);
        byte[] bytes = null;
        try {
            File file = new File(path);
            RandomAccessFile accessFile = new RandomAccessFile(file, "r");

            // 文件最后两个字节代表了comment的长度
            bytes = new byte[2];
            accessFile.seek(accessFile.length() - 2);
            accessFile.readFully(bytes);

            int contentLength = bytes2Short(bytes, 0);

            // 获取comment信息
            bytes = new byte[contentLength];
            accessFile.seek(accessFile.length() - 2 - contentLength);
            accessFile.readFully(bytes);

            return new String(bytes, "utf-8");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static byte[] short2Stream(short data) {
        ByteBuffer buffer = ByteBuffer.allocate(2);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort(data);
        return buffer.array();
    }

    private static short bytes2Short(byte[] bytes, int offset) {
        ByteBuffer buffer = ByteBuffer.allocate(2);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(bytes[offset]);
        buffer.put(bytes[offset + 1]);
        buffer.flip();
        return buffer.getShort();
    }

}
