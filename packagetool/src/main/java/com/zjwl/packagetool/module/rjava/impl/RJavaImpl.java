package com.zjwl.packagetool.module.rjava.impl;

import com.zjwl.packagetool.LocalSubjectConfig;
import com.zjwl.packagetool.module.rjava.IRJava;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.TextUtil;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.module.rjava.impl
 * @description:
 * @data: 2020-08-21
 **/
public class RJavaImpl implements IRJava {
    @Override
    public void changeJavaCode(String path) {
        //存放资源匹配id
        Map<String, String> map = new HashMap<>();
        List<String> contentList = new ArrayList<>();
        /* 读取数据 */
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(path),
                    "UTF-8"));
            String lineTxt = null;
            String type = null;
            String content;
            while ((lineTxt = br.readLine()) != null) {//数据以逗号分隔

                //获取类型
                if (lineTxt.contains("public static final class")) {
                    type = lineTxt.replace("public static final class", "");
                    type.trim();
                }
                if (type != null && !type.contains("styleable")) {
                    if (lineTxt.contains("public static int")) {
                        content = lineTxt.replace("public static int", "");
                        content.trim();
                        String[] ids = content.split("=");
                        if (ids != null && ids.length == 2) {
                            String value = ids[1].replace(";", "");
                            map.put(value.trim(), "FindResHelper.R(\"" + ids[0].trim() + "\", \"" + type.trim() + "\")");
                        }
                        lineTxt = lineTxt.replace(ids[1], "FindResHelper.R(\"" + ids[0].trim() + "\", \"" + type.trim() + "\");");
                    }
                } else if (type != null && type.contains("styleable")) {
                    if (map.size() != 0) {
                        if (lineTxt.contains("public static int[]")) {
                            String[] ids = lineTxt.split("=");

                            String values = null;
                            if (ids != null && ids.length == 2) {
                                values = ids[1];
                                //获取{ 2130968577, 2130968578 };
                                values = values.replace("{", "");
                                values = values.replace("}", "");
                                values = values.replace(";", "");

                                String[] idValuess = values.split(",");
                                if (idValuess != null) {
                                    for (String idValue : idValuess) {
                                        if (map.get(idValue.trim()) != null) {
                                            lineTxt = lineTxt.replace(idValue.trim(), map.get(idValue.trim()));

                                        }
                                    }
                                }
                            }

                        }
                    }
                }

                contentList.add(lineTxt);
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
//        contentList.add("import cn.gowan.commonsdk.util.FindResHelper;");
//        String content = FileUtil.ReadFile(path);
        //输出数据
        /* 输出数据 */
        try {
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(path),
                    "UTF-8"));

            for (String contentLine : contentList) {

                bw.write(contentLine);
                bw.newLine();
            }
            bw.close();
        } catch (Exception e) {
            System.err.println("write errors :" + e);
        }
    }

    @Override
    public void buildR(String path, String fileName) {
        File rDirs = new File(path);
        if (!rDirs.exists()) {
            return;
        }
        PrintUtil.print("正在构成打包工具所需R文件");
        String className="{{$packNamePath}}";
        for (File rFile : rDirs.listFiles()) {
            changeRPackName(rFile,className,className);
        }
        rDirs.renameTo(new File(rDirs.getParent() + File.separator + "R"));
    }

    /**
     * 将原包名改成工具所用的{{$packNamePath}}
     *
     * @param file
     */
    public void changeRPackName(File file,String className,String filePackName) {
        List<String> contentList = new ArrayList<>();
        /* 读取数据 */
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file),
                    "UTF-8"));

            String lineTxt = null;
            String packName = "";
            ArrayList<String> fieldList = new ArrayList<>();
            String resType = null;//当前资源类型字段
            String fileNameChild = file.getName();
            //获取当前资源类型字段
            if (fileNameChild.contains("$")) {
                String[] fileNameSplit = fileNameChild.split("\\$");
                resType = fileNameSplit[1].replace(".smali", "");
            } else {
                resType = "R";
            }
            //数组资源特殊处理
            if (file.getName().contains("styleable")) {
                System.out.println("正在处理的styleable是：" + file.getPath());
                dealStyleable(contentList,file,className,filePackName);

            }
            else {
                className=filePackName;
                //其他单id资源文件处理
                while ((lineTxt = br.readLine()) != null) {
                    //获取包名
                    if (lineTxt.contains(".class public final L")) {
                        String tempPackName = lineTxt.replace(".class public final L", "");
                        String[] packNameSplit = tempPackName.split("/R" );
                        packName = packNameSplit[0];
                    } else if
                    (lineTxt.contains(".class public L")) {
                        String tempPackName = lineTxt.replace(".class public L", "");
                        String[] packNameSplit = tempPackName.split("/R" );
                        packName = packNameSplit[0];
                    }
                    //替换包名
                    if (lineTxt.contains(packName)) {
                        //这里使用filePackName是因为包名路径不能改别的
                        lineTxt = lineTxt.replace(packName, filePackName);
                    }
//                    //替换文件名
//                    if (lineTxt.contains(fileName)) {
//                        lineTxt = lineTxt.replace(fileName, "R");
//                    }
                    //检测是属性
                    if (lineTxt.contains(".field public static final")) {
                        String[] parts = lineTxt.split("=");
                        if (parts.length > 1) {
                            String value = parts[0].trim();
                            //截断后面的ID
                            lineTxt = value;
                            //记录每一个field
                            String[] valueParts = value.split(" ");
                            String lastValue = valueParts[4];
                            String[] lastValueParts = lastValue.split(":");
//                        System.out.println("字段名称是：" + fieldName);
                            fieldList.add(lastValueParts[0]);
                        }
                    }
                    //检测方法区
                    if (lineTxt.contains("# direct methods")) {
                        contentList.add(lineTxt);
                        //写入找字符串资源id的方法
                        contentList.add(".method static constructor <clinit>()V");
                        contentList.add(".registers 2");//2个寄存器，v0,v1通用
                        contentList.add("\n.prologue");//方法开始
                        for (String field : fieldList) {
                            contentList.add("\nconst-string v0, \"" + field + "\"");
                            contentList.add("\nconst-string v1, \"" + resType + "\"");
                            contentList.add("\ninvoke-static {v0, v1}, L" + LocalSubjectConfig.getInstance().resAdapterClassName + ";->getResId(Ljava/lang/String;Ljava/lang/String;)I");
                            contentList.add("\nmove-result v0");
                            contentList.add("\nsput v0, L"+className+"/" + file.getName().split("\\.")[0] + ";->" + field + ":I");
                        }
                        contentList.add("\nreturn-void");
                        contentList.add("\n.end method");
                        continue;
                    }
                    contentList.add(lineTxt);
                }
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        //输出数据
        /* 输出数据 */
        try {
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file),
                    "UTF-8"));

            for (String contentLine : contentList) {
                bw.write(contentLine);
                bw.newLine();
            }
            bw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        String fileNameChild = file.getName();
        if (fileNameChild.contains("$")) {
            String[] fileNameSplit = fileNameChild.split("\\$");
            file.renameTo(new File(file.getParent() + File.separator + "R$" + fileNameSplit[1]));
        } else {
            file.renameTo(new File(file.getParent() + File.separator + "R.smali"));
        }

    }

    /**
     * 数组资源特殊处理,先遍历一次删除部分宿主id,再进行重写
     *
     * @param file
     * @throws IOException
     */
    private void dealStyleable(List<String> contentList,File file,String className,String filePackName) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(new BufferedInputStream(new FileInputStream(file)), "UTF-8"));

        String lineTxt = null;
        // 创建一个Map来存储父值和子值的对应关系
        Map<String, ArrayList<String>> valuesMap = new HashMap<>();
        Map<String, String> androidResMap = new HashMap<>();
        //临时未有keys的androidid储存池
        List<String> androidTempValues = new ArrayList<>();

        String tempArrayName="";
        Map<String,  String> keyResNameValueArrayMap = new HashMap<>();
        boolean inIds = false;
        boolean useFullArray = false;
        boolean startArraysLine = false;//数组区开始
        String arraysAreaTempArrayName="";
        //第一次读取，先记录属性，后面全部由脚本补上
        while ((lineTxt = br.readLine()) != null) {
            //读取静态属性# static fields
            if (lineTxt.contains(".field public static final")) {
                //是数组的话
                if (lineTxt.contains(":[I")) {
                    // 添加父值和子值的对应关系
                    valuesMap.put(getStyleableFieldName(lineTxt), new ArrayList<String>());
//                    contentList.add(lineTxt);
                    continue;
                } else {

                    for (String resShuZu : valuesMap.keySet()) {
                        //x7base_TextViewBorder  获取x7base_TextViewBorder_borderColor
                        if (getStyleableFieldName(lineTxt).contains((resShuZu + "_"))) {
                            String field = getStyleableFieldName(lineTxt).substring(resShuZu.length() + 1);
//                            System.out.println("RJavaImpl field：" +field);
                            //如果后续是个大写就不能加进去，因为那是个组件扩展如BottomSheetBehavior_Layout
                            char firstChar = field.charAt(0);
                            if (Character.isUpperCase(firstChar)){
                                continue;
                            }



                            ArrayList<String> currentResSuZuList=valuesMap.get(resShuZu);
                            //两种情况处理，有索引和无索引的行数
                            //会有.field public static final LinearConstraintLayout_android_orientation:I这样的特殊情况，需要做处理
                            if (!lineTxt.contains("=")){
                                currentResSuZuList.add(field);
                                continue;
                            }
                            //有索引值处理
//                            System.out.println("提取所有索引：" +lineTxt+" 提取后"+ lineTxt.split("=")[1].trim().substring(2));
                            //获取索引值
                            int decimalNum = Integer.parseInt(lineTxt.split("=")[1].trim().substring(2),16);
                            //根据索引值添加进去,注意避免数组越界
                            if (currentResSuZuList.size() >= decimalNum+1) {
                                currentResSuZuList.set(decimalNum,field);
                            } else {
                                int currentDuoyu=(decimalNum+1-currentResSuZuList.size());
//                                System.out.println( "索引比当前数组size多"+currentDuoyu);
                                //如果索引比数组大,先添加空值
                                for (int i=0;i<currentDuoyu;i++){
                                    currentResSuZuList.add("");
                                }
                                //再进行替换
                                currentResSuZuList.set(decimalNum,field);

                            }
                            if (field.startsWith("android_")) {
                                //先存着官方资源名，待会再找id填进去
                                androidResMap.put(field, "");
                            }
                        }
                    }
                }
            }
            if (lineTxt.contains("new-array")) {
                inIds = true;
                continue;
            }
            if (lineTxt.contains("fill-array-data")) {
                useFullArray=true;
                int index = lineTxt.lastIndexOf(":");
                if (index != -1) {
                    String arrayName = lineTxt.substring(index);
//                    System.out.println("提取到的数组名：" + arrayName);
                    tempArrayName=arrayName;
                }

            }

            if (lineTxt.contains("sput-object")) {
                inIds = false;



                // 使用正则表达式匹配 数组名
                String pattern = "sput-object\\s+v\\d+,\\s+L[^;]+;->(\\w+):\\[I";
                Pattern r = Pattern.compile(pattern);
                Matcher m = r.matcher(lineTxt);

                // 寻找匹配
                if (m.find()) {
                    // 获取匹配到的值
                    String currentLineResShuZu = m.group(1);
//                    System.out.println("这是 资源数组: " + currentLineResShuZu);
                    if (useFullArray){
                        keyResNameValueArrayMap.put(tempArrayName,currentLineResShuZu);
                        useFullArray=false;
                    }
                    //本次没有androidId则直接跳过
                    if (androidTempValues.size()<1){
                        continue;
                    }
                    for (String resShuZu : valuesMap.keySet()) {
                        //找到对应的数组名
                        if (currentLineResShuZu.equals(resShuZu)) {
                            // 获取目标列表
                            List<String> targetList = valuesMap.get(resShuZu);
                            for (int i = 0; i < androidTempValues.size(); i++) {
                                // 确保列表不为空且至少包含一个元素
                                if (targetList != null && !targetList.isEmpty()) {
                                    if (targetList.get(i).contains("android_")){
//                                        System.out.println("替换前的 资源数组: " + resShuZu+":"+ valuesMap.get(resShuZu));
                                        // 替换第一个元素i
                                        //替换里面anroid的值成十六进制的Id
                                        targetList.set(i, androidTempValues.get(i));
                                        // 打印替换后的 Map
//                                        System.out.println("替换后的 资源数组: " + resShuZu+":"+ valuesMap.get(resShuZu));
                                    }

                                }
                            }
                            //替换后将临时缓存池清空，以每一个数组为界限
                            androidTempValues.clear();
                            break;
                        }
                    }
                }

                continue;
            }
            if (lineTxt.contains("return-void")) {
                startArraysLine=true;
            }
            //数组区开始读取
            if (startArraysLine){
                if (lineTxt.contains(":array_")) {
                    arraysAreaTempArrayName=lineTxt.trim();
                    continue;
                }
                if (lineTxt.contains(".array-data")) {
                    inIds = true;
                    continue;
                }
                if (lineTxt.contains(".end array-data")) {
                    inIds = false;
                    //匹配之前的资源数组名 TODO 暂时没法判断是否空，但是不影响运行
//                    if (keyResNameValueArrayMap.get(arraysAreaTempArrayName)!=null){
                    //本次没有androidId则直接跳过
                    if (androidTempValues.size()<1){
                        continue;
                    }
                    for (String resShuZu : valuesMap.keySet()) {
                        //找到对应的数组名
                        if (keyResNameValueArrayMap.get(arraysAreaTempArrayName).equals(resShuZu)) {
                            // 获取目标列表
                            List<String> targetList = valuesMap.get(resShuZu);
                            for (int i = 0; i < androidTempValues.size(); i++) {
                                // 确保列表不为空且至少包含一个元素
                                if (targetList != null && !targetList.isEmpty()) {
                                    if (targetList.get(i).contains("android_")){
//                                                System.out.println("替换前的 array-data的Map: " + resShuZu + ":" + valuesMap.get(resShuZu));


                                        // 替换第一个元素i
                                        //替换里面anroid的值成十六进制的Id
                                        targetList.set(i, androidTempValues.get(i));
                                        // 打印替换后的 Map
//                                                System.out.println("替换后的 array-data的Map: " + resShuZu + ":" + valuesMap.get(resShuZu));


                                    }

                                }
                            }
                            //替换后将临时缓存池清空，以每一个数组为界限
                            androidTempValues.clear();
                            break;
                        }
                    }
//                    }

                    //替换后将临时缓存池清空，以每一个数组为界限
                    androidTempValues.clear();
                }
            }

            if (inIds) {
                if (lineTxt.contains("0x101")) {
                    if (!lineTxt.contains("const")){
//                        System.out.println("从array-data找到一个androidId: " + lineTxt.trim());
                        androidTempValues.add(lineTxt.trim());
                        continue;
                    }
                    // 使用正则表达式匹配十六进制值
                    String pattern = "const\\s+v\\d+,\\s(0x[0-9a-fA-F]+)";
                    Pattern r = Pattern.compile(pattern);
                    Matcher m = r.matcher(lineTxt);
                    // 寻找匹配
                    if (m.find()) {
                        // 获取匹配到的值
                        String hexValue = m.group(1);
//                        System.out.println("从方法区找到一个androidId: " + hexValue);
                        androidTempValues.add(hexValue);
                    }
                }
            }
        }

        br.close();
        br = new BufferedReader(new InputStreamReader(new FileInputStream(file),
                "UTF-8"));

        String packName = "";
        boolean startInput = false;
        //第一次读取，先记录属性，后面全部由脚本补上
        while ((lineTxt = br.readLine()) != null) {
//                System.out.println("能进来不 " + contentList);
            //获取包名
            if (lineTxt.contains(".class public final L")) {
                String tempPackName = lineTxt.replace(".class public final L", "");
                String[] packNameSplit = tempPackName.split("/R" );
                packName = packNameSplit[0];
            } else if
            (lineTxt.contains(".class public L")) {
                String tempPackName = lineTxt.replace(".class public L", "");
                String[] packNameSplit = tempPackName.split("/R");
                packName = packNameSplit[0];
            }
            //替换包名
            if (lineTxt.contains(packName)) {
                //这里使用filePackName是因为包名路径不能改别的
                lineTxt = lineTxt.replace(packName, filePackName);
            }


            //检测方法区
            if (lineTxt.contains("# direct methods")) {
                startInput=true;
                contentList.add(lineTxt);
                //写入找字符串资源id的方法
                contentList.add(".method static constructor <clinit>()V");
                contentList.add(".registers 8");//8个寄存器，v0,v1通用
                contentList.add("\n.prologue");//方法开始
                //预注册常量
                contentList.add("\nconst/4 v7, 0x4");//4位常量 ，名称v7  ,转换成十进制值4
                contentList.add("\nconst/4 v6, 0x3");//方法开始
                contentList.add("\nconst/4 v5, 0x2");//方法开始
                contentList.add("\nconst/4 v4, 0x1");//方法开始
                contentList.add("\nconst/4 v3, 0x0");//方法开始

                for (String ressName:valuesMap.keySet()) {
                    List<String> resList=valuesMap.get(ressName);
                    //数组长度
                    int listSize=resList.size();
                    //7超出4位  四位只有-8-7
                    if (listSize>7){
                        contentList.add("\nconst/16 v0, 0x" +  Integer.toHexString(listSize));
                        contentList.add("\nnew-array v0, v0, [I ");
                    }else {
                        switch (listSize){
                            case 0:
                                contentList.add("\nnew-array v0, v3, [I ");
                                break;
                            case 1:
                                contentList.add("\nnew-array v0, v4, [I ");
                                break;
                            case 2:
                                contentList.add("\nnew-array v0, v5, [I ");
                                break;
                            case 3:
                                contentList.add("\nnew-array v0, v6, [I ");
                                break;
                            case 4:
                                contentList.add("\nnew-array v0, v7, [I ");
                                break;
                            default:
                                contentList.add("\nconst/4 v0, 0x" +  Integer.toHexString(listSize));
                                contentList.add("\nnew-array v0, v0, [I ");
                                break;
                        }
                    }
                    //开始填资源ID,从3开始，12会被其他寄存器占据
                    int index=3;
                    for(String res:resList){
                        //超过v7就要每次新建一个常量 ,需要定义16位值， 4位只-8到7
                        if (index>7){
//                                    const/4 v1, 0x5
//                                    sget v2, L{{$packNamePath}}/R$attr;->contentInsetEnd:I
//                                    aput v2, v0, v1
                            //这里需要-3是因为，v7是4， index是8起步，少了中间三个数
                            contentList.add("\nconst/16 v1, 0x" +  Integer.toHexString(index-3));//定索引位置
                            if (res.contains("0x10")) {
                                contentList.add("\nconst v2, " + res);
                            } else{
                                contentList.add("\nsget v2, L"+className+"/R$attr;->" + res + ":I");
                            }
                            contentList.add("\naput v2, v0, v1");
                        }else {
                            //v7及以下的编写
                            if (res.contains("0x10")) {
//                                    const v1, 0x1010140
                                contentList.add("\nconst v1, " + res);
                            } else {
//                                    sget v1, L{{$packNamePath}}/R$attr;->buttonGravity:I
                                //这里会出现一个sget v1, Landroidx/constraintlayout/widget/R$attr;->:I 就是res是空字符串的情况
                                //空是因为 他名字含android_ 所以不加入到普通得res中,本身是一个官方id，所以直接跳过就可以了
                                if (!TextUtil.isEmpty(res)){
                                    contentList.add("\nsget v1, L"+className+"/R$attr;->" + res + ":I");
                                }
                            }
                            contentList.add("\naput v1, v0, v" + index);
                        }
                        index++;
                    }
                    //最后是赋值到数组名去
                    contentList.add("\nsput-object v0, L"+className+"/R$styleable;->" + ressName + ":[I");
                }
                contentList.add("\nreturn-void");
                contentList.add("\n.end method");
                continue;
            }
            //开始遍历数组并编写进指令集
            if (startInput){
                if (lineTxt.contains(".method private constructor <init>()V")) {
                    startInput=false;
                }else{
                    continue;
                }
            }
            contentList.add(lineTxt);
        }
//        System.out.println("这是属性集合，数组map: " + valuesMap);
//        System.out.println("新的styleable: " + contentList);
        br.close();
    }

    private String getStyleableFieldName(String fieldString) {
        String regex = ".*\\s(\\w+):.*";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fieldString);

        if (matcher.matches()) {
            return matcher.group(1);
        } else {
            return null; // 无法匹配到字段名时返回null
        }
    }
}
