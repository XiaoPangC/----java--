package com.zjwl.packagetool.module.resource.impl.manager;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackControlVO;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.XmlUtils;
import com.zjwl.packagetool.util.print.FLogger;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Create by Fsp on 2020-04-24
 * Use for
 */
public class ValuesManager {
    public static String decompile_path;
    public PackControlVO entryModel;
    private static ValuesManager valuesManager;



    public static ValuesManager getInstance() {
        if (valuesManager == null) {
            decompile_path = PackControlVO.getInstance().getDecompileApkPath();
            valuesManager = new ValuesManager();
        }
        return valuesManager;
    }

    /**
     * 处理values内各个文件，将重复的值以解包目录的资源优先保留形式 TODO 因为游戏使用的库版本落后，需要反过来2024.6.27
     * 新修改，将其复制到包中再进行解决，不更改任何原sdk资源
     *
     * @param type          类型
     * @param needCopyPath  需要复制的资源路径
     * @param targetResPath 解包后的游戏目标资源
     */
    public String copyValuesFileRemoveDuplicates(String type, String needCopyPath, String targetResPath) {
//        FLogger.d("正在处理的values文件：" + needCopyPath);
        if (!FileUtil.getFileExist(needCopyPath) || !FileUtil.getFileExist(targetResPath)) {
            return "";
        }
        //先复制到解包目录中
        String decompileValuePath =new File(targetResPath).getParentFile().getAbsolutePath()+File.separator+type + Math.round(Math.random()*100)+"sdk.xml";//= FileUtil.getFilePath(decompile_path, "res", "values", type + Math.round(Math.random()*100)+"sdk.xml");
        FLogger.d("copyValuesFileRemoveDuplicates复制到对应的文件夹中:"+decompileValuePath);

        try {
            FileUtil.copyFile(needCopyPath, decompileValuePath);
        } catch (IOException e) {
            FLogger.d(e);
        }
         Document originRoot;
         Document targetRoot;

        //加载sdk复制到包里的资源
        originRoot = parseXmlFileGetRoot(decompileValuePath);
        //加载原有资源
        targetRoot = parseXmlFileGetRoot(targetResPath);

        if (originRoot == null || targetRoot == null) {
            return "";
        }

        //复制在包内的SDK的资源
        List<Element> needCopyElement = getItemList(originRoot.getRootElement());
        //需要删除的原包旧资源
        List<Element> needDelElement=new ArrayList<>();// = getItemList(targetRoot.getRootElement());

        //原包资源
        List<Element> decompileElement = getItemList(targetRoot.getRootElement());

        boolean replaceAppName=false;
        //TODO  这里加一个判断，如果刚好是string的游戏名就不删除，不替换
        if (PackInfo.getInstance().getAppName().contains("/")) {
            replaceAppName=true;
        }
        //剔除解包内原有相同的资源文件（解包目录的资源优先保留，以免原包出错）
        for (Element i : needCopyElement) {
            for (Element j : decompileElement) {
                //用item的name比较
                if (i.attribute("name").getValue().equals(j.attribute("name").getValue())) {
//                    FLogger.d("相同的值，需要删掉" + targetResPath + "内:" + j.attribute("name").getValue());
//                    originRoot.getRootElement().remove(i);
//                    needDelElement.add(i);

                    //TODO 这里加一个判断，如果刚好是string的游戏名就不删除，不替换
                    if (replaceAppName){
                        if (i.attribute("name").getValue().contentEquals(PackInfo.getInstance().getAppName().split("/")[1])){
                            break;
                        }
                    }
                    targetRoot.getRootElement().remove(j);
//                    targetRoot.getRootElement().remove(i);
                    break;
                }
            }
        }


        //删完游戏原有重复的后先储存
        writeTargetXml(targetResPath, targetRoot);
        Document targetRoot2 = parseXmlFileGetRoot(targetResPath);
        List<Element> decompileElement2 =getItemList(targetRoot2.getRootElement());
        for (Element i : decompileElement2) {
           FLogger.d(i.toString());
        }



        //还需要跟values进行匹配，因为部分资源会放在values.xml文件里面
        if (FileUtil.getFileExist(FileUtil.getFilePath(targetResPath, "values", "values.xml"))) {
            targetRoot = parseXmlFileGetRoot(FileUtil.getFilePath(targetResPath, "values", "values.xml"));
            originRoot = delValuesDuplicate(originRoot, targetRoot);
        }

        //TODO 1206出现问题，会导致很多份资源里面 冲突，并非原资源冲突  打算排除完就复制进去 原资源去 再做比对
//        originRoot = delValuesDuplicate(originRoot, targetRoot);
        //将处理好的sdk values.xml复制到源文件去
        needCopyElement = getItemList(originRoot.getRootElement());
        for (Element i : needCopyElement) {

            //TODO 这里加一个判断，如果刚好是string的游戏名就不删除，不替换
            if (replaceAppName){
                if (i.attribute("name").getValue().contentEquals(PackInfo.getInstance().getAppName().split("/")[1])){
                    continue;
                }
            }
            targetRoot.getRootElement().add((Element) i.clone());
        }
//        for (Element i : needDelElement) {
//            targetRoot.getRootElement().remove(i);
//        }
        //重新写入sdk资源
//        writeTargetXml(decompileValuePath, originRoot);
        writeTargetXml(targetResPath, targetRoot);
//删掉复制进去做匹配的sdk资源
        FileUtil.delete(decompileValuePath);
        //释放资源
//        originRoot = null;
//        targetRoot = null;

        return decompileValuePath;
    }

