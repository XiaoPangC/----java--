package com.zjwl.packagetool.module.resource.module.mergeicon.impl;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.module.resource.module.mergeicon.IMergeIcon;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.mergeicon.impl
 * @description:
 * @data: 2020-08-20
 **/
public class MergeIconImpl implements IMergeIcon {
    public static String connerDirName="icon_conner";
    public static String iconDirName="icon_compile";
    @Override
    public void MergeIcon(String pic1, String pic2, int taskType) {
        BufferedImage d = loadImageLocal(pic1);
        BufferedImage b = loadImageLocal(pic2);
        File pic1File = new File(pic1);
        String pic1FileName = pic1File.getName().substring(0, pic1File.getName().lastIndexOf("."));

        if (taskType == 0) {
            writeImageLocal(pic1File.getParent() + File.separator + "new_" + pic1File.getName(), modifyImagetogeter(d, b));
        }
        if (taskType == 1) {
            //这里是角标文件夹路径
            File pic2File = new File(pic2);
            String newIconDirName= ConfigLocalConsts.getBaseLocalPath()+"/"+ MergeIconImpl.iconDirName;
           File newIconDir= new File(newIconDirName);
            if (!new File(newIconDirName).exists()){
                newIconDir.mkdir();
            }
            writeImageLocal(newIconDirName+"/"+pic1FileName + "_"+ pic2File.getName(), modifyImagetogeter(d, b));
        }

    }

    @Override
    public String getMergeIconPath(String pic1, String pic2) {
        BufferedImage d = loadImageLocal(pic1);
        BufferedImage b = loadImageLocal(pic2);
        File pic1File = new File(pic1);
        writeImageLocal(pic1File.getParent() + File.separator + "new_" + pic1File.getName(), modifyImagetogeter(d, b));
        return pic1File.getParent() + File.separator + "new_" + pic1File.getName();
    }

    private Graphics2D g = null;

    /**
     * 导入本地图片到缓冲区
     */
    private BufferedImage loadImageLocal(String imgName) {
        try {
            return ImageIO.read(new File(imgName));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    private BufferedImage modifyImagetogeter(BufferedImage backgroundImage, BufferedImage frontImage) {

        try {
            int w = backgroundImage.getWidth();
            int h = backgroundImage.getHeight();
            Graphics2D g = backgroundImage.createGraphics();
//            g = d.createGraphics();
            //设置为透明覆盖
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, 1.0f));
            g.drawImage(frontImage, 0, 0, w, h, null);
            g.dispose();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return backgroundImage;
    }

    /**
     * 重定义图片尺寸
     *
     * @param x
     * @param y
     * @param bfi
     * @return
     */
    private BufferedImage resizeImagePng(int x, int y, BufferedImage bfi) {
        BufferedImage bufferedImage = new BufferedImage(x, y, BufferedImage.TYPE_INT_ARGB);
        bufferedImage.getGraphics().drawImage(
                bfi.getScaledInstance(x, y, Image.SCALE_SMOOTH), 0, 0, null);
        return bufferedImage;
    }

    /**
     * 生成新图片到本地
     */
    private void writeImageLocal(String newImage, BufferedImage img) {
        if (newImage != null && img != null) {
            try {
                File outputfile = new File(newImage);
                ImageIO.write(img, "png", outputfile);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }

}
