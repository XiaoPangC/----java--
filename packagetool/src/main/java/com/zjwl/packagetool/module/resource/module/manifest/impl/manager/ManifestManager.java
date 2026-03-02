package com.zjwl.packagetool.module.resource.module.manifest.impl.manager;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.ResourceApi;
import com.zjwl.packagetool.temp.ManifestModifier;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.OptionsParserUtil;
import com.zjwl.packagetool.util.PrintUtil;
import com.zjwl.packagetool.util.StringUtil;
import com.zjwl.packagetool.util.TimeTracker;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Namespace;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.manifest.impl.manager
 * @description:单例进行，保证当前的manifest统一修改
 * @data: 2020-08-20
 **/
public class ManifestManager {
    //android的命名空间
    public String androidNS = "http://schemas.android.com/apk/res/android";
    public Element elementRoot;
    public Element elementApplication;
    public static Document document;
    private String filePath;
    private static ManifestManager manager;
    //渠道参数map
    public Map<String, String> platformParams;

    public static ManifestManager getInstance() {
        if (manager == null) {
            manager = new ManifestManager();
        }
        return manager;
    }

    protected ManifestManager() {
        initManifest(PackControlVO.getInstance().getDecompileApkPath());
    }

    /**
     * 初始化配置文件
     */
    public void initManifest(String path) {
        filePath = path;
        readManifest();

        //3.获取根节点
        elementRoot = document.getRootElement();
        elementApplication = elementRoot.element("application");
        Namespace xsi = Namespace.get("android", "http://schemas.android.com/apk/res/android");
        elementRoot.add(xsi);

        basicDispose();
    }

    /**
     * 基础处理（避免apktool打不了包等可能问题）
     */
    private void basicDispose() {
        //基础处理
        for (Iterator<Element> element = elementRoot.elementIterator("manifest"); element.hasNext(); ) {
            Element i = (Element) element.next();
//                System.out.println(i);
            if (i.attribute("{" + androidNS + "}compileSdkVersion") != null) {
                i.remove(i.attribute("{" + androidNS + "}compileSdkVersion"));
            }
            if (i.attribute("{" + androidNS + "}compileSdkVersionCodename") != null) {
                i.remove(i.attribute("{" + androidNS + "}compileSdkVersionCodename"));
            }
            //保存文件
            writeManifest();
        }
    }


    /**
     * 替换manifest内application的包名
     *
     * @param params
     */
    public void dealManifestReplaceApplication(String params) {
//        if (params == null) {
//            return;
            params = params+",${application_id},${applicationId}";
//        }
        PrintUtil.print("替换包名： " + params);
        String[] keys = StringUtil.getStrings(params, ",");
        Map<String, String> replaceMap = new HashMap<String, String>();
        for (String key : keys) {
            replaceMap.put(key, PackInfo.getInstance().getPackageName());
        }
        replaceManifestValues(replaceMap);

        readManifest();
    }

    /**
     * 自动改渠道包名，获取渠道包名配置后缀名， 将本包包名直接改
     *
     * @param originPackName 原包包名
     * @param platformSuffix
     */
    public void dealManifestReplaceApplicationPlatform(String originPackName, String platformSuffix) {
//        if (originPackName == null) {
//            return;
            originPackName = originPackName+",${application_id},${applicationId}";
//        }
        if (PackInfo.getInstance().getPackageName() == null) {
            //包名为空，则获取原包的包名，改后缀
            String packNames[] = originPackName.split("\\.");
            String finalPackName = null;
            if (packNames.length >= 1) {
                packNames[packNames.length - 1] = platformSuffix;
                for (int i = 0; i < packNames.length - 1; i++) {
                    if (i != packNames.length - 1) {
                        finalPackName += packNames[i] + "\\.";
                    } else {
                        finalPackName += packNames[i];
                    }
                }
            } else {
                finalPackName=originPackName;
            }
            dealManifestReplaceApplication(finalPackName);
//            PackInfo.getInstance().setPackageName(finalPackName);
        }

        PrintUtil.print("替换包名： " + originPackName);
        String[] keys = StringUtil.getStrings(originPackName, ",");
        Map<String, String> replaceMap = new HashMap<String, String>();
        for (String key : keys) {
            replaceMap.put(key, PackInfo.getInstance().getPackageName());
        }
        replaceManifestValues(replaceMap);

        readManifest();
    }

