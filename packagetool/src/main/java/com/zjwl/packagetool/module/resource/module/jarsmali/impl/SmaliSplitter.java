package com.zjwl.packagetool.module.resource.module.jarsmali.impl;

import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.print.FLogger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SmaliSplitter {
    // 每个smali文件夹的最大方法数
    private static final int MAX_METHODS = 65000;
    
    // 缓存文件统计信息，避免重复IO
    private static final Map<String, int[]> fileStatsCache = new ConcurrentHashMap<>();

    public static void distributeSmaliFiles(String rootDirectoryPath, String keepFiles) throws IOException {
        FLogger.d("正在分割smali...");
        System.gc();
        // 清理缓存，确保新的任务重新计算（虽然一般进程生命周期不长，但保险起见）
        fileStatsCache.clear();
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        File rootDir = new File(rootDirectoryPath);

        if (!rootDir.exists() || !rootDir.isDirectory()) {
            System.out.println("Invalid root directory.");
            return;
        }
        
        // 改为只扫描一次并直接处理，避免 while(true) 的多轮全量扫描
        // 如果需要多轮（例如 smali 满了移到 smali_classes2，结果 2 也满了），
        // 可以在处理过程中动态决策，或者简单地只做一轮彻底的整理。
        // 这里保留循环结构，但优化内部逻辑，确保高效收敛。
        
        int loopCount = 0;
        while (true) {
            loopCount++;
            if (loopCount > 10) {
                System.out.println("⚠️ 达到最大循环次数，强制退出 smali 分割循环。");
                break;
            }
            
            // 1. 获取所有 smali 文件夹
            File[] smaliFolders = rootDir.listFiles(file -> file.isDirectory() && file.getName().startsWith("smali"));
            if (smaliFolders == null || smaliFolders.length == 0) break;
            
            // 排序
            Arrays.sort(smaliFolders, (f1, f2) -> {
                String n1 = f1.getName();
                String n2 = f2.getName();
                if (n1.equals("smali")) return -1;
                if (n2.equals("smali")) return 1;
                int i1 = Integer.parseInt(n1.replace("smali_classes", ""));
                int i2 = Integer.parseInt(n2.replace("smali_classes", ""));
                return Integer.compare(i1, i2);
            });

            boolean anyMoved = false;
            
            // 2. 确定溢出目标
            int maxIdx = findMaxSmaliClassesIndex(rootDir);
            int spillIndex = Math.max(2, maxIdx + 1);

            for (File folder : smaliFolders) {
                // 快速获取文件夹统计（利用并行流 + 缓存）
                List<File> allFiles = getSmaliFilesList(folder);
                if (allFiles.isEmpty()) continue;
                
                long totalMethodsFields = allFiles.parallelStream()
                        .mapToInt(f -> {
                            try {
                                int[] c = getCachedSmaliElements(f);
                                return c[0] + c[1];
                            } catch (Exception e) {
                                e.printStackTrace();
                                return 0;
                            }
                        }).sum();

                if (totalMethodsFields <= MAX_METHODS) {
                    continue;
                }

                System.out.println(">>> 开始处理超标文件夹: " + folder.getName() + " (当前: " + totalMethodsFields + " > " + MAX_METHODS + ")");
                
                // 需要迁移
                anyMoved = true;
                
                // 3. 决定哪些文件留，哪些走
                // 简单策略：顺序累加，满了就移走。
                // 优化：不需再次计算，直接复用缓存
                long currentCount = 0;
                int movedCount = 0;
                
                for (File f : allFiles) {
                    int[] c = getCachedSmaliElements(f);
                    int cost = c[0] + c[1];
                    
                    if (currentCount + cost <= MAX_METHODS) {
                        currentCount += cost;
                        continue;
                    }
                    
                    // 移动文件
                    File spillDir = ensureDir(new File(rootDir, "smali_classes" + spillIndex).getAbsolutePath());
                    String relativePath = folder.toPath().relativize(f.toPath()).toString();
                    File targetFile = new File(spillDir, relativePath);
                    ensureDir(targetFile.getParentFile().getAbsolutePath());
                    
                    Files.move(f.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    
                    // 更新缓存中的 key (path changed)
                    fileStatsCache.remove(f.getAbsolutePath());
                    fileStatsCache.put(targetFile.getAbsolutePath(), c);
                    
                    movedCount++;
                    if (movedCount % 500 == 0) {
                         System.out.println("  [进度] 已从 " + folder.getName() + " 迁移 " + movedCount + " 个文件到 smali_classes" + spillIndex + " ...");
                    }
                }
                
                System.out.println("<<< 文件夹 " + folder.getName() + " 处理完成，迁移了 " + movedCount + " 个文件。");
                
                // 如果当前溢出桶也被填满了（逻辑上，上面的循环是把多余的都扔进去，可能会让 spillIndex 也爆满）
                // 下一次循环会处理它。为了避免同一个桶被反复塞爆，如果 spillIndex 被使用了，我们让它自增
                if (movedCount > 0) {
                     // 简单检查一下 spillIndex 是否已经很大了，如果是，下次循环换下一个
                     // 这里直接自增，确保每个文件夹溢出的内容去新的桶，或者同一个桶。
                     // 原逻辑是：if (sourceFolder.getName().equals("smali_classes" + spillIndex)) spillIndex++;
                     // 我们可以保留原逻辑的意图：尽量填满前面的，但这里为了简单高效，
                     // 如果当前 folder 溢出到了 spillIndex，那么 spillIndex 可能会满。
                     // 我们不在这里做复杂判断，交给外层 while 循环的下一轮 check。
                     
                     // 但为了防止死循环（A -> B, B 满了 -> A），必须确保总是往后移动。
                     // 我们的 spillIndex = maxIdx + 1，所以总是往后。
                }
            }
            
            if (!anyMoved) {
                System.out.println("✅ Smali 文件整理完成。");
                break;
            }
            
            // 重新计算 maxIdx 以备下一轮使用
            // (其实 while 循环开头会重新算)
        }
        
        fileStatsCache.clear(); // 任务结束清理
    }

    // 获取缓存的统计信息，没有则计算
    private static int[] getCachedSmaliElements(File f) {
        String path = f.getAbsolutePath();
        if (fileStatsCache.containsKey(path)) {
            return fileStatsCache.get(path);
        }
        int[] counts = countSmaliElementsFast(f);
        fileStatsCache.put(path, counts);
        return counts;
    }

    // 优化的快速统计方法
    private static int[] countSmaliElementsFast(File smaliFile) {
        int methodCount = 0;
        int fieldCount = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(smaliFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.startsWith(".method")) {
                    methodCount++;
                } else if (line.startsWith(".field")) {
                    fieldCount++;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new int[]{methodCount, fieldCount};
    }
    
    private static List<File> getSmaliFilesList(File directory) {
        // 使用 Files.walk 替代递归，更简洁高效
        try (Stream<Path> walk = Files.walk(directory.toPath())) {
            return walk.filter(p -> p.toString().endsWith(".smali"))
                       .map(Path::toFile)
                       .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }



    /** 找到 rootDir 下现有的最大 smali_classesN 索引；若只有 smali 则返回 1 */
    private static int findMaxSmaliClassesIndex(File rootDir) {
        int max = 1;
        File[] dirs = rootDir.listFiles(File::isDirectory);
        if (dirs == null) return max;
        for (File d : dirs) {
            String n = d.getName();
            if (n.startsWith("smali_classes")) {
                try {
                    int idx = Integer.parseInt(n.substring("smali_classes".length()));
                    if (idx > max) max = idx;
                } catch (NumberFormatException ignore) {}
            } else if (n.equals("smali")) {
                max = Math.max(max, 1);
            }
        }
        return max;
    }




    /**
     * 确认文件夹是否成功创建，针对部分系统创建文件夹不生效排查日志用
     * @param path
     * @return
     */
    private static File ensureDir(String path) {
        File dir = new File(path);
        if (dir.exists()) {
            if (dir.isDirectory()) {
//                PrintUtil.print("目录已存在：" + dir.getAbsolutePath());
            } else {
                PrintUtil.print("同名文件已存在，无法创建目录：" + dir.getAbsolutePath());
                throw new RuntimeException("路径冲突: " + dir.getAbsolutePath());
            }
        } else {
            boolean ok = dir.mkdirs();
            if (!ok) {
                PrintUtil.print("创建目录失败：" + dir.getAbsolutePath());
                PrintUtil.print("父目录是否存在：" + dir.getParentFile().exists());
                PrintUtil.print("父目录是否可写：" + dir.getParentFile().canWrite());
                throw new RuntimeException("无法创建目录: " + dir.getAbsolutePath());
            } else {
//                PrintUtil.print("成功创建目录：" + dir.getAbsolutePath());
            }
        }
        return dir;
    }

}

