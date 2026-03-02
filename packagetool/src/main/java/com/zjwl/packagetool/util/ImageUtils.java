package com.zjwl.packagetool.util;

import com.zjwl.packagetool.util.print.FLogger;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Create by f on 2020-07-10
 * Use for
 */
public class ImageUtils {
    /**
     * 图片格式转换
//     * @param inputFormat 原格式
     * @param outputFormat 转化后的格式
     * @param src 图片地址
     *            return 图片地址
     */
    public static String ImageFormatConversion(String outputFormat,String src) {
        PrintUtil.print("图片路径："+src);
        File input = new File(src);
        if (input.getName().endsWith("png")){
            return src;
        }
        String fileName=input.getName().split("\\.")[0];

        try {

            BufferedImage bim = ImageIO.read(input);
            File output = new File(input.getParent()+File.separator+fileName+"."+outputFormat);
            ImageIO.write(bim, outputFormat, output);
            return output.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
    }
