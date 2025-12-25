//package com.example.zonghe.http;
//
//import com.example.zonghe.bean.HttpResult;
//import com.example.zonghe.bean.HttpResult11;
//import com.example.zonghe.bean.JiamiBean;
//import com.example.zonghe.utils.AesCBC;
//import com.example.zonghe.utils.GsonUtil;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.io.IOException;
//import java.nio.charset.Charset;
//
//import okhttp3.Interceptor;
//import okhttp3.MediaType;
//import okhttp3.Request;
//import okhttp3.Response;
//import okhttp3.ResponseBody;
//import okio.Buffer;
//import okio.BufferedSource;
//
//public class ResponseDecryptInterceptor implements Interceptor {
//    @Override
//    public Response intercept(Chain chain) throws IOException {
//
//
//        Request request = chain.request();
//        Response response = chain.proceed(request);
//        if (response.isSuccessful()) {
//            ResponseBody  responseBody = response.body();
//            if (responseBody != null) {
//                try {
//                    BufferedSource source = responseBody.source();
//                    source.request(java.lang.Long.MAX_VALUE);
//                    Buffer buffer = source.buffer();
//                    Charset charset = Charset.forName("UTF-8");
//                    MediaType contentType = responseBody.contentType();
//                    if (contentType != null) {
//                        charset = contentType.charset(charset);
//                    }
//                    String bodyString = buffer.clone().readString(charset);
//                    HttpResult11 httpResult = GsonUtil.fromJson(bodyString, HttpResult11.class);
//                    System.out.println("&httpResult.isEncryptFlag()-----"+httpResult.isEncryptFlag());
//                    if(httpResult.getCode()==0&&httpResult.isEncryptFlag()){
//                        JiamiBean jiamiBean = httpResult.getData();
//                        System.out.println("-->1111---"+httpResult.data);
//                        String abc = jiamiBean.abc;
//                        String qwe = jiamiBean.qwe;
//                        System.out.println("-->1111--abc-"+abc);
//
//
//                        String key=abc.substring(13);
//                        String newkey = AesCBC.getInstance().decrypt(key,
//                                "UTF-8", "1234567890abcdef", "0bNhv5FdTUcU3bYC");
//                        String decrypt = AesCBC.getInstance().decrypt(qwe,
//                                "UTF-8", newkey, "0bNhv5FdTUcU3bYC");
//
//                        String responseData  = decrypt;
//
//                        System.out.println("--responseData---"+responseData);
//
//                        JSONObject jo=new JSONObject();
//                        jo.put("code",httpResult.code);
//                        jo.put("msg",httpResult.msg);
//                        if(responseData.startsWith("{")) {
//                            JSONObject j1 = new JSONObject(responseData);
//                            jo.put("data",j1);
//                        }else if(responseData.startsWith("[")){
//                            JSONArray ja = new JSONArray(responseData);
//                            jo.put("data",ja);
//                        }else{
//                            jo.put("data",responseData);
//                        }
////                        System.out.println("responseData---"+jo.toString());
//                        /*将解密后的明文返回*/
//                        ResponseBody newResponseBody = ResponseBody.create(contentType, jo.toString().trim());
////                        System.out.println("newResponseBody---"+newResponseBody.string());
//
//                        response = response.newBuilder().body(newResponseBody).build();
//
//                        System.out.println("-->解密----"+jo.toString());
//
////                        ResponseBody newResponseBody = ResponseBody.create(contentType, responseData.trim());
////                        response = response.newBuilder().body(newResponseBody).build();
//                    }else{
//                        return response;
//                    }
//                } catch (Exception e) {
//                    System.out.println("e-------"+e);
//                    //刚好出错gson HttpResult11出错  即为未加密  返回原数据
//                    return response;
//                }
//            }
//        }
//        return response;
//    }
//}
