package com.zjwl.packagetool.module.resource.module.manifest.impl.server;

import com.zjwl.packagetool.model.PackInfo;
import com.zjwl.packagetool.module.resource.module.manifest.impl.manager.ManifestManager;
import com.zjwl.packagetool.util.XmlUtils;
import com.zjwl.packagetool.util.print.FLogger;
import org.dom4j.Element;

import java.io.FileOutputStream;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 对研发主页的修改
 */
public class ManifestMainClassDeal {

    // 读取时（apktool 反编译的 manifest），一般能直接读到 local 名
    private static final String READ_NAME   = "name";
    private static final String READ_SCHEME = "scheme";
    private static final String READ_LAUNCH = "launchMode";

    @SuppressWarnings("unchecked")
    public static void ensureViewDeepLinkForMainActivity(ManifestManager manager,Element app, String mainClass) {
        if (app == null) {
            FLogger.d("ensureViewDeepLinkForMainActivity: <application> element == null");
            return;
        }

        String appPkg = PackInfo.getInstance().getPackageName();
        String targetActivity = mainClass;

        FLogger.d("准备为主界面添加 VIEW 深链: " + targetActivity + "，scheme=" + appPkg);

        // 1) 找到目标 activity（支持 .相对名 / 简名）
        List<Element> activities = app.elements("activity");
        Element act = null;
        for (Element e : activities) {
            String nameAttr = readAttr(e, READ_NAME); // 读 local（name 或 android:name 都兜底）
            if (nameAttr == null) continue;
            if (fqcnEquals(nameAttr, targetActivity, appPkg)) {
                act = e;
                FLogger.d("已找到主页面 Activity: " + toFqcn(nameAttr, appPkg));
                break;
            }
        }
        if (act == null) {
            FLogger.d("未找到目标 Activity: " + targetActivity + "，放弃本次深链配置（避免误创建）。");
            return;
        }

        // 2) 查找是否已有包含 VIEW + DEFAULT + BROWSABLE 的 intent-filter
        Element ifilter = findViewDefaultBrowsableFilter(act);

        // 3) 若没有，创建并补上 data scheme=包名
        if (ifilter == null) {
            ifilter = act.addElement("intent-filter");

            Element action = ifilter.addElement("action");
            setAndroidAttr(action, READ_NAME, "android.intent.action.VIEW");

            Element catDefault = ifilter.addElement("category");
            setAndroidAttr(catDefault, READ_NAME, "android.intent.category.DEFAULT");

            Element catBrowsable = ifilter.addElement("category");
            setAndroidAttr(catBrowsable, READ_NAME, "android.intent.category.BROWSABLE");

            Element data = ifilter.addElement("data");
            setAndroidAttr(data, READ_SCHEME, appPkg);

            FLogger.d("已新增 VIEW/DEFAULT/BROWSABLE 的 intent-filter，并添加 data android:scheme=" + appPkg);
        } else {
            // 4) 已存在过滤器 → 检查是否已有 scheme=包名；没有则追加一个 data
            List<Element> datas = ifilter.elements("data");
            boolean hasSameScheme = false;
            for (Element d : datas) {
                String scheme = readAttr(d, READ_SCHEME);
                if (appPkg.equals(scheme)) { hasSameScheme = true; break; }
            }
            if (!hasSameScheme) {
                Element data = ifilter.addElement("data");
                setAndroidAttr(data, READ_SCHEME, appPkg);
                FLogger.d("已在现有 intent-filter 下追加 data android:scheme=" + appPkg);
            } else {
                FLogger.d("现有 intent-filter 已包含 data android:scheme=" + appPkg + "，无需变更");
            }
        }

        // 5) 确认/修正 launchMode = singleTask（读 local，写 android:）
        String launchMode = readAttr(act, READ_LAUNCH);
        if (!"singleTask".equals(launchMode)) {
            setAndroidAttr(act, READ_LAUNCH, "singleTask");
            FLogger.d("已设置主界面 Activity 的 android:launchMode=singleTask");
        } else {
            FLogger.d("主界面 Activity 已是 singleTask，无需修改");
        }
        // 6) 确认/合并 configChanges（逐项补齐，避免重复）
        String currentCfg = readAttr(act, "configChanges");
        FLogger.d("当前 configChanges: " + currentCfg);

// 必需项（可抽到配置常量）
        final String[] REQUIRED = new String[]{
                "smallestScreenSize", "screenSize", "uiMode", "screenLayout",
                "orientation", "navigation", "keyboardHidden", "keyboard"
        };

        if (currentCfg == null || currentCfg.trim().isEmpty()) {
            // 没有 configChanges 属性，直接新增必需项
            String required = String.join("|", REQUIRED);
            setAndroidAttr(act, "configChanges", required);
            FLogger.d("目标 Activity 原本没有 configChanges，已新增: " + required);
        } else {
            // 已有 → 合并补齐
            String merged = mergeConfigChanges(currentCfg, REQUIRED);

            // 仅当需要变更时才写回，避免重复或无谓改动
            if (!safeEqualsConfigList(currentCfg, merged)) {
                setAndroidAttr(act, "configChanges", merged);
                FLogger.d("已合并写入 android:configChanges=" + merged);
            } else {
                FLogger.d("configChanges 已满足要求，无需修改");
            }
        }
        manager.writeManifest();
    }
    /** 解析并合并 configChanges：保留原有项顺序，在末尾追加缺失的必需项；去重、去空白 */
    private static String mergeConfigChanges(String current, String[] required) {
        // 使用 LinkedHashSet 保留原有顺序
        LinkedHashSet<String> existing = new LinkedHashSet<>();
        if (current != null && !current.trim().isEmpty()) {
            for (String p : current.split("\\|")) {
                String t = p.trim();
                if (!t.isEmpty()) existing.add(t);
            }
        }
        // 逐项补齐必需项（不存在才追加）
        if (required != null) {
            for (String r : required) {
                if (r != null) {
                    String t = r.trim();
                    if (!t.isEmpty()) existing.add(t);
                }
            }
        }
        // 结果为空就返回空串（正常不会），否则按 | 连接
        return String.join("|", existing);
    }

