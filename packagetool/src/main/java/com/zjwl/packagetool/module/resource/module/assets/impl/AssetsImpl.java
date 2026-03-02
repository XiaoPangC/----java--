package com.zjwl.packagetool.module.resource.module.assets.impl;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.TextUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * assets管理类
 */
public class AssetsImpl  {
    public String decompile_path;
    public String decompileAssetsPath;

    public AssetsImpl() {
        this.decompile_path = PackControlVO.getInstance().getDecompileApkPath();
        this.decompileAssetsPath = PackControlVO.getInstance().getDecompileApkPath() + File.separator + "assets";
    }

    /**
     * 设置在assets中要配置的值
     */
    public void addAssetsFileConfigValue(String fileName, String value) {
        File file = new File(decompileAssetsPath + File.separator + fileName);
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            FileWriter fileWriter = new FileWriter(file);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            bufferedWriter.write(value);
            bufferedWriter.flush();
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
    /**
     * 复制渠道assets
     */
    public void copyAssetsFile(String decompilePath,String sdkResPath) {
        String sdkAssetsPath = FileUtil.getFilePath(sdkResPath, "assets");
        String decompilePathAssets = FileUtil.getFilePath(decompilePath, "assets");

        File sdkAssets = new File(sdkAssetsPath);
        if (sdkAssets.exists()) {
            try {
                FileUtil.copyDir(sdkAssetsPath, decompilePathAssets);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    public void copySDKConfigToAssets(String originFilePath,String decompilePath) {
        if (TextUtil.isEmpty(originFilePath)){
            return;
        }
        String decompilePathAssets = FileUtil.getFilePath(decompilePath, "assets", LocalSubjectConfig.getInstance().sdkConfigFileName);
        File sdkAssets = new File(originFilePath);
        if (sdkAssets.exists()) {
            try {
                FileUtil.copyFile(originFilePath, decompilePathAssets);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    //修改ini参数
    public static void modifyIniFile(String filePath, Map<String, String> keyValues) {
        List<String> lines = new ArrayList<>();
        Set<String> keysFound = new HashSet<>();

        // 读取文件的所有行
        File file = new File(filePath);
        if (!file.exists()) {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 遍历要修改的键值对
                for (Map.Entry<String, String> entry : keyValues.entrySet()) {
                    String key = entry.getKey();
                    String newValue = entry.getValue();

                    // 检查是否为需要修改的key
                    if (line.startsWith(key + "=")) {
                        line = key + "=" + newValue; // 更新值
                        keysFound.add(key); // 记录已经找到的key
                        break;
                    }
                }
                lines.add(line); // 保存当前行
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // 对于没有找到的键值对，添加到文件内容的最后
        for (Map.Entry<String, String> entry : keyValues.entrySet()) {
            if (!keysFound.contains(entry.getKey())) {
                lines.add(entry.getKey() + "=" + entry.getValue());
            }
        }

        // 将修改后的内容写回文件
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
