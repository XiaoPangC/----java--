package com.zjwl.packagetool.util;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.module.resource.module.manifest.impl.server.PlatformServer;
import com.zjwl.packagetool.util.print.FLogger;

import org.apache.commons.lang3.StringUtils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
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
import java.io.PrintWriter;
import java.nio.channels.FileChannel;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileUtil {
    public static String getTool_path(String fileName) {
        File toolPathDir = new File(System.getProperty("user.dir") + File.separator + "tool");
        if (toolPathDir.exists()) {
            File toolFile = new File(toolPathDir.getPath() + File.separator + fileName);
            return toolFile.getPath();
        }

        return "null";
    }

    /**
     * 获取只有文件名无后缀
     *
     * @param file
     * @return
     */
    public static String getFileNameNoSurfix(File file) {
        return file.getName().split("\\.")[0];
    }

    /**
     * 是否存在文件
     *
     * @param pathName
     * @return
     */
    public static boolean getFileExist(String pathName) {
        File file = new File(pathName);
        return file.exists();
    }
    public static boolean containsSubDirectory(String rootDir, String subDir) throws IOException {
        Path rootPath = Paths.get(rootDir);
        Path subPath = Paths.get(subDir);
        AtomicBoolean found = new AtomicBoolean(false);

        Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                if (dir.endsWith(subPath)) {
                    found.set(true);
                    return FileVisitResult.TERMINATE;
                }
                return FileVisitResult.CONTINUE;
            }
        });

        return found.get();
    }

    /**
     * 获取文件路径
     *
     * @param fileName
     * @return
     */
    public static String getFilePath(String pathName, String... fileName) {
        String dirPathForm = "";
        for (int i = 0; i < fileName.length; i++) {
            dirPathForm += File.separator + fileName[i];
        }
        return pathName + dirPathForm;
    }

    public static String getClassFilePath(String pathName, String classPath) {
        String dirPathForm = "";
        if (classPath.contains(".")) {
            dirPathForm = classPath.replace(".", File.separator);
        }
        return pathName + File.separator + dirPathForm;
    }

    /**
     * 获取有文件后缀的路径
     *
     * @param pathName
     * @param fileName
     * @return
     */
    public static String getSuffixFilePath(String pathName, String suffix, String... fileName) {
        String dirPathForm = "";
        for (int i = 0; i < fileName.length; i++) {
            if (fileName[i].contains(".")) {
                fileName[i] = fileName[i].replace(".", File.separator);
            }
            dirPathForm += File.separator + fileName[i];
        }
        if (!TextUtil.isEmpty(suffix)) {
            dirPathForm += suffix;
        }
        return pathName + dirPathForm;
    }

    /**
     * 展示整个文件夹文件
     * <p>
     * 返回每个文件的路径
     *
     * @param path
     */
    public static ArrayList<String> listAllFile(String path, ArrayList<String> oriList) {

        File file = new File(path);
        if (!file.exists()) {
            PrintUtil.print("不存在文件：" + path);
            return null;
        }        //文件名称列表
        String[] filePath = file.list();
        for (int i = 0; i < filePath.length; i++) {
            if ((new File(path + file.separator + filePath[i])).isDirectory()) {
                listAllFile(path + file.separator + filePath[i], oriList);
            }
            if (new File(path + file.separator + filePath[i]).isFile()) {
                oriList.add(new File(path + file.separator + filePath[i]).getAbsolutePath());
            }
        }
        return oriList;
    }

    /**
     * 展示整个文件夹的文件夹
     * <p>
     * 返回每个文件夹的路径
     *
     * @param path
     */
    public static ArrayList<File> listAllDirectory(String path, String condition) {
        ArrayList<File> oriList = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            PrintUtil.print("不存在文件：" + path);
            return null;
        }
        //文件名称列表
        String[] filePath = file.list();
        for (int i = 0; i < filePath.length; i++) {
            File currentFile = new File(path + file.separator + filePath[i]);
            if ((currentFile).isDirectory() && currentFile.getName().contains(condition)) {
                oriList.add(currentFile);
            }

        }
        return oriList;
    }

    /**
     * 复制整个文件夹
     *
     * @param oldPath
     * @param newPath
     * @throws IOException
     */
    public static void copyDir(String oldPath, String newPath) throws IOException {

        File file = new File(oldPath);
        if (!file.exists()) {
            PrintUtil.print("不存在文件：" + oldPath);
            return;
        }        //文件名称列表
        String[] filePath = file.list();

        if (!(new File(newPath)).exists()) {
            (new File(newPath)).mkdirs();
        }

        for (int i = 0; i < filePath.length; i++) {
            if ((new File(oldPath + file.separator + filePath[i])).isDirectory()) {
                copyDir(oldPath + file.separator + filePath[i], newPath + file.separator + filePath[i]);
            }

            if (new File(oldPath + file.separator + filePath[i]).isFile()) {
                copyFile(oldPath + file.separator + filePath[i], newPath + file.separator + filePath[i]);
            }

        }
    }
    public static void moveFolder(File source, File destination) throws IOException {
        File destFolder = new File(destination, source.getName());
        if (!destFolder.exists()) {
            destFolder.mkdir();
        }
        System.out.println("Moved folder " + source.getName() + " to " + destination.getName());
        FileUtil.copyDir(source.getAbsolutePath(), destFolder.getAbsolutePath());
        FileUtil.deleteDirectory(source.getAbsolutePath());
    }
    public static void copyDirForFileList(String oldPath, String newPath, ArrayList list) throws IOException {
        File file = new File(oldPath);
        if (!file.exists()) {
            PrintUtil.print("不存在文件：" + oldPath);
            return;
        }        //文件名称列表
        String[] filePath = file.list();

        if (!(new File(newPath)).exists()) {
            (new File(newPath)).mkdirs();
        }
        for (int i = 0; i < filePath.length; i++) {
            if ((new File(oldPath + file.separator + filePath[i])).isDirectory()) {
                copyDirForFileList(oldPath + file.separator + filePath[i], newPath + file.separator + filePath[i],list);
            }

            if (new File(oldPath + file.separator + filePath[i]).isFile()) {
                list.add(newPath + file.separator + filePath[i]);
                copyFile(oldPath + file.separator + filePath[i], newPath + file.separator + filePath[i]);
            }

        }
    }

    /**
     * 复制整个文件夹
     *
     * @param oldPath
     * @param newPath
     * @param ignorePath 忽略的文件
     * @throws IOException
     */
    public static void copyDirAndIgnore(String oldPath, String newPath, String ignorePath) throws IOException {

        File file = new File(oldPath);
        if (!file.exists()) {
            PrintUtil.print("不存在文件：" + oldPath);
            return;
        }        //文件名称列表
        String[] filePath = file.list();

        if (!(new File(newPath)).exists()) {
            (new File(newPath)).mkdir();
        }

        for (int i = 0; i < filePath.length; i++) {
            //指定路径不复制过去
            if ((oldPath + file.separator + filePath[i]).contains(ignorePath)) {
//                PrintUtil.print("当前准备忽略的文件路径:"+oldPath + file.separator + filePath[i]);
                continue;
            }
            if ((new File(oldPath + file.separator + filePath[i])).isDirectory()) {
                copyDir(oldPath + file.separator + filePath[i], newPath + file.separator + filePath[i]);
            }

            if (new File(oldPath + file.separator + filePath[i]).isFile()) {
                copyFile(oldPath + file.separator + filePath[i], newPath + file.separator + filePath[i]);
            }

        }
        PrintUtil.print("在复制sdk资源非values文件完成");
    }

    /**
     * 复制文件（覆盖）
     *
     * @param src  文件的源路径
     * @param dest 文件的目标路径
     * @throws IOException 　　　　支持中文处理，并且可以复制多种类型，比如txt，xml，jpg，doc等多种格式
     */
    public static void copyFile(String src, String dest) throws IOException {
        FileChannel inChannel = null;
        FileChannel outChannel = null;
        FileInputStream in = new FileInputStream(new File(src));
        File file = new File(dest);
        if (!file.exists()) {//如果没有创建
            file.createNewFile();
        } else {
            // 如果目标文件存在，而且复制时允许覆盖。
            // 删除已存在的目标文件，无论目标文件是目录还是单个文件
            if (!FileUtil.delete(dest)) {
            }
        }
        FileOutputStream out = new FileOutputStream(file);
        //利用文件通道(FileChannel)来实现，可以节省1/3的时间。
        inChannel = in.getChannel();//得到对应的文件通道
        outChannel = out.getChannel();//得到对应的文件通道
        inChannel.transferTo(0, inChannel.size(), outChannel);//连接两个通道，并且从in通道读取，然后写入out通道
        in.close();
        out.close();
        inChannel.close();
        outChannel.close();
    }


    /**
     * 复制文件
     *
     * @param src  文件的源路径
     * @param dest 文件的目标路径
     * @throws IOException 　　　　支持中文处理，并且可以复制多种类型，比如txt，xml，jpg，doc等多种格式
     */
    public static void copyImage(String src, String dest) throws IOException {
// 打开输入流
        FileInputStream fis = new FileInputStream(src);
        // 打开输出流
        FileOutputStream fos = new FileOutputStream(dest);

        // 读取和写入信息
        int len = 0;
        while ((len = fis.read()) != -1) {
            fos.write(len);
        }

        // 关闭流  先开后关  后开先关
        fos.close(); // 后开先关
        fis.close(); // 先开后关
    }

    public static void copyQuickFile(String src, String dest) throws Exception {
        //read(char[] cbuf, int off, int len) 将字符读入数组的一部分。
        FileInputStream fis = new FileInputStream(new File(src));
        File newFile = new File(dest);
        //先添加 上层文件夹
        if (newFile.getParent() != null && !new
                File(newFile.getParent()).exists()) {
            new File(newFile.getParent()).mkdirs();
        }

        if (!newFile.exists()) {//如果没有创建
            newFile.createNewFile();
        } else {
        }
        FileOutputStream fos = new FileOutputStream(newFile);
        BufferedInputStream bis = new BufferedInputStream(fis);
        BufferedOutputStream bos = new BufferedOutputStream(fos);
        /*
         * 在此阐述一下，缓冲流BufferedInputStream、BufferedOutputStream底层也维护了一个size为8192
         * 的数组，在此再使用一个size为10240的数组测试时并没有报错，而且证明复制速度更快。
         */
        byte[] b = new byte[1024 * 10];
        int len = -1;
        long l = System.currentTimeMillis();
        while ((len = bis.read(b)) != -1) {
            bos.write(b, 0, len);
        }
//        long ll = System.currentTimeMillis();
//        System.out.println("复制完成，耗时："+(ll-l)+"ms");//复制完成，耗时：47ms
        bis.close();
        bos.close();
    }

    /**
     * 删除文件，可以是文件或文件夹
     *
     * @param fileName 要删除的文件名
     * @return 删除成功返回true，否则返回false
     */
    public static boolean delete(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
//            JOptionPane.showMessageDialog(null, "删除文件失败:" + fileName + "不存在！", "提示",JOptionPane.WARNING_MESSAGE);
            return false;
        } else {
            if (file.isFile())
                return deleteFile(fileName);
            else
                return deleteDirectory(fileName);
        }
    }

    /**
     * 删除单个文件
     *
     * @param fileName 要删除的文件的文件名
     * @return 单个文件删除成功返回true，否则返回false
     */
    public static boolean deleteFile(String fileName) {
        File file = new File(fileName);
        // 如果文件路径所对应的文件存在，并且是一个文件，则直接删除
        if (file.exists() && file.isFile()) {
            if (file.delete()) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    /**
     * 删除目录及目录下的文件
     *
     * @param dir 要删除的目录的文件路径
     * @return 目录删除成功返回true，否则返回false
     */
    public static boolean deleteDirectory(String dir) {
        // 如果dir不以文件分隔符结尾，自动添加文件分隔符
        if (!dir.endsWith(File.separator))
            dir = dir + File.separator;
        File dirFile = new File(dir);
        // 如果dir对应的文件不存在，或者不是一个目录，则退出
        if ((!dirFile.exists()) || (!dirFile.isDirectory())) {
//            JOptionPane.showMessageDialog(null, "删除目录失败：" + dir + "不存在！", "提示",JOptionPane.WARNING_MESSAGE);
            return false;
        }
        boolean flag = true;
        // 删除文件夹中的所有文件包括子目录
        File[] files = dirFile.listFiles();
        for (int i = 0; i < files.length; i++) {
            // 删除子文件
            if (files[i].isFile()) {
                flag = FileUtil.deleteFile(files[i].getAbsolutePath());
                if (!flag)
                    break;
            }
            // 删除子目录
            else if (files[i].isDirectory()) {
                flag = FileUtil.deleteDirectory(files[i]
                        .getAbsolutePath());
                if (!flag)
                    break;
            }
        }
        if (!flag) {
//            JOptionPane.showMessageDialog(null, "删除目录失败！", "提示",JOptionPane.WARNING_MESSAGE);
            return false;
        }
        // 删除当前目录
        if (dirFile.delete()) {
//            JOptionPane.showMessageDialog(null, "删除目录" + dir + "成功！", "提示",JOptionPane.WARNING_MESSAGE);
            return true;
        } else {
            return false;
        }
    }

    /**
     * 替换文件内所有相关的字符串
     *
     * @param Path
     * @param oldStr
     * @param newStr
     */
    public static String ReplaceContent(String Path, String oldStr, String newStr) {
        BufferedReader reader = null;
        String laststr = "";
        try {
            FileInputStream fileInputStream = new FileInputStream(Path);
            InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, "UTF-8");
            reader = new BufferedReader(inputStreamReader);
            String tempString = null;
            while ((tempString = reader.readLine()) != null) {
                tempString = replace(tempString, oldStr, newStr);
                laststr += tempString;
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return laststr;
    }

    /**
     * 读取文件
     *
     * @param Path
     * @return
     */
    public static String ReadFile(String Path) {
        StringBuilder sb = new StringBuilder("");
        String laststr = "";
        try {
            InputStreamReader isr = new InputStreamReader(new FileInputStream(Path), "UTF-8");//指定编码格式
//            FileReader bfr = new FileReader(isr);
            char[] cha = new char[1024];

            int len;
            while ((len = isr.read(cha)) != -1) {
                sb.append(new String(cha, 0, len));
            }
            laststr = sb.toString();
//            System.out.println(new String(cha,0,len));
//            while ((in = isr.readLine()) != null) {
//                sb.append(in+"\n");
//            }

//别忘了释放资源
//            bfr.close();
            isr.close();
        } catch (Exception e) {
            FLogger.d("文件不存在:" + Path);
            //路径与名称未找到文件则直接返回空
            return null;
        }
        return laststr;
    }

    /**
     * 替换字符串
     *
     * @param line
     * @param oldStr
     * @param newStr
     * @return
     */
    public static String replace(String line, String oldStr, String newStr) {
        if (TextUtil.isEmpty(line)){
            return null;
        }
        int index = 0;
        if ((index = line.indexOf(oldStr, index)) >= 0) {
            char[] charArray = line.toCharArray();
            char[] newStrArray = newStr.toCharArray();
            int oldLen = oldStr.length();
            StringBuffer buf = new StringBuffer(charArray.length);
            buf.append(charArray, 0, index).append(newStrArray);
            index += oldLen;
            int i = index;
            while ((index = line.indexOf(oldStr, index)) > 0) {
                buf.append(charArray, i, index - i).append(newStrArray);
                index += oldLen;
                i = index;
            }
            buf.append(charArray, i, charArray.length - i);
            return buf.toString();
        }
        return line;
    }


    /**
     * 文件数据写入（如果文件夹和文件不存在，则先创建，再写入）
     *
     * @param filePath
     * @param content
     * @param flag     true:如果文件存在且存在内容，则内容换行追加；false:如果文件存在且存在内容，则内容替换
     */
    public static String fileLinesWrite(String filePath, String content, boolean flag) {
        String filedo = "write";
        FileWriter fw = null;
        try {
            File file = new File(filePath);
            //如果文件夹不存在，则创建文件夹
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            if (!file.exists()) {//如果文件不存在，则创建文件,写入第一行内容
                file.createNewFile();
                fw = new FileWriter(file);
                filedo = "create";
            } else {//如果文件存在,则追加或替换内容
                fw = new FileWriter(file, flag);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        PrintWriter pw = new PrintWriter(fw);

        pw.println(content);
        pw.flush();
        try {
            fw.flush();
            pw.close();
            fw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return filedo;
    }

    /**
     * 写入文件
     *
     * @param filePath
     * @param content
     * @return
     */
    public static void writeInFile(String filePath, String content) {
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        final int mid = content.length() / 2; //get the middle of the String
        String[] parts = {content.substring(0, mid), content.substring(mid)};
        OutputStreamWriter oStreamWriter = null;
        try {
            FileOutputStream out = new FileOutputStream(filePath);

            oStreamWriter = new OutputStreamWriter(out, ConfigLocalConsts.LOCAL_CHARSET);
//            FileWriter writer = new FileWriter(filePath);
////            BufferedReader      br = new BufferedReader(isr);
            BufferedWriter bw = new BufferedWriter(oStreamWriter, 1024 * 10);
            for (String resolve : parts) {
                bw.write(resolve);
                bw.flush();
            }

            bw.close();
            oStreamWriter.close();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
//        finally {
//            try {
//                oStreamWriter.close();
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
    }

    /**
     * 读取文件
     *
     * @param filePath
     */
    public static String readInFile(String filePath) {
        if (!FileUtil.getFileExist(filePath)) {
            return null;
        }
        StringBuilder result = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(filePath));//构造一个BufferedReader类来读取文件
            String s = null;
            while ((s = br.readLine()) != null) {//使用readLine方法，一次读一行
                result.append(s + "\n");
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }

    public static String findSuperClass(String filePath, String finalClassName) {
        if (!FileUtil.getFileExist(filePath)) {
            FLogger.d("没有此文件");
            return null;
        }
        StringBuilder result = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(filePath));//构造一个BufferedReader类来读取文件
            String s = null;
            while ((s = br.readLine()) != null) {//使用readLine方法，一次读一行
                String regex = "(\\.super L)(.+)(;)";
                Pattern p = Pattern.compile(regex);
                Matcher matcher = p.matcher(s);
                if (matcher.matches()) {// 关键是这一行代码 . 加上就好了 .
                    FLogger.d("获取super类：" + matcher.group(2));
                    if (matcher.group(2).contains(finalClassName)) {
                        return finalClassName;
                    } else {
                        return matcher.group(2);
                    }
                }
//                result.append(s+"\n");
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result.toString();
    }

    /**
     * 按行读取文件获取参数列表
     *
     * @param filePath
     * @return
     */
    public static List<String> readParamsInFile(String filePath) {
        List<String> paramsList = new ArrayList<>();
        if (!FileUtil.getFileExist(filePath)) {
            return null;
        }
        try {
            BufferedReader br = new BufferedReader(new FileReader(filePath));//构造一个BufferedReader类来读取文件
            String s = null;
            while ((s = br.readLine()) != null) {//使用readLine方法，一次读一行
                paramsList.add(s);
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return paramsList;
    }

    public static String codeString(String fileName) throws Exception {
        BufferedInputStream bin = new BufferedInputStream(new FileInputStream(fileName));
        int p = (bin.read() << 8) + bin.read();
        bin.close();
        String code = null;

        switch (p) {
            case 0xefbb:
                code = "UTF-8";
                break;
            case 0xfffe:
                code = "Unicode";
                break;
            case 0xfeff:
                code = "UTF-16BE";
                break;
            default:
                code = "GBK";
        }

        return code;
    }

    /**
     * 获取文本文件内替换参数
     *
     * @param path         文件路径
     * @param stringMap    替换的原参数map
     * @param prefixKeyStr 识别的前缀
     * @param suffixKeyStr 识别的后缀
     */
    public static void replaceManifestNeedReplaceNames(String path, HashMap<String, String> stringMap, String prefixKeyStr, String suffixKeyStr) {
        String finalContent;
        finalContent = FileUtil.ReadFile(path);
        for (Map.Entry<String, String> entry : stringMap.entrySet()) {
            String mapKey = entry.getKey();
            mapKey = prefixKeyStr + mapKey + suffixKeyStr;
            String mapValue = entry.getValue();
            if (finalContent.contains(mapKey))
                finalContent = finalContent.replace(mapKey, mapValue);
        }
        //全部替换
        FileUtil.writeInFile(path, finalContent);
    }

    public static HashMap<String, String> loadConfig(String filePath, String key) {
        //从渠道配置中获取
        String configPath = FileUtil.getFilePath(ConfigLocalConsts.getLocalChannelPlatformResPath(), PackControlVO.getInstance().getPlatformName(), PlatformServer.SDK_CONFIG);

        return parseConfig2Map(PropertiesUtil.loadConfig(configPath, PlatformServer.REPLACE_PARAMS));
    }

    /**
     * 获取sdk参数的map 含参数名和值
     *
     * @param params
     * @return
     */
    private static HashMap<String, String> parseConfig2Map(String params) {
        if (params == null) {
            return null;
        }
//        PrintUtil.print("正在创建meta-data渠道参数");
        String[] keys = StringUtil.getStrings(params, ",");
        HashMap<String, String> paramsMap = new HashMap<String, String>();
        try {
            //读取渠道参数
            OptionsParserUtil optionsParser = new OptionsParserUtil(PackControlVO.getInstance().getCurrentParams());
            String optionName;
            boolean isParser = false;
            while ((optionName = optionsParser.nextOption()) != null) {
                for (String key : keys) {
                    if (key.equals(optionName)) {
                        isParser = true;
                        paramsMap.put(key, optionsParser.getRequiredValue(key));
                    }
                }
                if (!isParser) {
                    optionsParser.nextParamsOption();
                }
                isParser = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return paramsMap;


    }
}
