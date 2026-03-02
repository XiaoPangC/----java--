package com.zjwl.packagetool.util;

import com.android.apksigner.ApkSignerTool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class PrintUtil {

    public static void print(String str){
        System.out.println(str);

    }
    private static void printUsage(String page) {
        //报错就带行数 不然就普通
        System.out.println("hello world!" + Thread.currentThread().getStackTrace()[1].getMethodName());//调用的方法名
        System.out.println("hello world!" + Thread.currentThread().getStackTrace()[1].getClassName());//调用的类名

        System.out.println("hello world!" + Thread.currentThread().getStackTrace()[1].getLineNumber());//调用的行数
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(ApkSignerTool.class.getResourceAsStream(page), StandardCharsets.UTF_8));
            Throwable var2 = null;

            try {
                String line;
                try {
                    while((line = in.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (Throwable var8) {
                    var2 = var8;
                    throw var8;
                }
            } finally {
                in.close();

            }

        } catch (IOException var10) {
            throw new RuntimeException("Failed to read " + page + " resource");
        }
    }
}
