package com.zjwl.packagetool;

import com.zjwl.packagetool.util.OptionsParserUtil;

/**
 * @version: V1.0
 * @author: 11
 * @className:
 * @packageName: com.zjwl.packagetool
 * @description:
 * @data: 2020-08-21
 **/
public interface ITask {
    void startPackageTask(String[] params) throws OptionsParserUtil.OptionsException, Exception;
    void unZipFile(String[] params) throws Exception;
    void megerIcon(String[] params) throws Exception;
    void RJava(String[] params) throws Exception;
}
