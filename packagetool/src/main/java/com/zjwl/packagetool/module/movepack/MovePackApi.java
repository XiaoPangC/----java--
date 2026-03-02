package com.zjwl.packagetool.module.movepack;

import com.zjwl.packagetool.module.movepack.impl.MovePackImpl;
import com.zjwl.packagetool.util.PrintUtil;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool.core.movepack
 * @description:
 * @data: 2020-08-20
 **/
public class MovePackApi {
    private static volatile MovePackApi api;
    private MovePackImpl impl = null;

    public static MovePackApi getInstance() {
        if (api == null) {
            synchronized (MovePackApi.class) {
                api = new MovePackApi();
                MovePackImpl mi = new MovePackImpl();
                if ((mi instanceof IMovePack)) {
                    api.impl =  mi;
                }
            }
        }
        return api;
    }
    /**
     * 转移最终的包到指定路径或者默认路径
     * 时间-包
     * @param oriFilePath 原包路径
     */
    public void moveFinalPack(String oriFilePath) {
        if (oriFilePath==null||oriFilePath.equals("")){
            PrintUtil.print("需要移动的包路径不能为空！");
        }
        if (impl != null) {
            impl.moveFinalPack(oriFilePath);
        }
    }
    }