    /**
     * 替换manifest内参数
     * 处理方式：文件修改形式
     *
     * @param stringMap
     */
    public static void replaceManifestValues(Map<String, String> stringMap) {
        String path = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "AndroidManifest.xml");
//        String finalContent;
//        finalContent = FileUtil.ReadFile(path);
        FLogger.d(stringMap.toString());
//        for (Map.Entry<String, String> entry : stringMap.entrySet()) {
//            String mapKey = entry.getKey();
//            String mapValue = entry.getValue();
//            finalContent = finalContent.replace(mapKey, mapValue);
//        }
//        //全部替换
//        FileUtil.writeInFile(path, finalContent);
        TimeTracker.start("替换manifest内的包名");
        ManifestModifier.replaceManifestValues(path,stringMap);
        TimeTracker.end("替换manifest内的包名");
        System.out.println("耗时: " + TimeTracker.getDuration("替换manifest内的包名"));
    }

    public void addMetaElement(String name, String value) {
        Element meta = document.getRootElement().element("application").addElement("meta-data");
        meta.addAttribute("android:name", name);
        meta.addAttribute("android:value", value);
    }

    /**
     * 判断当前名字的节点是否存在
     *
     * @param rootElement 父节点
     * @param listName    需要查询的list节点名称
     * @param name        目标名字
     * @return
     */
    public boolean getElementExist(Element rootElement, String listName, String name) {
        List<Element> elementList = rootElement.elements(listName);
        boolean elementExist = false;
        for (Element element : elementList) {
            if (element.attribute("name").getValue().equals(name)) {
                elementExist = true;
                break;
            }
        }
        return elementExist;
    }

    public void addRootElement(String node, Attribute... attributes) {
        Element element = document.getRootElement().addElement(node);
        for (Attribute attribute : attributes) {
            element.add(attribute);
        }
    }

    /**
     * 删除节点
     *
     * @param attributeName
     * @param value
     */
    public void delElement(String elementName, String attributeName, String value) {
        for (Iterator<Element> elements = document.getRootElement().element("application").elementIterator(elementName); elements.hasNext(); ) {
            Element element = (Element) elements.next();
            if (element.attributeValue(attributeName) != null && element.attributeValue(attributeName).equals(value)) {
                boolean remove = element.getParent().remove(element);
                FLogger.d("删除" + value + "成功");
                break;
            }

        }
    }

    public void changeMetaElement(String name, String value) {
        if (value == null) {
            return;
        }
        List<Element> meta = elementApplication.elements("meta-data");
        for (Element element : meta) {
            if (element.asXML().contains(name)) {
                element.addAttribute("value", value);
                break;
            }
        }


    }

    public void setManifestMetas(Map<String, String> stringMap) {
        for (Map.Entry<String, String> entry : stringMap.entrySet()) {
            String mapKey = entry.getKey();
            String mapValue = entry.getValue();

            for (Iterator<Element> elements = document.getRootElement().element("application").elementIterator("meta-data"); elements.hasNext(); ) {
                Element element = (Element) elements.next();

                if (element.attribute(0).getValue().equals(mapKey)) {
                    element.getParent().remove(element);
                    break;
                }

            }

            Element meta = document.getRootElement().element("application").addElement("meta-data");
            meta.addAttribute("android:name", mapKey);
            meta.addAttribute("android:value", mapValue);
        }
        writeManifest();
    }

    /**
     * 读取manifest xml
     */
    public void readManifest() {
        /**
         * 获取manifest
         */
        //1.创建Reader对象
        SAXReader reader = new SAXReader();
        //2.加载xml
        document = null;
        reader.setEncoding(ConfigLocalConsts.LOCAL_CHARSET);
        InputStreamReader inputStreamReader = null;
        try {
            //读取需要用到utf-8读取，不然写的时候会乱码，windows
            inputStreamReader = new InputStreamReader(new FileInputStream(FileUtil.getFilePath(filePath, "AndroidManifest.xml")), ConfigLocalConsts.LOCAL_CHARSET);
            document = reader.read(inputStreamReader);
        } catch (Exception e) {
            CrashUtil.writelog(e, true);
            System.exit(0);
        } finally {
            try {
                inputStreamReader.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 写入xml
     */
    public void writeManifest() {
        OutputStreamWriter oStreamWriter = null;
        try {
            FileOutputStream out = new FileOutputStream(FileUtil.getFilePath(filePath, "AndroidManifest.xml"));

            oStreamWriter = new OutputStreamWriter(out, ConfigLocalConsts.LOCAL_CHARSET);
            OutputFormat format = OutputFormat.createPrettyPrint();
            XMLWriter writer = new XMLWriter(oStreamWriter, format);
            writer.write(document);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                oStreamWriter.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}
