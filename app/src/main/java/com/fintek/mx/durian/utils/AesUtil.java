package com.fintek.mx.durian.utils;

import android.text.TextUtils;
import android.util.Base64;

import java.math.BigInteger;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.SecretKeySpec;

public class AesUtil {

    private static final String KEY="1234567890abcdef";
    private static final String ALGORITHMSTR = "AES/ECB/PKCS5Padding";

    /**
     * 解密
     */


    public static String aesDecrypt(String encrypt){
        try{
            return aesDecrypt(encrypt,KEY);
        }catch (Exception e){
            return "";
        }
    }

    /**
     * 加密
     */

    public static String aesEncrypt(String content){
        try{
            return aesEncrypt(content,KEY);
        }catch (Exception e){
            return "";
        }
    }


    public static String binary(byte[] bytes,int radix){
        return new BigInteger(1,bytes).toString(radix);
    }



    public static String base64Encode(byte[] bytes){

        return Base64.encodeToString(bytes,Base64.DEFAULT);
//        return Base64.encode(bytes);
    }

    public static byte[] base64Decode(String base64Code) throws Exception{
        return TextUtils.isEmpty(base64Code)?null:Base64.decode(base64Code,Base64.DEFAULT);
    }


    public static byte[] aesEncryptToBytes(String content,String encryptKey) throws  Exception{
        KeyGenerator kgen=KeyGenerator.getInstance("AES");
        kgen.init(128);
        Cipher cipher=Cipher.getInstance(ALGORITHMSTR);
        cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(encryptKey.getBytes(),"AES"));
        return cipher.doFinal(content.getBytes("utf-8"));
    }


    public static String aesEncrypt(String content,String encryptKey){
        try {
            return base64Encode(aesEncryptToBytes(content, encryptKey));
        }catch (Exception e){
            return "";
        }
    }

    public static String aesDecryptByBytes(byte[] encryptBytes,String decryptKey) throws Exception{
        KeyGenerator kgen=KeyGenerator.getInstance("AES");
        kgen.init(128);
        Cipher cipher=Cipher.getInstance(ALGORITHMSTR);
        cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(decryptKey.getBytes(),"AES"));
        byte[] decryptBytes =cipher.doFinal(encryptBytes);
        return new String(decryptBytes);
    }


    public static String aesDecrypt(String encryptStr,String decryptKey) {
        try {
            return TextUtils.isEmpty(encryptStr) ? null : aesDecryptByBytes(base64Decode(encryptStr), decryptKey);
        }catch (Exception e){
            return "";
        }
    }



}
