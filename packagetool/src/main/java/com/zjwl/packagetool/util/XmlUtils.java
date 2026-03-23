package com.zjwl.packagetool.util;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Document;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import java.io.File;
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
    public static String getXmlFileDebugInfo(String filePath) {
        StringBuilder sb = new StringBuilder();
        File f = new File(filePath);
        sb.append("path=").append(filePath)
                .append(", exists=").append(f.exists());
        if (f.exists()) {
            sb.append(", size=").append(f.length());
        }
        byte[] head = readHeadBytes(filePath, 64);
        if (head != null && head.length > 0) {
            sb.append(", bom=").append(detectBom(head));
            sb.append(", headHex=").append(toHex(head));
            sb.append(", firstNonWs=").append(firstNonWhitespaceByte(head));
        }
        return sb.toString();
    }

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
            String info = getXmlFileDebugInfo(filePath);
            FLogger.d("XmlUtils.readXml 解析失败: " + info);
            FLogger.Ex(e);
            CrashUtil.writelog(new Exception("XmlUtils.readXml 解析失败: " + info, e), true);
        } finally {
            if (inputStreamReader != null) {
                try {
                    inputStreamReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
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
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(filePath);

            oStreamWriter = new OutputStreamWriter(out,ConfigLocalConsts.LOCAL_CHARSET);
            OutputFormat format = OutputFormat.createPrettyPrint();
            XMLWriter writer = new XMLWriter(oStreamWriter, format);
            writer.write(document);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (oStreamWriter != null) {
                try {
                    oStreamWriter.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    private static byte[] readHeadBytes(String filePath, int maxBytes) {
        File f = new File(filePath);
        if (!f.exists() || !f.isFile() || maxBytes <= 0) {
            return null;
        }
        int len = (int) Math.min(f.length(), maxBytes);
        if (len <= 0) {
            return null;
        }
        byte[] buf = new byte[len];
        FileInputStream in = null;
        try {
            in = new FileInputStream(f);
            int read = in.read(buf);
            if (read <= 0) return null;
            if (read == buf.length) return buf;
            byte[] exact = new byte[read];
            System.arraycopy(buf, 0, exact, 0, read);
            return exact;
        } catch (Exception e) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static String detectBom(byte[] head) {
        if (head.length >= 3 && (head[0] & 0xFF) == 0xEF && (head[1] & 0xFF) == 0xBB && (head[2] & 0xFF) == 0xBF) {
            return "UTF-8 BOM (EF BB BF)";
        }
        if (head.length >= 2 && (head[0] & 0xFF) == 0xFE && (head[1] & 0xFF) == 0xFF) {
            return "UTF-16BE BOM (FE FF)";
        }
        if (head.length >= 2 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xFE) {
            return "UTF-16LE BOM (FF FE)";
        }
        return "NONE";
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 3);
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            if (i > 0) sb.append(' ');
            if (v < 16) sb.append('0');
            sb.append(Integer.toHexString(v).toUpperCase());
        }
        return sb.toString();
    }

    private static String firstNonWhitespaceByte(byte[] head) {
        int i = 0;
        if (head.length >= 3 && (head[0] & 0xFF) == 0xEF && (head[1] & 0xFF) == 0xBB && (head[2] & 0xFF) == 0xBF) {
            i = 3;
        } else if (head.length >= 2 && (head[0] & 0xFF) == 0xFE && (head[1] & 0xFF) == 0xFF) {
            i = 2;
        } else if (head.length >= 2 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xFE) {
            i = 2;
        }
        for (; i < head.length; i++) {
            int b = head[i] & 0xFF;
            if (b == 0x20 || b == 0x09 || b == 0x0A || b == 0x0D) continue;
            char c = (b >= 0x20 && b <= 0x7E) ? (char) b : '?';
            return "0x" + Integer.toHexString(b).toUpperCase() + "('" + c + "')";
        }
        return "NONE";
    }
}
