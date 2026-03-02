package com.zjwl.packagetool.module.tempconfig;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.util.FileUtil;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Create by f on 2020-06-05
 * Use for 输入的命令转换为字符串
 */
public class ConfigApi {
    public void String2Config(String str) {

    }

    /**
     * 查询配置
     * 默认路径 当前路径+"Data"+"Config"
     * @return
     */
    public static HashMap<String, String> queryConfig() {
        return queryConfig(ConfigLocalConsts.getLocalResPathPackageConfig());
    }

    public static HashMap<String, String> queryConfig(String path) {
        HashMap<String, String> map = new HashMap<>();
//        File file=new File(ConfigLocalConsts.getLocalResPathPackageConfig());
        ArrayList<String> list = new ArrayList<>();
        FileUtil.listAllFile(path, list);
//        if (file.isDirectory()){
        for (int i = 0; i < list.size(); i++) {
            try {
                File file = new File(list.get(i));
                FileReader fileReader = new FileReader(file);
                char[] buf = new char[1024];
                int num = 0;
                while ((num = fileReader.read(buf)) != -1) {
                    System.out.println(new String((i + ":" + file.getAbsolutePath() + " " + new String(buf, 0, num)).getBytes(), "UTF-8"));
                    map.put(i + "", new String(buf, 0, num));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        }
//        }
        return map;
    }
}