    /** 比较两个 configChanges 列表是否语义等价（忽略顺序和多余空白） */
    private static boolean safeEqualsConfigList(String a, String b) {
        if (Objects.equals(a, b)) return true;
        Set<String> sa = toSet(a), sb = toSet(b);
        return sa.equals(sb);
    }
    private static Set<String> toSet(String cfg) {
        LinkedHashSet<String> s = new LinkedHashSet<>();
        if (cfg == null) return s;
        for (String p : cfg.split("\\|")) {
            String t = p.trim();
            if (!t.isEmpty()) s.add(t);
        }
        return s;
    }

    /** 读取属性：优先读 local 名（如 name），若为空再读 android:name */
    private static String readAttr(Element e, String local) {
        if (e == null) return null;
        String v = e.attributeValue(local);
        if (v != null) return v;
        return e.attributeValue("android:" + local);
    }

    /** 写入属性：统一使用 android: 前缀（例如 setAndroidAttr(elem, "name", "xxx") => android:name="xxx"） */
//    private static void setAndroidAttr(Element e, String local, String value) {
//        if (e != null) e.addAttribute("android:" + local, value);
//    }
    /** 写属性：若已有 local 或 android:local，就覆盖；否则新增 android:local，避免重复属性 */
    private static void setAndroidAttr(Element e, String local, String value) {
        if (e == null) return;

        // 1) 尝试覆盖无前缀的属性：configChanges="..."
        org.dom4j.Attribute attrLocal = e.attribute(local);
        if (attrLocal != null) {
            attrLocal.setValue(value);
            // 同时移除可能存在的 android: 前缀的重复项
            removeAndroidQualifiedAttrIfExists(e, local);
            return;
        }

        // 2) 尝试覆盖 android: 前缀属性：android:configChanges="..."
        org.dom4j.Attribute attrQualified = findQualifiedAttr(e, "android", local);
        if (attrQualified != null) {
            attrQualified.setValue(value);
            // 确保无前缀版本不存在（防重）
            removeAttrIfExists(e, local);
            return;
        }

        // 3) 都没有 → 新增 android:local
        e.addAttribute("android:" + local, value);
        // 防御性：确保没有残留无前缀的重复
        removeAttrIfExists(e, local);
    }

    private static org.dom4j.Attribute findQualifiedAttr(Element e, String prefix, String local) {
        for (Object o : e.attributes()) {
            org.dom4j.Attribute a = (org.dom4j.Attribute) o;
            // 兼容有无命名空间绑定的情况：比较限定名或前缀+本地名
            String qn = a.getQualifiedName();  // 例如 "android:configChanges"
            if (qn != null && qn.equals(prefix + ":" + local)) return a;
            if (prefix.equals(a.getNamespacePrefix()) && local.equals(a.getName())) return a;
        }
        return null;
    }

    private static void removeAndroidQualifiedAttrIfExists(Element e, String local) {
        org.dom4j.Attribute a = findQualifiedAttr(e, "android", local);
        if (a != null) e.remove(a);
    }

    private static void removeAttrIfExists(Element e, String local) {
        org.dom4j.Attribute a = e.attribute(local);
        if (a != null) e.remove(a);
    }

    /** 在 activity 下查找包含 VIEW + DEFAULT + BROWSABLE 的 intent-filter（读取时用 local 名） */
    @SuppressWarnings("unchecked")
    private static Element findViewDefaultBrowsableFilter(Element activity) {
        if (activity == null) return null;
        List<Element> filters = activity.elements("intent-filter");
        for (Element f : filters) {
            boolean hasView = false, hasDefault = false, hasBrowsable = false;

            for (Element a : (List<Element>) f.elements("action")) {
                String n = readAttr(a, READ_NAME);
                if ("android.intent.action.VIEW".equals(n)) { hasView = true; break; }
            }
            if (!hasView) continue;

            for (Element c : (List<Element>) f.elements("category")) {
                String n = readAttr(c, READ_NAME);
                if ("android.intent.category.DEFAULT".equals(n)) hasDefault = true;
                if ("android.intent.category.BROWSABLE".equals(n)) hasBrowsable = true;
            }
            if (hasView && hasDefault && hasBrowsable) return f;
        }
        return null;
    }

    /** 判断两个 activity 名是否同一类（支持 .相对名 / 简名） */
    private static boolean fqcnEquals(String aNameAttr, String bMaybeFqcn, String appPkg) {
        return toFqcn(aNameAttr, appPkg).equals(toFqcn(bMaybeFqcn, appPkg));
    }

    private static String toFqcn(String name, String appPkg) {
        if (name == null || name.isEmpty()) return name;
        if (name.startsWith(".")) return appPkg + name;         // .Main -> com.pkg.Main
        if (name.indexOf('.') < 0) return appPkg + "." + name;  // Main  -> com.pkg.Main
        return name;                                            // 已是全名
    }
}
