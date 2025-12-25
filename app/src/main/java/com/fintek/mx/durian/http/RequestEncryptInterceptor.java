//package com.fintek.mx.durian.http;
//
//import java.io.IOException;
//import java.net.URLDecoder;
//import java.nio.charset.Charset;
//
//import okhttp3.HttpUrl;
//import okhttp3.Interceptor;
//import okhttp3.MediaType;
//import okhttp3.Request;
//import okhttp3.RequestBody;
//import okhttp3.Response;
//import okio.Buffer;
//
//public class RequestEncryptInterceptor implements Interceptor {
//    @Override
//    public Response intercept(Chain chain) throws IOException {
//        Request request = chain.request();
//        Charset charset = Charset.forName("UTF-8");
//        String method = request.method().toLowerCase().trim();
//
//        HttpUrl url = request.url();
//
////        System.out.println("url.toString()-----"+url.toString());
////        if(url.toString().contains("file-client/file/uploadImg")){
////            return chain.proceed(request);
////        }
//        if (method.equals("post")&&Content.getCONFIGBEAN()!=null&&Content.getCONFIGBEAN().openDataEncrypt) {
//            //不是Get和Delete请求时，则请求数据在请求体中
//            RequestBody requestBody = request.body();
//            /*判断请求体是否为空  不为空则执行以下操作*/
//            if (requestBody != null) {
//                MediaType contentType = requestBody.contentType();
////                if (contentType != null) {
////                    charset = contentType.charset(charset);
////                    /*如果是二进制上传  则不进行加密*/
////                    System.out.println("contentType.type()-----"+contentType.type());
////
////                    if (contentType.type().toLowerCase().equals("multipart")) {
////                        return chain.proceed(request);
////                    }
////                }
//                /*获取请求的数据*/
//                try {
//                    Buffer buffer = new Buffer();
//                    requestBody.writeTo(buffer);
//                    String requestData = URLDecoder.decode(buffer.readString(charset).trim(), "utf-8");
////                    val encryptData=“这里调用加密的方法，自行修改”
//                    System.out.println("requestData----"+requestData);
//                    if(requestData.equals("")){
//
//                    }else {
//                        String jiamiPara = JiamhttpUtil.getJiamiPara(requestData);
//
//                        System.out.println("jiamiPara----" + jiamiPara);
//
//                        /*构建新的请求体*/
//                        RequestBody newRequestBody = RequestBody.create(contentType, jiamiPara);
//                        /*构建新的requestBuilder*/
//                        Request.Builder newRequestBuilder = request.newBuilder();
//                        //根据请求方式构建相应的请求
//                        newRequestBuilder.post(newRequestBody);
//                        request = newRequestBuilder.build();
//                    }
//                } catch (Exception e) {
//                    return chain.proceed(request);
//                }
//            }
//            return chain.proceed(request);
//        }
//        return chain.proceed(request);
//    }
//}