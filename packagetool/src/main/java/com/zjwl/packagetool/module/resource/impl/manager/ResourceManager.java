package com.zjwl.packagetool.module.resource.impl.manager;

import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.XmlUtils;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Document;
import org.dom4j.Element;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.resource.impl.manager
 * @description:
 * @data: 2020-08-20
 **/
public class ResourceManager {
    /**
     * 继承渠道的application
     *
     * @param sdkApplicationSmaliFilePath 需要继承的application路径
     * @param gameSmaliFilePath           游戏的application路径
     * @param applicationName             文件内需要修改的application名
     */
    public static void addChannelApplication(String sdkApplicationSmaliFilePath, String gameSmaliFilePath, String originApplicationName,String applicationName) {
        //1、先找到是否有渠道需要继承的applicaion,获取com.gowan.commonsdk_platformsdk.AppApplication即可
        File commonAppFile = new File(gameSmaliFilePath);
        File sdkAppFile = new File(sdkApplicationSmaliFilePath);
        if (commonAppFile.exists() && sdkAppFile.exists()) {
            //有则改掉gowanApplicaion的内容继承com.gowan.commonsdk_platformsdk.AppApplication
            FileUtil.writeInFile(gameSmaliFilePath, ".class public L" + originApplicationName + ";\n" +
                    ".super L" + applicationName + ";\n" +
                    "\n" +
                    "\n" +
                    "# direct methods\n" +
                    ".method public constructor <init>()V\n" +
                    "    .locals 0\n" +
                    "\n" +
                    "    invoke-direct {p0}, L" + applicationName + ";-><init>()V\n" +
                    "\n" +
                    "    return-void\n" +
                    ".end method\n");
        }
    }

