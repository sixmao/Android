package com.fintek.mx.durian.utils;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;


import com.fintek.mx.durian.base.MyApp;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;

public class Autil {
    public static int dip2px(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5);
    }

    /**
     * px转换dip
     */
    public static int px2dip(Context context, int px) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (px / scale + 0.5f);
    }

    /**
     * px转换sp
     */
    public static int px2sp(Context context, int pxValue) {
        final float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        return (int) (pxValue / fontScale + 0.5f);
    }

    /**
     * sp转换px
     */
    public static int sp2px(Context context, int spValue) {
        final float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        return (int) (spValue * fontScale + 0.5f);
    }


    public static void hideKeyboard(Context context, View view) {
        InputMethodManager inputMethodManager = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null && inputMethodManager.isActive()) {
            inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public static void showKeyboard(Context context, View view) {
        InputMethodManager inputMethodManager = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        inputMethodManager.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }

    public static int getStatusBarHeight(Context context) {
        int result = 0;
        int resourceId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = context.getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    public static boolean isNetworkConnected(Context context) {
        if (context != null) {
            ConnectivityManager mConnectivityManager = (ConnectivityManager) context
                    .getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo mNetworkInfo = mConnectivityManager.getActiveNetworkInfo();
            if (mNetworkInfo != null) {
                return mNetworkInfo.isAvailable();
            }
        }
        return false;
    }

    public static String convertString(String str) {

        char[] ch = str.toCharArray();
        StringBuffer sbf = new StringBuffer();
        for (int i = 0; i < ch.length; i++) {
            sbf.append(charToLowerCase(ch[i]));
        }
        return sbf.toString();
    }

    /**
     * 转大写
     **/
    private static char charToUpperCase(char ch) {
        if (ch <= 122 && ch >= 97) {
            ch -= 32;
        }
        return ch;
    }

    /***转小写**/
    private static char charToLowerCase(char ch) {
        if (ch <= 90 && ch >= 65) {
            ch += 32;
        }
        return ch;
    }

    //根据秒获取时间格式   结果为 ：  long i =  2591881;   29天23小时58分钟1秒
    public static String formatDateTime(long mss) {
        String DateTimes = null;
        long days = mss / (60 * 60 * 24);
        long hours = (mss % (60 * 60 * 24)) / (60 * 60);
        long minutes = (mss % (60 * 60)) / 60;
        long seconds = mss % 60;

        String dayss = days + "";
        String hourss = hours + "";
        String minutess = minutes + "";
        String secondss = seconds + "";
        if (days > 0) {
            if (minutes > 0 && minutes < 10) {
                minutess = "0" + minutess;
            }
            if (seconds >= 0 && seconds < 10) {
                secondss = "0" + secondss;
            }
            DateTimes = days + "day" + hours + "h" + minutess + "m"
                    + secondss + "s";
        } else if (hours > 0) {
            if (minutes > 0 && minutes < 10) {
                minutess = "0" + minutess;
            }
            if (seconds >= 0 && seconds < 10) {
                secondss = "0" + secondss;
            }
            DateTimes = hours + "h" + minutess + "m"
                    + secondss + "s";
        } else if (minutes > 0) {
            if (minutes > 0 && minutes < 10) {
                minutess = "0" + minutess;
            }
            if (seconds >= 0 && seconds < 10) {
                secondss = "0" + secondss;
            }
            DateTimes = minutess + ":"
                    + secondss;
        } else {
            if (seconds >= 0 && seconds < 10) {
                secondss = "0" + secondss;
            }
            DateTimes = "00:" + secondss + "";
        }

        return DateTimes;
    }


    /**
     * 生成一个startNum 到 endNum之间的随机数(不包含endNum的随机数)
     *
     * @param startNum
     * @param endNum
     * @return
     */
    public static int getNum(int startNum, int endNum) {
        if (endNum > startNum) {
            Random random = new Random();
            return random.nextInt(endNum - startNum) + startNum;
        }
        return 0;
    }


    public static void doFuzhi(Activity mactivity, String s) {
        ClipboardManager cm = (ClipboardManager) mactivity.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData mClipData = ClipData.newPlainText("Label", s);
        cm.setPrimaryClip(mClipData);
    }


    public static boolean isScreenOriatationPortrait(Context context) {
        return context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
    }


    public static String getFetureDate(int past) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) + past);
        Date today = calendar.getTime();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String result = format.format(today);
        return result;
    }

    public static Date getPastDate(int past) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) - past);
        Date today = calendar.getTime();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String result = format.format(today);
        return today;
    }


    public static String getTimechuo() {
        long l = System.currentTimeMillis();
        return l + "";
    }

    public static String getDeviceId() {
        return Settings.System.getString(MyApp.getContext().getContentResolver(), Settings.Secure.ANDROID_ID);
//        return "123456";
    }

    public static String getHeadsign(String time) {
        String deviceId = getDeviceId();
        String s1 = deviceId + "jgyh,kasd" + time;
        String md5 = getMd5(s1);
        return md5;
    }


    public static String getMd5(String string) {
        if (TextUtils.isEmpty(string)) {
            return "";
        }
        MessageDigest md5 = null;
        try {
            md5 = MessageDigest.getInstance("MD5");
            byte[] bytes = md5.digest(string.getBytes());
            String result = "";
            for (byte b : bytes) {
                String temp = Integer.toHexString(b & 0xff);
                if (temp.length() == 1) {
                    temp = "0" + temp;
                }
                result += temp;
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "";
    }


    public static void copyToClipboard(Context context, String text) {
        ClipboardManager clip = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        //clip.getText(); // 粘贴
        clip.setText(text); // 复制
    }


    public static String timeStamp2Date(long time) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date(time));
    }

    public static int getSreenWidth(Activity context) {
        DisplayMetrics dm = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getMetrics(dm);
        int screenWidth = dm.widthPixels;
        int screenHeight = dm.heightPixels;
        return screenWidth;
    }

    public static int getScreenHeight(Activity context) {
        DisplayMetrics dm = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getMetrics(dm);
        int screenWidth = dm.widthPixels;
        int screenHeight = dm.heightPixels;
        return screenHeight;
    }


    public static int getdpScreenWidth(Activity context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;         // 屏幕宽度（像素）
        int height = dm.heightPixels;       // 屏幕高度（像素）
        float density = dm.density;         // 屏幕密度（0.75 / 1.0 / 1.5）
        int densityDpi = dm.densityDpi;     // 屏幕密度dpi（120 / 160 / 240）
        // 屏幕宽度算法:屏幕宽度（像素）/屏幕密度
        int screenWidth = (int) (width / density);  // 屏幕宽度(dp)
        int screenHeight = (int) (height / density);// 屏幕高度(dp)
        return screenWidth;
    }


    public static String getareacode(String ss) {
        if (ss.contains("+")) {
            String[] split = ss.split("\\+");
            ss = split[1];
        }
        return ss;
    }


    //银行卡***
    public static String getXin(String ss) {
        System.out.println("ss-----" + ss);
        if (ss.length() > 12) {
            String substring1 = ss.substring(0, 6);
            String substring2 = ss.substring(ss.length() - 6);
            return substring1 + "****" + substring2;
        } else if (ss.length() > 6) {
            String substring2 = ss.substring(0, 6);
            return substring2 + "****";
        } else {
            return ss;
        }
    }

    //手机号***
    public static String getXinphone(String ss) {
        System.out.println("ss-----" + ss);
        if (ss.length() > 6) {
            String substring1 = ss.substring(0, 3);
            String substring2 = ss.substring(ss.length() - 3);
            return substring1 + "****" + substring2;
        } else if (ss.length() > 3) {
            String substring2 = ss.substring(0, 3);
            return substring2 + "****";
        } else {
            return ss;
        }
    }


    //EMAIL***
    public static String getXinemail(String ss) {
        if (ss.contains("@")) {
            String[] split = ss.split("@");
            String s = split[0];
            String s1 = split[1];
            if (s.length() > 3) {
                String substring = s.substring(0, 3);
                return substring + "****" + s1;
            } else {
                return ss;
            }
        } else {
            return ss;
        }
    }


    public static String timetodate(String time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(Long.valueOf(time));
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");//这里的格式可换"yyyy年-MM月dd日-HH时mm分ss秒"等等格式

        String date = sf.format(calendar.getTime());
        return date;

    }


    public static boolean needUpdate(String androidVersion) {
        String nowversion = DeviceUtils.getVersion(MyApp.getContext()).replace(".", "");

        String netversion = androidVersion;
        if(androidVersion==null){
            return false;
        }
        if (androidVersion.contains(".")) {
            netversion = androidVersion.replace(".", "");
        }
        System.out.println("nowversion---" + nowversion);
        System.out.println("netversion---" + netversion);
        try {
            int nowv = Integer.parseInt(nowversion);
            int netv = Integer.parseInt(netversion);
            if (netv > nowv) {
                return true;
            } else {
                return false;
            }

        } catch (Exception e) {
            return false;
        }
    }

    public static String setTwo(String money) {
        if (money.contains(".")) {
            String[] split = money.split("\\.");
            String s = split[1];
            if (s.length() > 1) {
                String substring = s.substring(0, 2);
                return split[0] + "." + substring;
            } else {
                return money + "0";
            }
        } else {
            return money + ".00";
        }

    }


    public static String setZhen(String money) {
        if (money.contains(".")) {
            String[] split = money.split("\\.");
            String s = split[0];
            return s;
        } else {
            return money;
        }

    }
}
