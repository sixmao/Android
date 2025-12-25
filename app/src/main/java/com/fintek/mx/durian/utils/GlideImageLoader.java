//package com.fintek.mx.durian.utils;
//
//import android.content.Context;
//import android.widget.ImageView;
//
//import com.bumptech.glide.Glide;
//import com.fintek.mx.durian.R;
//
///**
// * Created by asus on 2018/4/28.
// */
//
//public class GlideImageLoader extends ImageLoader {
//    @Override
//    public void displayImage(Context context, Object path, ImageView imageView) {
//        /**
//         注意：
//         1.图片加载器由自己选择，这里不限制，只是提供几种使用方法
//         2.返回的图片路径为Object类型，由于不能确定你到底使用的那种图片加载器，
//         传输的到的是什么格式，那么这种就使用Object接收和返回，你只需要强转成你传输的类型就行，
//         切记不要胡乱强转！
//         */
//        //Glide 加载图片简单用法
//
////        Glide.with(context)
////                .load(path)
////                .centerCrop()
////                .placeholder(R.drawable.ss)
////                .into(imageView);
//
//        CornerTransform transformation = new CornerTransform(context, Autil.dip2px(context, 8));
////        transformation.setExceptCorner(false, true, true, true);
//        Glide.with(context)
//                .load(path)
////                .centerCrop()
////                .placeholder(R.colR.drawable.loploor.tab_normal_color)
////                .placeholder(R.drawable.sedie)
//                .placeholder(R.drawable.morenhhh)
////                .placeholder(R.drawable.xxxwww)
//                .transform(transformation)
//                .into(imageView);
//
////        RequestOptions options = new RequestOptions()
////                .placeholder(android.R.color.transparent)
////                .error(android.R.color.transparent)
////                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
////                .fitCenter();
////        GlideApp.with(context).load(path).apply(options).into(imageView);
//    }
//}
