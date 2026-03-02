package com.zjwl.packagetool.task.build.module.configbuildpackage;

import com.zjwl.packagetool.task.build.module.configbuildpackage.impl.ConfigBuildImpl;

public class ConfigBuildApi {
    private ConfigBuildImpl impl = null;
    private static volatile ConfigBuildApi api;

    public static ConfigBuildApi getInstance() {
        if (api == null) {
            synchronized (ConfigBuildApi.class) {
                api = new ConfigBuildApi();
                ConfigBuildImpl ml = new ConfigBuildImpl();
                api.impl = ml;

            }
        }
        return api;
    }
    private ConfigBuildApi() {
    }

//    public void startTask(String path) {
//        if (impl != null) {
//            impl.startTask(path);
//        }
//
//
//    }

}
