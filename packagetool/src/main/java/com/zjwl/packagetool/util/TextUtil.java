package com.zjwl.packagetool.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Create by Fsp on 2020-04-15
 * Use for
 */
public class TextUtil {

    public static boolean isEmpty (String str) {
        if (str==null){
            return true;
        }
        if (str.equals("")){
            return true;
        }
        if (str.equals("null")){
            return true;
        }
       return false;
    }
    /**
     * 修改文件内字符串
     * @param filePath
     * @param beforeStr
     * @param afterStr
     */
    public static void modifyTextInFile(String filePath,String beforeStr,String afterStr){
        File file=new File(filePath);
        BufferedReader bufferedReader=null;
        StringBuffer stringBuffer=new StringBuffer();
        String line=null;
        try {
            bufferedReader=new BufferedReader(new FileReader(file));
            while ((line=bufferedReader.readLine())!=null){
                if (line.contains(beforeStr)){
                    line=line.replace(beforeStr,afterStr);

                }
                stringBuffer.append(line);
            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (bufferedReader!=null){
                try {
                    bufferedReader.close();
                } catch (IOException e) {
                    bufferedReader=null;
                }
            }
        }

        BufferedWriter bufferedWriter=null;
        try {
            bufferedWriter=new BufferedWriter(new FileWriter(file));
            bufferedWriter.write(stringBuffer.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            if (bufferedWriter!=null) {
                try {
                    bufferedWriter.close();
                } catch (IOException e) {
                    bufferedWriter = null;
                }
            }
        }
    }

    /**
     * 修改文件内字符串,把所有具有beforeStr的整行替换为afterStr
     * @param filePath
     * @param beforeStr
     * @param afterStr
     */
    public static void modifyTextLineInFile(String filePath,String beforeStr,String afterStr){
        File file=new File(filePath);
        BufferedReader bufferedReader=null;
        StringBuffer stringBuffer=new StringBuffer();
        String line=null;
        try {
            bufferedReader=new BufferedReader(new FileReader(file));
            while ((line=bufferedReader.readLine())!=null){
                if (line.contains(beforeStr)){
                    stringBuffer.append(afterStr);
                    if (!afterStr.equals("")){
                        stringBuffer.append("\n");
                    }
                }else {
                    stringBuffer.append(line);
                    stringBuffer.append("\n");
                }

            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (bufferedReader!=null){
                try {
                    bufferedReader.close();
                } catch (IOException e) {
                    bufferedReader=null;
                }
            }
        }

        BufferedWriter bufferedWriter=null;
        try {
            bufferedWriter=new BufferedWriter(new FileWriter(file));
            bufferedWriter.write(stringBuffer.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            if (bufferedWriter!=null) {
                try {
                    bufferedWriter.close();
                } catch (IOException e) {
                    bufferedWriter = null;
                }
            }
        }
    }
}
