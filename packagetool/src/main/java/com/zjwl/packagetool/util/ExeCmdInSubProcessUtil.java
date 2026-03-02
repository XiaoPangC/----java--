package com.zjwl.packagetool.util;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ExeCmdInSubProcessUtil {

    public void execWindowsCmd(String cmd,boolean needLog) throws Exception {
        execWindowsCmdApi(cmd, needLog,null);
    }
    public void execWindowsCmd(String cmd, boolean needLog, File outputFile) throws Exception {
        execWindowsCmdApi(cmd, needLog,outputFile);
    }
    public void execWindowsCmd(List<String> commands, boolean needLog) throws Exception {
        execWindowsCmdApi(commands, needLog, null);
    }

    public void execWindowsCmdApi(String cmd, boolean needLog, File outputFile) throws Exception {
        List<String> commands = Arrays.asList(cmd.split(" "));
        execWindowsCmdApi(commands, needLog, outputFile);
    }

    public void execWindowsCmdApi(List<String> commands, boolean needLog, File outputFile) throws Exception {
        System.out.println("Commands: " + commands);
        ProcessBuilder builder = new ProcessBuilder(commands);
        builder.redirectErrorStream(needLog); // 合并标准输出和错误流
        // 4. 重定向输出到文件（关键！）
        if (outputFile!=null&&outputFile.exists()){
            builder.redirectOutput(outputFile); // 标准输出写入文件
        }
        Process process = builder.start();

        StreamGobbler outputGobbler = new StreamGobbler(process.getInputStream(), "OUTPUT");
        StreamGobbler errorGobbler = new StreamGobbler(process.getErrorStream(), "ERROR");

        outputGobbler.start();
        errorGobbler.start();

        System.out.println("Waiting for the process to complete...");
        int exitCode = process.waitFor();
        System.out.println("Process completed with exit code: " + exitCode);

        outputGobbler.join();
        errorGobbler.join();

        if (exitCode != 0) {
            throw new RuntimeException("Command failed with exit code: " + exitCode);
        }
    }


    public static void main(String[] args) {
        ExeCmdInSubProcessUtil cmdInSubProcess = new ExeCmdInSubProcessUtil();
        try {
            cmdInSubProcess.execWindowsCmd("cmd /c echo Hello World",true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class StreamGobbler extends Thread {
    private InputStream inputStream;
    private String type;

    public StreamGobbler(InputStream inputStream, String type) {
        this.inputStream = inputStream;
        this.type = type;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                PrintUtil.print(type + "> " + line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

