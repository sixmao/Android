package com.fintek.mx.durian.http;


import com.fintek.mx.durian.base.MyApp;
import com.jakewharton.disklrucache.DiskLruCache;

import java.io.File;
import java.io.IOException;

public  class CacheUtil {

    public static void addDiskCache(String key, String value) throws IOException {
        File cacheDir = MyApp.getContext().getCacheDir();
        DiskLruCache diskLruCache = DiskLruCache.open(cacheDir, 1, 1, 1024 * 1024 * 10);
        DiskLruCache.Editor editor = diskLruCache.edit(key);
        // index与valueCount对应，分别为0,1,2...valueCount-1
        editor.newOutputStream(0).write(value.getBytes());
        editor.commit();
        diskLruCache.close();
    }
    /**
     * 获取一条缓存，一个key对应一个value
     */
    public static String getDiskCache(String key) throws IOException {
        File directory = MyApp.getContext().getCacheDir();
        DiskLruCache diskLruCache = DiskLruCache.open(directory, 1, 1, 1024 * 1024 * 10);
        String value = diskLruCache.get(key).getString(0);
        diskLruCache.close();
        return value;
    }

}
