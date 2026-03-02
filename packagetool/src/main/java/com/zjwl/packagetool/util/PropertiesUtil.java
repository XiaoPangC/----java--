package com.zjwl.packagetool.util;

import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Properties;
import java.util.Set;

/**
 * Create by f on 2020-06-15
 * Use for 配置读取工具类
 */
public class PropertiesUtil {
    public static String loadConfig(String path,String key) {
        Properties properties = new Properties();
        // 使用InPutStream流读取properties文件
        BufferedReader bufferedReader;
        {
            try {
                bufferedReader = new BufferedReader(new FileReader(path));
                properties.load(bufferedReader);
            // 获取key对应的value值
               return properties.getProperty(key);
            } catch (FileNotFoundException e) {
//                e.printStackTrace();
                FLogger.d("未找到配置文件: " + path);
                return "";
            } catch (IOException e) {
                e.printStackTrace();
                FLogger.d("没有此Key:"+key);
                return "";
            }
        }
    }

    public static void setConfigValue(String path,String key,String value) {
        Properties properties = new Properties();
        // 使用InPutStream流读取properties文件
        BufferedReader bufferedReader;


            try {
                bufferedReader = new BufferedReader(new FileReader(path));
                properties.load(bufferedReader);
                // 获取key对应的value值
                properties.setProperty(key,value);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
                FLogger.d("没有此Key:"+key);
            }

        BufferedWriter bufferedWriter;
        try {
            bufferedWriter=new BufferedWriter(new FileWriter(path));
            properties.store(bufferedWriter,"储存新的参数");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static HashMap<String,String> loadAllConfig(String path) {
        Properties properties = new Properties();
        // 使用InPutStream流读取properties文件
        BufferedReader bufferedReader;
        {
            try {
                bufferedReader = new BufferedReader(new FileReader(path));
                properties.load(bufferedReader);
                Set<String> stringSet=properties.stringPropertyNames();
                HashMap<String,String> map=new HashMap<>();
                for (String name:stringSet){
                    map.put(name,properties.getProperty(name));
                }
                // 获取key对应的value值
                return map;
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                return null;
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

    }
}
