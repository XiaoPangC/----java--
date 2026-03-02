/**
 * Copyright (C), 2017-2020, 千禧游戏
 * FileName: StringUtil
 * Author: Administrator
 * Date: 2020-01-09 14:03
 * Description: 字符串工具
 * History:
 * <author> <time> <version> <desc>
 */
package com.zjwl.packagetool.util;

import com.zjwl.packagetool.util.print.FLogger;

public class StringUtil {
    /**
     * 命令行的字符串转数组
     * @param str
     * @return
     */
    public static String[] getStrings(String str){
        String cut = " ";    // 分割串，此处为一个空格
        String[] newStrs = str.split(cut);    // 分割成数组
        return newStrs;
    }
    public static String[] getStrings(String str,String spilt){
        String[] newStrs = str.split(spilt);    // 分割成数组
        return newStrs;
    }
    /**
     * 数组字符串转字符串，用，隔开
     * @param strs
     * @return
     */
    public static String Strings2String(String[] strs){
        String result="";
        for (String str:strs){
            result=result+" "+str;
        }
        result=result.substring(1);
        FLogger.d(result);
        return result;
    }
    public static String getEncoding(String str) {
        String encode = "GB2312";
        try {
            if (str.equals(new String(str.getBytes(encode), encode))) { //判断是不是GB2312
                String s = encode;
                return s; //是的话，返回“GB2312“，以下代码同理
            }
        } catch (Exception exception) {
        }
        encode = "ISO-8859-1";
        try {
            if (str.equals(new String(str.getBytes(encode), encode))) { //判断是不是ISO-8859-1
                String s1 = encode;
                return s1;
            }
        } catch (Exception exception1) {
        }
        encode = "UTF-8";
        try {
            if (str.equals(new String(str.getBytes(encode), encode))) { //判断是不是UTF-8
                String s2 = encode;
                return s2;
            }
        } catch (Exception exception2) {
        }
        encode = "GBK";
        try {
            if (str.equals(new String(str.getBytes(encode), encode))) { //判断是不是GBK
                String s3 = encode;
                return s3;
            }
        } catch (Exception exception3) {
        }
        return ""; //如果都不是，说明输入的内容不属于常见的编码格式。
    }
}
