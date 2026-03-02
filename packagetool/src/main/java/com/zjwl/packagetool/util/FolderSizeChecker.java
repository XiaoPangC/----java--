package com.zjwl.packagetool.util;

import java.io.File;

public class FolderSizeChecker {
    public static long getFolderSize(File folder) {
        long length = 0;
        File[] files = folder.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    length += file.length();
                } else {
                    length += getFolderSize(file);
                }
            }
        }
        return length;
    }

    public static boolean isFolderSizeGreaterThan(File folder, int maxMB) {
        long sizeInBytes = getFolderSize(folder);
        long sizeInMB = sizeInBytes / (1024 * 1024);
        return sizeInMB > maxMB;
    }

}
