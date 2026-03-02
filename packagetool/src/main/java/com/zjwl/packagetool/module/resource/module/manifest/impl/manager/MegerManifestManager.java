package com.zjwl.packagetool.module.resource.module.manifest.impl.manager;

import com.zjwl.packagetool.constant.ConfigLocalConsts;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.util.CrashUtil;
import com.zjwl.packagetool.util.PrintUtil;

import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * 复制sdk的manifest到游戏manifest
 */
public class MegerManifestManager {
    private Document originManifestDocument;
    private Document targetManifestDocument;
    private Element originRoot;
    private Element targetRoot;
    private static ManifestManager manager;
    public MegerManifestManager(){
        manager = ManifestManager.getInstance();

    }

    /**
     * 获取原合并用的包名
     * @return
     */
    public String getOriginManifestPackageName(String originManifest) {
        if (originRoot==null){
            SAXReader reader = new SAXReader();
            originManifestDocument = null;
            reader.setEncoding(ConfigLocalConsts.LOCAL_CHARSET);
//        targetManifestDocument = null;
            try {
                originManifestDocument = reader.read(new File(originManifest));
//            targetManifestDocument = reader.read(new File(targetManifest));
            } catch (DocumentException e) {
                CrashUtil.writelog(e, true);
            }
            //3.获取根节点
            originRoot = originManifestDocument.getRootElement();
            for (Attribute attribute : originRoot.attributes()) {
                if (attribute.getName().equals("package")) {
                    return attribute.getValue();
                }
            }
        }

        return "";
    }
    /**
     * 复制manifest内容,可选择替换更新
     *
     * @param originManifest
     * @param targetManifest
     */
    public void copyComponment(String originManifest, String targetManifest,boolean replace) {
        //1.创建Reader对象
        SAXReader reader = new SAXReader();
        //2.加载xml
        originManifestDocument = null;
        reader.setEncoding(ConfigLocalConsts.LOCAL_CHARSET);
//        targetManifestDocument = null;
        try {
            originManifestDocument = reader.read(new File(originManifest));
//            targetManifestDocument = reader.read(new File(targetManifest));
        } catch (DocumentException e) {
            CrashUtil.writelog(e, true);
        }
        //3.获取根节点
        originRoot = originManifestDocument.getRootElement();
        targetRoot = manager.document.getRootElement();
        //找到application
        Element originApplication = originRoot.element("application");
        Element targetApplication = targetRoot.element("application");


        //
//        setAttrNameDiffentComponment(originRoot, targetRoot, "uses-permission");
        setDiffentComponment(originRoot, targetRoot, "uses-permission");

        setDiffentComponment(originRoot, targetRoot, "uses-sdk");
        setDiffentComponment(originRoot, targetRoot, "queries");
        setDiffentComponment(originRoot, targetRoot, "uses-feature");
        setDiffentComponment(originRoot, targetRoot, "uses-library");
        setDiffentComponment(originRoot, targetRoot, "supports-screens");
        setDiffentComponment(originRoot, targetRoot, "permission");
        if (originApplication!= null) {
            if (replace){
                replaceAttrNameComponment(originApplication, targetApplication, "activity");
                replaceAttrNameComponment(originApplication, targetApplication, "receiver");
                replaceAttrNameComponment(originApplication, targetApplication, "provider");
                replaceAttrNameComponment(originApplication, targetApplication, "service");
                replaceAttrNameComponment(originApplication, targetApplication, "meta-data");
                //activity-alias要在对应入口的activity后面注册，否则手机装不上包
                replaceAttrNameComponment(originApplication, targetApplication, "activity-alias");
            }else{
                setAttrNameDiffentComponment(originApplication, targetApplication, "activity");
                setAttrNameDiffentComponment(originApplication, targetApplication, "receiver");
                setAttrNameDiffentComponment(originApplication, targetApplication, "provider");
                setAttrNameDiffentComponment(originApplication, targetApplication, "service");

                setAttrNameDiffentComponment(originApplication, targetApplication, "meta-data");
                //activity-alias要在对应入口的activity后面注册，否则手机装不上包
                setAttrNameDiffentComponment(originApplication, targetApplication, "activity-alias");
            }

            setDiffentComponment(originApplication, targetApplication, "uses-library");
        }

        //新增删除敏感权限，渠道会审，比如小7不能要打电话和位置权限
//        delAttrNameComponment( targetRoot, "uses-permission","ACCESS_FINE_LOCATION");
//        delAttrNameComponment( targetRoot, "uses-permission","CALL_PHONE");
     //   delAttrNameComponment( targetRoot, "uses-permission","READ_PHONE_STATE");


        //保存文件
        manager.writeManifest();
    }

