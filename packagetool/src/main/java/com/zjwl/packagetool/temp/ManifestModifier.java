package com.zjwl.packagetool.temp;

import com.zjwl.packagetool.constant.DecompileFileInfo;
import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.util.FileUtil;
import com.zjwl.packagetool.util.print.FLogger;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.io.File;
import java.io.StringWriter;
import java.util.Map;

public class ManifestModifier {

    public static void replaceManifestValues(String path, Map<String, String> stringMap) {
//        String path = FileUtil.getFilePath(PackControlVO.getInstance().getDecompileApkPath(), "AndroidManifest.xml");
        String finalContent;
//        finalContent = FileUtil.ReadFile(path);
//        FLogger.d(finalContent);
        try {
            // Parse the XML file
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(new File(path));
            doc.getDocumentElement().normalize();

            // Traverse and update XML content
            traverseAndReplace(doc.getDocumentElement(), stringMap);

            // Convert the updated document back to string
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
            finalContent = writer.getBuffer().toString();

            // Write the updated content back to the file
            FileUtil.writeInFile(path, finalContent);
//            finalContent = FileUtil.ReadFile(path);
//            FLogger.d(finalContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 替换包名(这里才是重要的)
     * @param node
     * @param stringMap
     */
    private static void traverseAndReplace(Node node, Map<String, String> stringMap) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            if ("activity".equals(element.getTagName())||"application".equals(element.getTagName())) {
                if (element.hasAttribute("android:name")) {
                    String nameValue = element.getAttribute("android:name");
                    for (Map.Entry<String, String> entry : stringMap.entrySet()) {

                        if (!nameValue.equals(entry.getKey())) {
                            //在activity的名字中的原包名不用替换，因为一般是路径名，改了就找不到了
                            if (!entry.getKey().contains("$")) {//!nameValue.contains("$")||
//                                FLogger.d("nameValue:" + nameValue + " entry.getKey():" + entry.getKey());
                                continue;
                            }
                            replaceTextContent(node, entry.getKey(), entry.getValue());
                        }
                    }
                }
            } else {
                for (Map.Entry<String, String> entry : stringMap.entrySet()) {
                    replaceTextContent(node, entry.getKey(), entry.getValue());
                }
            }
        }

        // Traverse child nodes
        NodeList nodeList = node.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            traverseAndReplace(nodeList.item(i), stringMap);
        }
    }

    private static void replaceTextContent(Node node, String oldText, String newText) {
        if (node.getNodeType() == Node.TEXT_NODE) {
            node.setTextContent(node.getTextContent().replace(oldText, newText));
        } else if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            if (element.hasAttributes()) {
                for (int i = 0; i < element.getAttributes().getLength(); i++) {
                    Node attr = element.getAttributes().item(i);
                    attr.setNodeValue(attr.getNodeValue().replace(oldText, newText));
                }
            }
        }
    }
}

