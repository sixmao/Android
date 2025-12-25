//package com.example.zonghe.http;
//
//import com.example.zonghe.utils.AesCBC;
//import com.example.zonghe.utils.Autil;
//import com.google.gson.Gson;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.util.UUID;
//
//public class JiamhttpUtil {
//    public static String getJiamiPara(String root){
////        String key="1232234567890876";
//
//        String key=getUUID(16);
//
//        String encrypt = null;
//        try {
//            encrypt = AesCBC.getInstance().encrypt(key, "utf-8", "1234567890abcdef", "0bNhv5FdTUcU3bYC");
//            String abc= Autil.getTimechuo() + encrypt;
//            String qwe = AesCBC.getInstance().encrypt(root, "utf-8", key, "0bNhv5FdTUcU3bYC");
//            System.out.println("abc---"+abc);
//            System.out.println("qwe---"+qwe);
//            String decrypt = AesCBC.getInstance().decrypt(qwe, "utf-8", key, "0bNhv5FdTUcU3bYC");
//
//            System.out.println("decrypt解密----"+decrypt);
//
//            JSONObject root1 = new JSONObject();
//            try {
//                root1.put("abc", abc);
//                root1.put("qwe", qwe);
//                return root1.toString().trim();
//            } catch (JSONException e) {
//                e.printStackTrace();
//                return root;
//            }
//        } catch (Exception e) {
//            System.out.println("Exception------"+e.toString());
//            return root;
//        }
//    }
//
//
//
//    public static String getUUID(int len){
//        if(0>=len){
//            return "";
//        }
//        String uuid=getUUID();
//        StringBuffer str=new StringBuffer();
//        for (int i = 0; i < len; i++) {
//            str.append(uuid.charAt(i));
//        }
//        return str.toString();
//    }
//
//    public static String getUUID(){
//        return UUID.randomUUID().toString().replaceAll("-","");
//    }
//}
