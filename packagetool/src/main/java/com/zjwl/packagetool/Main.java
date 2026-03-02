package com.zjwl.packagetool;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.model.QxConfig;
import com.zjwl.packagetool.module.resource.module.jarsmali.impl.SmaliSplitter;
import com.zjwl.packagetool.module.zip.ZipApi;
import com.zjwl.packagetool.util.EncoderUtil;
import com.zjwl.packagetool.util.ExeCmdInSubProcessUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.module.tempconfig.ConfigApi;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.ProcessUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.print.FLogger;


import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class Main {
    private static final String HELP_PAGE_GENERAL = "help.txt";
    public static String currentConfig;
    //是否新配置，缓存到本地
    private static boolean newConfig;
    private static boolean isConsoleLine = false;

    static Scanner input = new Scanner(System.in);

    //问题：打应用宝的时候values-hdpi不会复制进去
    public static void main(String[] params) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (String str : params) {
            sb.append(" " + str);
        }
        PrintUtil.print("正在执行命令：" + sb.toString());
        File logFile = new File("order_log.txt");
        FileUtil.writeInFile(logFile.getAbsolutePath(), sb.toString() + "\n");
        if (params.length == 1 && params[0].equals("exit")) {
            PrintUtil.print("正在退出...");
            new Main().stopTask();
            return;
        }


        init();
        new Main().startTask(params);

    }

    /**
     * 初始化
     */
    private static void init() {
        //记录当前进程号到本地
        FileUtil.writeInFile(FileUtil.getFilePath(ConfigLocalConsts.getBaseLocalPath(), "ProcessId.txt"), ProcessUtil.getProcessID() + "");
    }

    /**
     * 关闭当前进程
     */
    public void stopTask() {
        ProcessUtil.killProcessByPid(FileUtil.ReadFile(FileUtil.getFilePath(ConfigLocalConsts.getBaseLocalPath(), "ProcessId.txt")));
        System.exit(0);
    }

    /**
     * 开始任务
     *
     * @param params
     */
    public void startTask(String[] params) {
        if (params.length == 0) {
            System.out.println("请选择需要打包的配置，或者使用新的配置");
            HashMap map = ConfigApi.queryConfig();
            currentConfig = input.nextLine();
            if (map.containsKey(currentConfig)) {
                params = StringUtil.getStrings((String) map.get(currentConfig));
                newConfig = false;
            } else {
                params = StringUtil.getStrings(currentConfig);
                newConfig = true;
            }
            isConsoleLine = true;
        }
        try {
            verifyConfig(params);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 验证输入的配置
     *
     * @param params
     */
    public static void verifyConfig(String[] params) throws Exception {
        if (params.length != 0 && !"--help".equals(params[0]) && !"-h".equals(params[0])) {
            if ("--version".equals(params[0])) {
                System.out.println(Version.VERSION);
            } else  if ("--split-smali".equals(params[0])) {
                //单元功能使用 分smali
//                    try {
                        //拆分smali
//                        SmaliSplitter.distributeSmaliFiles(params[params.length - 1]);
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }

            } else {
                String cmd = params[0];
                if ("package".equals(cmd)) {
                    TaskApi.getInstance().startPackageTask(Arrays.copyOfRange(params, 1, params.length));
                    /**
                     * 保存配置
                     */
                    if (isConsoleLine && newConfig) {
                        File file = new File(ConfigLocalConsts.getLocalResPathPackageConfig());
                        if (!file.exists()) {
                            file.mkdir();
                        }
                        File configTxt = new File(ConfigLocalConsts.getLocalResPathPackageConfig() + File.separator + PackControlVO.getInstance().getPlatformName() + PackInfo.getInstance().getAppName() + ".txt");
                        if (!configTxt.exists()) {
                            configTxt.createNewFile();
                        }
                        FileWriter fileWriter = new FileWriter(configTxt);
                        fileWriter.write(currentConfig);
                        fileWriter.close();
                    }
                } else if ("help".equals(cmd)) {
//                    printUsage(HELP_PAGE_GENERAL);
                } else if ("version".equals(cmd)) {
                    System.out.println(Version.VERSION);
                } else if ("unzip".equals(cmd)) {
                    TaskApi.getInstance().unZipFile(Arrays.copyOfRange(params, 1, params.length));
                    System.exit(0);
                } else if ("mergeIcon".equals(cmd)) {
                    TaskApi.getInstance().megerIcon(Arrays.copyOfRange(params, 1, params.length));
                    System.exit(0);
                } else if ("RJava".equals(cmd)) {
                    TaskApi.getInstance().RJava(params);
                    System.exit(0);
                }
//                else if ("configBuildPackage".equals(cmd)) {
//                    TaskApi.getInstance().configBuildPackage(params);
//                    System.exit(0);
//                }
                else if ("writeChannel".equals(cmd)) {
                    ZipApi.writeApk(params[1], params[2]);
//                    TaskApi.getInstance().writeApkInfo(params);
                    System.exit(0);
                } else if ("readChannel".equals(cmd)) {
                    FLogger.d("readChannel: " + ZipApi.readApk(params[1]));
//                    TaskApi.getInstance().writeApkInfo(params);
                    System.exit(0);
                } else {
                    System.out.println("当前打包配置错误，请重新输入");
                    currentConfig = input.nextLine();
                    HashMap map = ConfigApi.queryConfig();
                    if (map.containsKey(currentConfig)) {
                        params = StringUtil.getStrings((String) map.get(currentConfig));
                        newConfig = false;
                    } else {
                        params = StringUtil.getStrings(currentConfig);
                        newConfig = true;
                    }
                    verifyConfig(params);
                }
            }
        } else {
//            printUsage("help.txt");
        }
    }
}