    /**
     * 配置部分渠道所需要的入口文件如，entryactivity.smali
     *
     * @param path
     * @param fixPackName 需要替换的在包里的
     */
    public static void configEntrySmali(String path, String decompileApkPath, String fixPackName, String packName) {
        //smali存放路径
        String filePath = null;
        List<String> contentList = new ArrayList<>();
        /* 读取数据 */
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(path),
                    "UTF-8"));
            String lineTxt = null;
            packName = packName.replace(".", "/");

            while ((lineTxt = br.readLine()) != null) {//数据以逗号分隔
                //获取文件所放地方
                if (lineTxt.contains(".class public L" + fixPackName + "")) {
                    String tempPackName = lineTxt.replace(".class public L" + fixPackName + "", "");
                    tempPackName = tempPackName.replace(";", "");
                    filePath = File.separator + packName + tempPackName;
                }
                if (lineTxt.contains(".class L" + fixPackName + "")) {
                    String tempPackName = lineTxt.replace(".class L" + fixPackName + "", "");
                    tempPackName = tempPackName.replace(";", "");
                    filePath = File.separator + packName + tempPackName;
                }
                //获取类型
                if (lineTxt.contains("" + fixPackName + "")) {
                    lineTxt = lineTxt.replace("" + fixPackName + "", packName);
                }


                contentList.add(lineTxt);
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        //输出在解包目录中
        File targetSmali = new File(FileUtil.getFilePath(decompileApkPath, "smali", filePath + ".smali"));
        File parentDir = new File(targetSmali.getParent());
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }
        if (!targetSmali.exists()) {
            try {
                targetSmali.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        //输出数据
        /* 输出数据 */
        try {
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(targetSmali),
                    "UTF-8"));

            for (String contentLine : contentList) {

                bw.write(contentLine);
                bw.newLine();
            }
            bw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 检查判断文件是否有改动，通过文件大小
     *
     * @param sourcePath
     * @param type
     * @return
     */
    public boolean checkFileSameUseLength(String sourcePath, String type) {
        File sourceDir = new File(sourcePath);

        if (sourceDir.exists() && sourceDir.isDirectory()) {
            //当次读取hashcode的list
//            List<String> stringList = new ArrayList<>();
            StringBuffer stringBuffer = new StringBuffer();
            String cacheStr = FileUtil.readInFile(FileUtil.getFilePath(sourcePath, "jarModifyCache.properties"));
            //没有缓存文件
            if (cacheStr == null) {
                File[] files = sourceDir.listFiles();
                for (File file : files) {

                    String sourceFile = file.getAbsolutePath();
                    if (sourceFile.endsWith(type)) {
                        stringBuffer.append(file.length() + "");
//                        stringList.add(file.hashCode()+"");
                    }

                }
                FileUtil.writeInFile(FileUtil.getFilePath(sourcePath, "jarModifyCache.properties"), stringBuffer.toString());

                return false;
            } else {
//                String[] hashCodes = cacheStr.split("\n");
//                List<String> oriStringList = Arrays.asList(hashCodes);
                File[] files = sourceDir.listFiles();
                for (File file : files) {
                    String sourceFile = file.getAbsolutePath();
                    if (sourceFile.endsWith(type)) {
                        stringBuffer.append(file.length() + "");
                    }
                }
//                FLogger.d(cacheStr);
//                FLogger.d(stringBuffer.toString());
                if (cacheStr.equals(stringBuffer.toString())) {
                    return true;
                } else {
                    FileUtil.writeInFile(FileUtil.getFilePath(sourcePath, "jarModifyCache.properties"), stringBuffer.toString());
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    /**
     * 先复制除了values之外的资源
     *
     * @param parentPath 原资源路径 res
     * @param gamePath    新资源路径 res
     * @param ignoreFile 忽略的文件路径
     * @throws IOException
     */
    public static void addResWithOutValues(String parentPath, String gamePath, String ignoreFile) throws IOException {
        FileUtil.copyDirAndIgnore(parentPath, gamePath, ignoreFile);
    }

    /**
     * 处理values的xml重复资源
     * 特殊处理：渠道的values里面有其他xml里的资源，需要额外取出来进行
     *
     * @param sdkResValuePath  原资源路径
     * @param gameResValuePath 游戏资源路径
     */
    public static void addResValueFile(String sdkResValuePath, String gameResValuePath) {
//        FileUtil.copyDirAndIgnore(resPath,FileUtil.getFilePath(decompile_path, "res"), FileUtil.getFilePath(decompile_path, "res", "values"));


        File gameResValueDir = new File(gameResValuePath);
        File sdkResValueDir = new File(sdkResValuePath);
        if (!sdkResValueDir.exists()){
            return;
        }
        //将所有values文件夹的xml， 进行sdk与游戏中的一个匹配
        List<HashMap<String, File>> gameValuesList = getListValues(gameResValueDir);
        List<HashMap<String, File>> sdkValuesList = getListValues(sdkResValueDir);
        //游戏没此文件时候直接复制过去
        if (gameValuesList==null){
            try {
                FileUtil.copyDir(sdkResValuePath, gameResValuePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }
        //剩余的sdk资源，如values-af 多语言
        List<HashMap<String, File>> sdkValuessurplusList = new ArrayList<>();
        for (HashMap<String, File> currentSdkMap : sdkValuesList) {
            for (HashMap<String, File> currentGameMap : gameValuesList) {
                for (Map.Entry<String, File> entry : currentGameMap.entrySet()) {
                    if (currentSdkMap.get(entry.getKey()) != null) {
                        FLogger.d("正在处理：key" + currentSdkMap.get(entry.getKey()).getAbsolutePath()+" name:"+entry.getValue().getAbsolutePath());
                        //合并
                        String gameSdkXml = ValuesManager.getInstance().copyValuesFileRemoveDuplicates(FileUtil.getFileNameNoSurfix(new File(String.valueOf(currentSdkMap.get(entry.getKey())))), currentSdkMap.get(entry.getKey()).getAbsolutePath(), entry.getValue().getAbsolutePath());
                        //再匹配游戏里的values
//                        ValuesManager.getInstance().dealValuesFileRemoveDuplicatesOnly(gameSdkXml, entry.getValue().getAbsolutePath());
                        sdkValuessurplusList.add(currentSdkMap);
                    }
                }
            }
        }
        //处理values.xml文件。因为values.xml可能会带着其他资源，所以要单独处理
        File[] sdkFiles = sdkResValueDir.listFiles();
        if (sdkFiles == null) return;

        // 预加载参数配置，用于后续替换文件中的占位符
        HashMap<String, String> paramsMap = null;
        try {
            paramsMap = FileUtil.loadConfig(null, null);
        } catch (Exception e) {
            FLogger.d("加载参数配置失败: " + e.getMessage());
        }

        for (File sdkValueFile : sdkFiles) {
            // 修改判断逻辑：只要是xml文件（排除public.xml）都进行处理，而不仅仅是包含value的文件
            // 这样可以支持strings.xml, colors.xml等文件的合并
            if (sdkValueFile.getName().endsWith(".xml") && !sdkValueFile.getName().contains("public")) {
                //先复制,避免重复，需要改不同的名字进去才行
                String decompileValuePath = FileUtil.getFilePath(gameResValuePath, FileUtil.getFileNameNoSurfix(sdkValueFile) + "_sdk.xml");
                try {
                    FileUtil.copyFile(sdkValueFile.getAbsolutePath(), decompileValuePath);

                    // 对复制后的文件进行参数替换 (例如 ${SDK_URL})
                    if (paramsMap != null && !paramsMap.isEmpty()) {
                        FileUtil.replaceManifestNeedReplaceNames(decompileValuePath, paramsMap, "${", "}");
                    }
                } catch (IOException e) {
                    FLogger.d(e);
                    continue;
                }

                // 获取新加入的SDK资源列表
                Document sdkDoc = ValuesManager.getInstance().parseXmlFileGetRoot(decompileValuePath);
                if (sdkDoc == null) continue;
                List<Element> sdkElements = ValuesManager.getInstance().getItemList(sdkDoc.getRootElement());

                // 遍历游戏目录下的所有XML文件（除了刚复制进去的），删除冲突资源
                File[] allGameFiles = new File(gameResValuePath).listFiles();
                if (allGameFiles != null) {
                    for (File gameFile : allGameFiles) {
                        // 跳过自己，跳过public.xml
                        if (gameFile.getAbsolutePath().equals(decompileValuePath)) continue;
                        if (gameFile.getName().contains("public")) continue;

                        Document gameDoc = ValuesManager.getInstance().parseXmlFileGetRoot(gameFile.getAbsolutePath());
                        if (gameDoc == null) continue;

                        boolean isModified = false;
                        List<Element> gameElements = ValuesManager.getInstance().getItemList(gameDoc.getRootElement());

                        // 倒序遍历以安全删除
                        for (int i = gameElements.size() - 1; i >= 0; i--) {
                            Element gameEl = gameElements.get(i);
                            String gameName = gameEl.attributeValue("name");
                            // 简化类型获取逻辑
                            String gameType = gameEl.getName();
                            if ("item".equals(gameType)) gameType = gameEl.attributeValue("type");

                            for (Element sdkEl : sdkElements) {
                                String sdkName = sdkEl.attributeValue("name");
                                String sdkType = sdkEl.getName();
                                if ("item".equals(sdkType)) sdkType = sdkEl.attributeValue("type");

                                if (gameName != null && gameName.equals(sdkName) &&
                                        gameType != null && gameType.equals(sdkType)) {
                                    // 发现冲突，删除游戏的资源（保留SDK的）
                                    gameDoc.getRootElement().remove(gameEl);
                                    isModified = true;
                                    break;
                                }
                            }
                        }

                        if (isModified) {
                            ValuesManager.getInstance().writeTargetXml(gameFile.getAbsolutePath(), gameDoc);
                        }
                    }
                }
            }
            //apktoolbuild的适合他会自动生成public的id 处理R文件的方式，通过找到缺的id, aapt2处理后获取一份新的排好的id后再拿原渠道新id 进行替换
            if (sdkValueFile.getName().contains("public")) {
                //先复制,避免重复，需要改不同的名字进去才行
                String decompileValuePath = FileUtil.getFilePath(new File(gameResValuePath).getParentFile().getParentFile().getAbsolutePath(), FileUtil.getFileNameNoSurfix(sdkValueFile) + "sdk.xml");
                try {
                    FileUtil.copyFile(sdkValueFile.getAbsolutePath(), decompileValuePath);
                } catch (IOException e) {
                    FLogger.d(e);
                }

//                ValuesManager.getInstance().dealValuesFileRemoveDuplicatesOnly(decompileValuePath, FileUtil.getFilePath(gameResValuePath,  "public.xml"));
            }
        }

        sdkValuesList.removeAll(sdkValuessurplusList);
        //剩余不同的资源直接复制
        for (HashMap<String, File> currentSdkMap : sdkValuesList) {
            for (Map.Entry<String, File> entry : currentSdkMap.entrySet()) {
                if (entry.getValue().getName().contains("value") || entry.getValue().getName().contains("public")) {
                    continue;
                }
                //先复制到解包目录中
                String decompileValuePath = FileUtil.getFilePath(gameResValuePath, entry.getValue().getName());
                try {
                    FileUtil.copyFile(entry.getValue().getAbsolutePath(), decompileValuePath);
                } catch (IOException e) {
                    FLogger.d(e);
                }
            }

        }

    }

    /**
     * 遍历文件获取非values.xml的文件list
     *
     * @return
     */
    private static List<HashMap<String, File>> getListValues(File dirs) {
        if (!dirs.exists()){
            return null;
        }
        List<HashMap<String, File>> valuesList = new ArrayList<>();
        File[] files = dirs.listFiles();
        if (files == null) {
            return valuesList;
        }
        //遍历所需要特殊处理的资源名
        for (File gameValueFile : files) {
            if (gameValueFile == null || !gameValueFile.isFile()) {
                continue;
            }
            String fileName = gameValueFile.getName();
            if (fileName == null || fileName.isEmpty()) {
                continue;
            }
            if (fileName.startsWith(".")) {
                continue;
            }
            if (!fileName.endsWith(".xml")) {
                continue;
            }
            if (gameValueFile.getName().contains("value") || gameValueFile.getName().contains("public")) {
                continue;
            }
            //读取文件里面的属性是什么类型
            FLogger.d("getListValues 解析values文件: " + gameValueFile.getAbsolutePath());
            Document document = XmlUtils.readXml(gameValueFile.getAbsolutePath());
            if (document == null) {
                continue;
            }
            if (document.getRootElement().elements().size() != 0) {
                Element element = document.getRootElement().elements().get(0);
                String xmlType = element.getName();
                //因为属性不一定都是类别开头，有可能是item，item里面的type才是这份资源文件的类别，所以有多一种情况
                if (xmlType.equals("item")){
                    xmlType=element.attributeValue("type");
                }
//                FLogger.d("资源文件xml类型:" + xmlType);
                HashMap<String, File> gameValuesMap = new HashMap<>();
                gameValuesMap.put(xmlType, gameValueFile);
                valuesList.add(gameValuesMap);
            }
        }
        return valuesList;
    }

    /**
     * 检查判断文件是否有改动，通过最后修改时间
     *
     * @param sourcePath
     * @param type
     * @return
     */
    public boolean checkFileSame(String sourcePath, String type) {
        File sourceDir = new File(sourcePath);

        if (sourceDir.exists() && sourceDir.isDirectory()) {
            //当次读取hashcode的list
//            List<String> stringList = new ArrayList<>();
            StringBuffer stringBuffer = new StringBuffer();
            String cacheStr = FileUtil.readInFile(FileUtil.getFilePath(sourcePath, "jarMd5Cache.properties"));
            //没有缓存文件
            if (cacheStr == null) {
                File[] files = sourceDir.listFiles();
                for (File file : files) {

                    String sourceFile = file.getAbsolutePath();
                    if (sourceFile.endsWith(type)) {
                        stringBuffer.append(file.lastModified() / 1000 + "");
//                        stringList.add(file.hashCode()+"");
                    }

                }
                FileUtil.writeInFile(FileUtil.getFilePath(sourcePath, "jarMd5Cache.properties"), stringBuffer.toString());

                return false;
            } else {
//                String[] hashCodes = cacheStr.split("\n");
//                List<String> oriStringList = Arrays.asList(hashCodes);
                File[] files = sourceDir.listFiles();
                for (File file : files) {
                    String sourceFile = file.getAbsolutePath();
                    if (sourceFile.endsWith(type)) {
                        stringBuffer.append(file.lastModified() / 1000 + "");
                    }
                }
//                FLogger.d(cacheStr);
//                FLogger.d(stringBuffer.toString());
                if (cacheStr.equals(stringBuffer.toString())) {
                    return true;
                } else {
                    FileUtil.writeInFile(FileUtil.getFilePath(sourcePath, "jarMd5Cache.properties"), stringBuffer.toString());
                    return false;
                }
            }
        } else {
            return false;
        }
    }
    /**
     * 递归遍历目录，修改所有 colors.xml 文件
     * @param directory 起始目录
     */
    public static void modifyAllColorsXmlFiles(File directory) {
        if (!directory.exists() || !directory.isDirectory()) {
            System.err.println("目录不存在或不是文件夹: " + directory.getAbsolutePath());
            return;
        }
        System.gc();
        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                modifyAllColorsXmlFiles(file); // 递归子目录
            } else if (file.getName().equals("colors.xml")) {
                FLogger.d("处理目标文件："+file.getAbsolutePath());
                replaceAndroidColorReferences(file); // 处理目标文件
            }
        }
    }

    /**
     * 替换单个文件中的 @android:color 为 @*android:color
     * @param file 目标文件
     */
    private static void replaceAndroidColorReferences(File file) {
        // 1. 使用临时文件（避免直接修改原文件）
        File tempFile = new File(file.getParent(), file.getName() + ".tmp");

        // 2. 使用 try-with-resources 确保流关闭
        try (
                BufferedReader reader = new BufferedReader(new FileReader(file));
                BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))
        ) {
            String line;
            boolean modified = false;
            while ((line = reader.readLine()) != null) {
                if (line.contains("@android:color")) {
                    line = line.replace("@android:color", "@*android:color");
                    modified = true;
                }
                writer.write(line + System.lineSeparator());
            }

            // 3. 只有修改成功时才替换原文件
            if (modified) {
                // 显式关闭流（确保文件未被占用）
                reader.close();
                writer.close();

                // 删除原文件后重命名临时文件
                if (file.delete()) {
                    if (!tempFile.renameTo(file)) {
                        throw new IOException("重命名临时文件失败");
                    }
                    System.out.println("成功修改: " + file.getAbsolutePath());
                } else {
                    throw new IOException("删除原文件失败");
                }
            }
        } catch (IOException e) {
            System.err.println("处理文件失败: " + file.getAbsolutePath() + " - " + e.getMessage());
        } finally {
            // 4. 确保临时文件被清理
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
