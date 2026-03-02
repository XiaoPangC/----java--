package com.zjwl.packagetool.util;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CrashUtil {
    /**
     * 打印报错日志，位置存放在与包平级的目录中。
     * @param error Exception异常
     * @param needFinish 是否需要停止打包工作
     */
    public static void writelog(Exception error, boolean needFinish) {
//        System.out.println(System.getProperty("user.dir"));//user.dir指定了当前的路径 本jar工作路径
        if (PackControlVO.getInstance().getDecompileApkPath()==null){
            PackControlVO.getInstance().setDecompileApkPath(ConfigLocalConsts.getBaseLocalPath());
        }
        File apkDir = new File(PackControlVO.getInstance().getDecompileApkPath());
//        PrintUtil.print(apkDir.getParentFile().getAbsolutePath());
        String apkParentPath = apkDir.getParentFile().getAbsolutePath();
        //创建日志文件夹
        File logDir = new File(apkParentPath + File.separator + "errorLog");
        if (!logDir.exists()) {
            logDir.mkdir();
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-mm-dd-hh-mm-ss");
        String logFileName = "errorlog-" + simpleDateFormat.format(new Date()) + ".txt";
        PrintUtil.print(logDir + File.separator + logFileName);
        File logFile = new File(logDir + File.separator + logFileName);
        if (!logFile.exists()) {
            try {
                logFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        try {
            StringWriter stringWriter = new StringWriter();
            error.printStackTrace(new PrintWriter(stringWriter, true));
            PrintUtil.print(stringWriter.getBuffer().toString());

            FileWriter fileWriter = new FileWriter(logFile, true);
//            fileWriter.write("哦豁");
//            fileWriter.flush();
//            fileWriter.write("哦豁"+stringWriter.getBuffer().toString());
//            fileWriter.flush();
//            fileWriter.close();
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            bufferedWriter.write(stringWriter.getBuffer().toString());
            bufferedWriter.newLine();
            bufferedWriter.flush();
            bufferedWriter.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (needFinish) {
            System.exit(0);
        }
    }
}