    /**
     * 暂差集查找
     */
    private void setDiffentComponment(Element source, Element target, String match_str) {

        /** 根据source和target子标签的差集,复制source的子标签到target标签中

         match_str   用来匹配差集中的元素
         **/
        PrintUtil.print("-----------准备复制" + match_str + "--------------");
        List<Element> targetList = new ArrayList<Element>();
        List<Element> sourceList = new ArrayList<Element>();
        for (Iterator<Element> it = source.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
//            FLogger.d(i.attribute("name").getValue());
            sourceList.add(i);
        }
        for (Iterator<Element> it = target.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            targetList.add(i);
        }
        //剩下未添加的组件
        sourceList.removeAll(targetList);
        for (Element i : sourceList) {
            Element itemAdd = (Element) i.clone();
            target.add(itemAdd);
        }
    }

    /**
     * 暂差集查找
     */
    private void setAttrNameDiffentComponment(Element source, Element target, String match_str) {

        /** 根据source和target子标签的差集,复制source的子标签到target标签中

         match_str   用来匹配差集中的元素
         **/
        PrintUtil.print("-----------准备复制" + match_str + "--------------");
        Set<String> targetList = new HashSet<>();
        Set<String> sourceList = new HashSet<>();
        Set<Element> sourceElementSet=new HashSet<>();
        for (Iterator<Element> it = source.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            sourceList.add(i.attribute("name").getValue());
        }
        for (Iterator<Element> it = target.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            targetList.add(i.attribute("name").getValue());
        }
        //剩下未添加的组件
        sourceList.removeAll(targetList);
        for (Iterator<Element> it = source.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
//            if (i.attribute("name").getValue())
//            FLogger.d(i.attribute("name").getValue());


//            sourceElementList.add(i);
            sourceElementSet.add(i);
        }
        for (Element i : sourceElementSet) {
            Element itemAdd = (Element) i.clone();
            for (String souceItem : sourceList) {
                if (itemAdd.attribute("name")!=null&&itemAdd.attribute("name").getValue().equals(souceItem)) {
                    target.add(itemAdd);
                }
            }
        }
    }
    private void delAttrNameComponment(Element target, String match_str, String removeValue) {
        /**
         * 删除 target 中指定 match_str 子标签，且其 name 属性包含 removeValue 的组件
         * match_str 用来匹配子标签的类型
         * removeValue 指定需要移除的值（如 "LOCATION"）
         **/
        PrintUtil.print("-----------准备删除 target 中包含 " + removeValue + " 的 " + match_str + " 组件--------------");

        // 遍历 target 的子标签，删除符合条件的组件
        Iterator<Element> targetIterator = target.elementIterator(match_str);
        while (targetIterator.hasNext()) {
            Element element = targetIterator.next();
            if (element.attribute("name") != null && element.attribute("name").getValue().contains(removeValue)) {
                targetIterator.remove(); // 从 target 中移除该元素
            }
        }
    }


    /**
     * 暂差集查找
     *
     */
    private void replaceAttrNameComponment(Element source, Element target, String match_str) {

        /** 根据source和target子标签的差集,复制source的子标签到target标签中

         match_str   用来匹配差集中的元素
         **/
        PrintUtil.print("-----------准备复制或替换" + match_str + "--------------");
        Set<String> targetList = new HashSet<>();
        Set<String> sourceList = new HashSet<>();

        //SDK
        Set<Element> sourceElementSet=new HashSet<>();
        //游戏内
        Set<Element> gameElementSet=new HashSet<>();
        for (Iterator<Element> it = source.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            sourceList.add(i.attribute("name").getValue());
        }
        for (Iterator<Element> it = target.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            targetList.add(i.attribute("name").getValue());
        }
        //剩下未添加的组件
//        sourceList.removeAll(targetList);
        for (Iterator<Element> it = source.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            sourceElementSet.add(i);
        }
        for (Iterator<Element> it = target.elementIterator(match_str); it.hasNext(); ) {
            Element i = (Element) it.next();
            gameElementSet.add(i);
        }
        //删掉游戏内跟sdk冲突的节点
        for (Element i : gameElementSet) {
            for (String souceItem : sourceList) {
                if (i.attribute("name").getValue().equals(souceItem)) {
                    target.remove(i);
                }
            }
        }
        for (Element i : sourceElementSet) {
            Element itemAdd = (Element) i.clone();
            for (String souceItem : sourceList) {
                if (itemAdd.attribute("name")!=null&&itemAdd.attribute("name").getValue().equals(souceItem)) {
                    target.add(itemAdd);
                }
            }
        }
    }
}
