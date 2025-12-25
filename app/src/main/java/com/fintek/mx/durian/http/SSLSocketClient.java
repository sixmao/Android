package com.fintek.mx.durian.http;


import java.security.SecureRandom;
import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 */
public class SSLSocketClient {



    //获取HostnameVerifier
    public static HostnameVerifier getHostnameVerifier() {
        HostnameVerifier hostnameVerifier = new HostnameVerifier() {
            @Override
            public boolean verify(String s, SSLSession sslSession) {
                return true;
            }
        };
        return hostnameVerifier;
    }



    public static SSLSocketFactory createSSLSocketFactory () {

        SSLSocketFactory sSLSocketFactory = null;

        try {
            SSLContext sc = SSLContext.getInstance("TLS");//与服务器保持一致，SSL算法或者TSL算法
            sc.init(null, new TrustManager[]{new TrustAllManager()}, new SecureRandom());
            sSLSocketFactory = sc.getSocketFactory();
        } catch (Exception e) {
        }

        return sSLSocketFactory;
    }

    public static class TrustAllManager implements X509TrustManager {

        @Override
        public void checkClientTrusted (X509Certificate[] x509Certificates,
                                        String s) throws java.security.cert.CertificateException {

        }

        @Override
        public void checkServerTrusted (X509Certificate[] x509Certificates,
                                        String s) throws java.security.cert.CertificateException {

        }


        @Override
        public X509Certificate[] getAcceptedIssuers () {
            return new X509Certificate[0];
        }
    }
}
