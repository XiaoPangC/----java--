//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package com.zjwl.packagetool.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 入口参数解析工具类
 */
public class OptionsParserUtil {
    private final String[] mParams;
    private int mIndex;
    private String mLastOptionValue;
    private String mLastOptionOriginalForm;

    public OptionsParserUtil(String[] params) {
        this.mParams = (String[]) params.clone();
    }

    public String nextOption() {
        if (this.mIndex >= this.mParams.length) {
            return null;
        } else {
            String param = this.mParams[this.mIndex];
            if (!param.startsWith("-")) {
                return null;
            } else {
                ++this.mIndex;
                this.mLastOptionOriginalForm = param;
                this.mLastOptionValue = null;
                if (param.startsWith("--")) {
                    if ("--".equals(param)) {
                        return null;
                    } else {
//                        int valueDelimiterIndex = param.indexOf(61);
//                        if (valueDelimiterIndex != -1) {
//                            this.mLastOptionValue = param.substring(valueDelimiterIndex + 1);
//                            this.mLastOptionOriginalForm = param.substring(0, valueDelimiterIndex);
//                            return param.substring("--".length(), valueDelimiterIndex);
//                        } else {
                            return param.substring("--".length());
//                        }
                    }
                } else {
                    return param.substring("-".length());
                }
            }
        }
    }
    public String getRequiredValue(String valueDescription) throws OptionsParserUtil.OptionsException {
        String param;
        if (this.mLastOptionValue != null) {
            param = this.mLastOptionValue;
            this.mLastOptionValue = null;
            return param;
        } else if (this.mIndex >= this.mParams.length) {
            throw new OptionsParserUtil.OptionsException(valueDescription + " missing after " + this.mLastOptionOriginalForm);
        } else {
            param = this.mParams[this.mIndex];
            if ("--".equals(param)) {
                throw new OptionsParserUtil.OptionsException(valueDescription + " missing after " + this.mLastOptionOriginalForm);
            } else {
                ++this.mIndex;
                return param;
            }
        }
    }
    public String getOptionOriginalForm() {
        return this.mLastOptionOriginalForm;
    }



    public String nextParamsOption() {
        if (this.mIndex >= this.mParams.length) {
            return null;
        } else {
            String param = this.mParams[this.mIndex];
            if (param.startsWith("--")) {
                return null;
            } else {
                ++this.mIndex;
                return param;
            }
        }
    }

    public String[] getRequiredValues(String valueDescription) throws OptionsParserUtil.OptionsException {
        List<String> paramList = new ArrayList<>();
        String param;
        while ((param = nextParamsOption()) != null) {
            paramList.add(param);
        }
        String[] strs = new String[paramList.size()];
        return paramList.toArray(strs);
    }

    public int getRequiredIntValue(String valueDescription) throws OptionsParserUtil.OptionsException {
        String value = this.getRequiredValue(valueDescription);

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException var4) {
            throw new OptionsParserUtil.OptionsException(valueDescription + " (" + this.mLastOptionOriginalForm + ") must be a decimal number: " + value);
        }
    }

    public boolean getOptionalBooleanValue(boolean defaultValue) throws OptionsParserUtil.OptionsException {
        String stringValue;
        if (this.mLastOptionValue != null) {
            stringValue = this.mLastOptionValue;
            this.mLastOptionValue = null;
            if ("true".equals(stringValue)) {
                return true;
            } else if ("false".equals(stringValue)) {
                return false;
            } else {
                throw new OptionsParserUtil.OptionsException("Unsupported value for " + this.mLastOptionOriginalForm + ": " + stringValue + ". Only true or false supported.");
            }
        } else if (this.mIndex >= this.mParams.length) {
            return defaultValue;
        } else {
            stringValue = this.mParams[this.mIndex];
            if ("true".equals(stringValue)) {
                ++this.mIndex;
                return true;
            } else if ("false".equals(stringValue)) {
                ++this.mIndex;
                return false;
            } else {
                return defaultValue;
            }
        }
    }

    public String[] getRemainingParams() {
        if (this.mIndex >= this.mParams.length) {
            return new String[0];
        } else {
            String param = this.mParams[this.mIndex];
            return "--".equals(param) ? (String[]) Arrays.copyOfRange(this.mParams, this.mIndex + 1, this.mParams.length) : (String[]) Arrays.copyOfRange(this.mParams, this.mIndex, this.mParams.length);
        }
    }

    public String getValueInParams(String[] params,String key){
        try {
            //读取渠道参数
            OptionsParserUtil optionsParser = new OptionsParserUtil(params);
            String optionName;
            boolean isParser = false;
            while ((optionName = optionsParser.nextOption()) != null) {
                    if (key.equals(optionName)) {
                       String value= optionsParser.getRequiredValue(key);

                        isParser = true;
                        return  value;
                    }

                if (!isParser) {
                    optionsParser.nextParamsOption();
                }
                isParser = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public static class OptionsException extends Exception {
        private static final long serialVersionUID = 1L;

        public OptionsException(String message) {
            super(message);
        }
    }
}
