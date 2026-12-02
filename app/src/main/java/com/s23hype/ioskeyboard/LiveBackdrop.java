package com.s23hype.ioskeyboard;

import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import java.util.ArrayList;
import java.util.WeakHashMap;
import de.robv.android.xposed.*;

final class LiveBackdrop {
 private static final String BINDING="com.samsung.android.honeyboard.databinding.LayoutBaseFrameBindingImpl";
 private final WeakHashMap<ImageView,State> panels=new WeakHashMap<>();
 private boolean secure=true,reported,applying;
 private static final class State {
  Drawable original,composite;
  ColorStateList tint;
  boolean pending;
  ImageView.ScaleType scale;
 }
 void install(ClassLoader cl){
  try{
   XposedHelpers.findAndHookMethod(BINDING,cl,"executeBindings",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){
     if(p.hasThrowable()||applying)return;
     try{
      Object o=XposedHelpers.getObjectField(p.thisObject,"layoutBackground");
      if(o instanceof ImageView v){
       State s=panels.get(v);
       if(s==null){s=new State();panels.put(v,s);}
       if(!secure) schedule(v,s);
      }
     }catch(Throwable ignored){}
    }
   });
  }catch(Throwable t){XposedBridge.log("iOSKeyboard: optional compositor backdrop unavailable");}
 }
 void setSecure(boolean s){
  secure=s;
  if(s)for(ImageView v:new ArrayList<>(panels.keySet()))if(v!=null)restore(v,panels.get(v));
 }
 void refresh(){if(!secure)for(ImageView v:new ArrayList<>(panels.keySet()))if(v!=null)schedule(v,panels.get(v));}
 private void schedule(ImageView v,State s){
  if(s==null||s.pending)return;
  s.pending=true;
  v.post(()->{s.pending=false;if(!secure)try{apply(v,s);}catch(Throwable t){restore(v,s);log("backdrop fallback: "+t.getClass().getSimpleName());}});
 }
 private void apply(ImageView v,State s){
  if(secure||applying||!v.isAttachedToWindow()||!v.isShown()||v.getWidth()<1||v.getHeight()<1)return;
  if(s.composite!=null&&v.getDrawable()==s.composite)return;
  Drawable original=v.getDrawable();
  if(original==null)return;
  float dp=v.getResources().getDisplayMetrics().density;
  boolean dark=(v.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  float radius=27*dp;
  Drawable blur=null;
  try{
   WindowManager wm=v.getContext().getSystemService(WindowManager.class);
   if(wm!=null&&wm.isCrossWindowBlurEnabled()){
    Object vr=XposedHelpers.callMethod(v,"getViewRootImpl");
    Object candidate=XposedHelpers.callMethod(vr,"createBackgroundBlurDrawable");
    if(candidate instanceof Drawable d){
     XposedHelpers.callMethod(d,"setBlurRadius",Math.round(22*dp));
     try{XposedHelpers.callMethod(d,"setCornerRadius",radius);}catch(Throwable ignored){}
     blur=d;
    }
   }
  }catch(Throwable ignored){}
  GradientDrawable tint=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
   dark?(blur!=null?new int[]{0xb5272727,0xb51d1d1d}:new int[]{0xff272727,0xff1d1d1d}):
   (blur!=null?new int[]{0xaadfe2e6,0xaad5d8de}:new int[]{0xffe7e8eb,0xffd5d7dc}));
  tint.setCornerRadius(radius);tint.setStroke(Math.max(1,Math.round(dp*.55f)),dark?0x45ffffff:0x65ffffff);
  final int iw=original.getIntrinsicWidth(),ih=original.getIntrinsicHeight();
  LayerDrawable composite=new LayerDrawable(blur==null?new Drawable[]{tint}:new Drawable[]{blur,tint}){
   @Override public int getIntrinsicWidth(){return iw;}
   @Override public int getIntrinsicHeight(){return ih;}
  };
  composite.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
  s.original=original;s.tint=v.getImageTintList();s.scale=v.getScaleType();s.composite=composite;
  applying=true;
  try{
   v.setImageTintList(null);
   v.setScaleType(ImageView.ScaleType.FIT_XY);
   v.setImageDrawable(composite);
  }finally{applying=false;}
  log(blur!=null?"compositor blur drawable attached; visibility depends on window opacity":"cross-window blur unavailable; charcoal fallback");
 }
 private void restore(ImageView v,State s){
  if(s==null||s.composite==null)return;
  applying=true;
  try{
   if(v.getDrawable()==s.composite){v.setImageDrawable(s.original);v.setScaleType(s.scale);v.setImageTintList(s.tint);}
  }catch(Throwable ignored){}finally{applying=false;s.composite=null;s.original=null;}
 }
 private void log(String m){if(!reported){reported=true;XposedBridge.log("iOSKeyboard: "+m);}}
}
