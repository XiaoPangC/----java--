package com.zjwl.packagetool.util;

import com.zjwl.packagetool.constant.ConfigLocalConsts;

import org.dom4j.Document;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * Create by f on 2020-08-05
 * Use for
 */
public class XmlUtils {
    /**
     * 读取xml
     * @return 返回读取到的doc
     */
    public static Document readXml(String filePath) {
        /**
         * 获取manifest
         */
        //1.创建Reader对象
        SAXReader reader = new SAXReader();
        //2.加载xml
        Document document = null;
        reader.setEncoding(ConfigLocalConsts.LOCAL_CHARSET);
        InputStreamReader inputStreamReader = null;
        try {
            //读取需要用到utf-8读取，不然写的时候会乱码，windows
            inputStreamReader = new InputStreamReader(new FileInputStream(filePath), ConfigLocalConsts.LOCAL_CHARSET);
            document = reader.read(inputStreamReader);
        } catch (Exception e) {
            CrashUtil.writelog(e, true);
            System.exit(0);
        } finally {
            try {
                inputStreamReader.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return document;
    }

    /**
     * 写入xml
     * @param filePath
     * @param document
     */
    public static void writeXml(String filePath,Document document) {
        OutputStreamWriter oStreamWriter = null;
        try {
            FileOutputStream out = new FileOutputStream(filePath);

            oStreamWriter = new OutputStreamWriter(out,ConfigLocalConsts.LOCAL_CHARSET);
            OutputFormat format = OutputFormat.createPrettyPrint();
            XMLWriter writer = new XMLWriter(oStreamWriter, format);
            writer.write(document);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                oStreamWriter.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}