    /**
     * 只作修改,不复制原来sdk的文件
     *
     * @param needDealFilePath 需要处理的资源路径
     * @param targetResPath    解包后的游戏目标资源
     */
    public void dealValuesFileRemoveDuplicatesOnly(String needDealFilePath, String targetResPath) {
        FLogger.d("正在处理特殊文件：" + needDealFilePath);
        if (!FileUtil.getFileExist(needDealFilePath) || !FileUtil.getFileExist(targetResPath)) {
            return;
        }

        //加载sdk复制到包里的资源
        Document originRoot = parseXmlFileGetRoot(needDealFilePath);
        //加载原有资源
        Document targetRoot = parseXmlFileGetRoot(targetResPath);

        if (originRoot == null || targetRoot == null) {
            return;
        }

        //SDK的资源
        List<Element> needCopyElement = getItemList(originRoot.getRootElement());
        //解包资源
        List<Element> decompileElement = getItemList(targetRoot.getRootElement());

        //剔除解包内原有相同的资源文件（解包目录的资源优先保留，以免原包出错）
        for (Element i : needCopyElement) {
            for (Element j : decompileElement) {
                //用item的name比较
                if (i.attribute("name").getValue().equals(j.attribute("name").getValue())) {
                    FLogger.d("values相同的值，需要删掉sdk内:" + i.attribute("name").getValue());
                    originRoot.getRootElement().remove(i);
                    break;
                }
            }
        }

        //还需要跟values进行匹配，因为部分资源会放在values.xml文件里面
        if (FileUtil.getFileExist(FileUtil.getFilePath(targetResPath, "values", "values.xml"))) {
            targetRoot = parseXmlFileGetRoot(FileUtil.getFilePath(targetResPath, "values", "values.xml"));
            originRoot = delValuesDuplicate(originRoot, targetRoot);
        }
        //重新写入sdk资源
        writeTargetXml(needDealFilePath, originRoot);
        //释放资源
        originRoot = null;
        targetRoot = null;
    }

    /**
     * 删除重复资源
     *
     * @param needDealDoc 需要处理的doc
     * @param matchFile   匹配doc
     * @return 返回需要处理的doc
     */
    private Document delValuesDuplicate(Document needDealDoc, Document matchFile) {
        //SDK的资源
        List<Element> needCopyElement = getItemList(needDealDoc.getRootElement());
        //解包资源
        List<Element> decompileElement = getItemList(matchFile.getRootElement());

        //剔除解包内原有相同的资源文件（解包目录的资源优先保留，以免原包出错）
        for (Element i : needCopyElement) {
            for (Element j : decompileElement) {
                //用item的name比较
                if (i.attribute("name").getValue().equals(j.attribute("name").getValue())) {
//                    FLogger.d("相同的值，需要删掉sdk内:" + i.attribute("name").getValue());
                    needDealDoc.getRootElement().remove(i);//TODO新修改成 matchFile 原needDealDoc
                    break;
                }
            }
        }
        return needDealDoc;
    }

    /**
     * 复制资源
     *
     * @param needCopyValue 所需要的item Element
     */
    private void copyValuesWithList(List<Element> needCopyValue, Element targetRoot) {
        //只能复制内容， 不能直接复制Element
        for (int i = 0; i < needCopyValue.size(); i++) {
//            if (targetRoot.isRootElement()){
            targetRoot.add((Element) needCopyValue.get(i).clone());
//            }
        }
    }

    /**
     * 写入xml
     *
     * @param xmlPath  目标文件目录
     * @param document 写入的文本
     */
    public void writeTargetXml(String xmlPath, Document document) {
        File xmlFile = new File(xmlPath);
        OutputFormat format = OutputFormat.createPrettyPrint(); // 设置美观的缩进格式，便于阅读
        format.setEncoding(ConfigLocalConsts.LOCAL_CHARSET); // 设置文本格式
// format = OutputFormat.createCompactFormat();//设置紧凑格式（消除多余空格），便于下载
        XMLWriter writer = null;
        try {
            writer = new XMLWriter((new FileOutputStream(xmlFile)), format);
//            writer.setWriter(fileWriter);
            writer.write(document);
            writer.close();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * 获取item Name的集合
     *
     * @param rootElement
     * @return
     */
    public List<Element> getItemList(Element rootElement) {
        Iterator iterator = rootElement.elementIterator();
        List list = new ArrayList();
        while (iterator.hasNext()) {
            Element element = (Element) iterator.next();
            list.add(element);
        }
        return list;
    }

    /**
     * 解析xml获取root
     *
     * @param path
     * @return
     */
    public Document parseXmlFileGetRoot(String path) {
        if (!FileUtil.getFileExist(path)) {
            return null;
        }
        //1.创建Reader对象
        SAXReader reader = new SAXReader();
        //2.加载xml
        Document document = null;
        try {
            document = reader.read(new File(path));
        } catch (DocumentException e) {
            String info = XmlUtils.getXmlFileDebugInfo(path);
            FLogger.d("ValuesManager.parseXmlFileGetRoot 解析失败: " + info);
            FLogger.Ex(e);
            CrashUtil.writelog(new Exception("ValuesManager.parseXmlFileGetRoot 解析失败: " + info, e), true);
        }
        //3.获取根节点
//        Element root = document.getRootElement();
//        Namespace xsi = Namespace.get("android", "http://schemas.android.com/apk/res/android");
//        root.add(xsi);

        return document;
    }
}
