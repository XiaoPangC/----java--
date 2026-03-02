package com.zjwl.packagetool.util;

import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.util
 * @description:
 * @data: 2020-08-21
 **/
public class ProcessUtil {
    /**
     * 获取当前进程号
     * @return
     */
    public static final int getProcessID() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        System.out.println(runtimeMXBean.getName());
        return Integer.valueOf(runtimeMXBean.getName().split("@")[0])
                .intValue();
    }
    /**
     * 关闭Linux进程
     * @param pid 进程的PID
     */
    public static boolean killProcessByPid(String pid){
        Process process = null;
        BufferedReader reader =null;
        String command = "";
        boolean result = false;
//        if (Platform.isWindows()) {
        command = "cmd.exe /c taskkill /PID " + pid + " /F /T ";
//        } else if (Platform.isLinux() || Platform.isAIX()) {
//            command = "kill -9 " + pid;
//        }
        try{
            //杀掉进程
            process = Runtime.getRuntime().exec(command);
            reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "utf-8"));
            String line = null;
            while((line = reader.readLine())!=null){
                FLogger.d("kill PID return info -----> "+line);
            }
            result = true;
        }catch(Exception e){
            FLogger.d("杀进程出错：", e.getMessage());
            result = false;
        }finally{
            if(process!=null){
                process.destroy();
            }
            if(reader!=null){
                try {
                    reader.close();
                } catch (IOException e) {

                }
            }
        }
        return result;
    }
    /**
     ** 通过进程id杀死进程树，下面所有的进程又会被杀死
     **/
    private static void killProcessTree(Long pid)
    {
        try {
            String cmd =getKillProcessTreeCmd(pid);
            Runtime rt =Runtime.getRuntime();
            Process killPrcess = rt.exec(cmd);
            killPrcess.waitFor();
            killPrcess.destroy();
        }catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    private static String getKillProcessTreeCmd(Long Pid)
    {
        String result = "";
        if(Pid !=null)
            result ="cmd.exe /c taskkill /PID "+Pid+" /F /T ";
        return result;
    }

}
