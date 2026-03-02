package com.zjwl.packagetool;

import com.zjwl.packagetool.task.TaskImpl;
import com.zjwl.packagetool.util.PrintUtil;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool
 * @description:
 * @data: 2020-08-21
 **/
public class TaskApi {
    private static volatile TaskApi api;
    private TaskImpl impl = null;

    public static TaskApi getInstance() {
        if (api == null) {
            synchronized (TaskApi.class) {
                api = new TaskApi();
                TaskImpl ml = new TaskImpl();
                if ((ml instanceof ITask)) {
                    api.impl = ml;
                }
            }
        }
        return api;
    }

    public void startPackageTask(String[] params) {
        if (impl != null) {
            try {
                impl.startPackageTask(params);
            } catch (Exception e) {
                PrintUtil.print("打包失败"+e.toString());
                e.printStackTrace();
            }
        }
    }
    public void unZipFile(String[] params) {
        if (impl != null) {
            try {
                impl.unZipFile(params);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    public void megerIcon(String[] params) {
        if (impl != null) {
            try {
                impl.megerIcon(params);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    public void RJava(String[] params) {
        if (impl != null) {
            try {
                impl.RJava(params);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
//    public void configBuildPackage(String[] params) {
//        if (impl != null) {
//            try {
//                impl.configBuildPackage(params);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//    public void writeApkInfo(String[] params) {
//        if (impl != null) {
//            try {
//                impl.writeApkInfo(params);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
}
