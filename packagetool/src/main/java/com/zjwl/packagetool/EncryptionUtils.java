package com.zjwl.packagetool;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class EncryptionUtils {

    public static String generateSign(Map<String, String> data, String secretKey) {
        if (data.containsKey("sign")) {
            data.remove("sign");
        }

        List<String> dataList = new ArrayList<>();
        for (Map.Entry<String, String> entry : data.entrySet()) {
            dataList.add(entry.getKey() + "=" + entry.getValue());
        }
        Collections.sort(dataList);

        StringBuilder paramString = new StringBuilder();
        for (String entry : dataList) {
            paramString.append(entry).append("&");
        }
        paramString.append(secretKey);

        String concatenatedParams = paramString.toString();
        String md5Str;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md.digest(concatenatedParams.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : md5Bytes) {
                result.append(String.format("%02x", b));
            }
            md5Str=result.toString();
        } catch (Exception e) {
            e.printStackTrace();
            md5Str="";
        }
        String sha1Str;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] sha1Bytes = md.digest(md5Str.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : sha1Bytes) {
                result.append(String.format("%02x", b));
            }
            sha1Str=result.toString();
        } catch (Exception e) {
            e.printStackTrace();
            sha1Str="";
        }
        return sha1Str;
    }

    public static void main(String[] args) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("role_id", "1");
            params.put("user_id", "232323");

            String secretKey = "9a8044298338c47b4112a6b20aaf2ce5"; // Replace with your actual secret key

            String sign = generateSign(params, secretKey);
            System.out.println("Generated Sign: " + sign);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
