package com.s23hype.ioskeyboard;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.TextView;
import android.widget.ImageView;
import android.view.ViewParent;
import android.util.TypedValue;
import android.content.res.ColorStateList;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class KeyboardHook implements IXposedHookLoadPackage {
 private final WeakHashMap<View,GlassKey> keys=new WeakHashMap<>();
 private WeakReference<View> root=new WeakReference<>(null);
 private WeakReference<View> active=new WeakReference<>(null);
 private boolean secure=true;
 private boolean reported=false;
 private final LayoutStyler layout=new LayoutStyler();
 private Drawable slabOriginal;
 private Drawable slab;
 private WeakReference<View> slabView=new WeakReference<>(null);

 @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
  if (!"com.samsung.android.honeyboard".equals(lp.packageName) || !lp.packageName.equals(lp.processName)) return;
  try {
   Class<?> svc=XposedHelpers.findClass("com.samsung.android.honeyboard.service.HoneyBoardService",lp.classLoader);
   Class<?> binding=XposedHelpers.findClass("com.samsung.android.honeyboard.textboard.databinding.KeyViewBindingImpl",lp.classLoader);
   XposedHelpers.findAndHookMethod(svc,"onCreateInputView",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){ if(p.getResult() instanceof View v) setRoot(v); }
   });
   XposedHelpers.findAndHookMethod(svc,"setInputView",View.class,new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){ if(p.args[0] instanceof View v) setRoot(v); }
   });
   XposedHelpers.findAndHookMethod(svc,"onStartInputView",EditorInfo.class,boolean.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){
     secure=isSecure((EditorInfo)p.args[0]);
     layout.setSecure(secure);
     if(secure) restore();
    }
    @Override protected void afterHookedMethod(MethodHookParam p){
     if(!secure) { applySlab(); layout.reapply(); for(View v:new ArrayList<>(keys.keySet())) if(v!=null && v.isAttachedToWindow()) {style(v);layout.applyShift(v);} }
    }
   });
   XposedHelpers.findAndHookMethod(svc,"onFinishInputView",boolean.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){ clearPress(); }
   });
   XposedHelpers.findAndHookMethod(binding,"executeBindings",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){
     try {
      Object result=XposedHelpers.getObjectField(p.thisObject,"keyView");
      if(result instanceof View v){
       if(!secure) {style(v);layout.applyShift(v);}
       else if(!keys.containsKey(v)) keys.put(v,null);
      }
     } catch(Throwable t){ report(t); }
    }
   });
   XposedHelpers.findAndHookMethod(ViewGroup.class,"dispatchTouchEvent",MotionEvent.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){
     if(secure || p.thisObject!=root.get()) return;
     try { touch((View)p.thisObject,(MotionEvent)p.args[0]); } catch(Throwable t){ report(t); }
    }
   });
   layout.install(lp.classLoader);
   XposedBridge.log("iOSKeyboard: HoneyBoard visual hooks installed");
  } catch(Throwable t){ report(t); }
 }

 private void setRoot(View v){
  if(v!=root.get()) {restoreSlab(); root=new WeakReference<>(v);}
  if(!secure) applySlab();
 }
 private void applySlab(){
  View v=root.get(); if(v==null || v.getBackground()==slab && slab!=null) return;
  restoreSlab();
  float dp=v.getResources().getDisplayMetrics().density;
  boolean dark=(v.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,dark?new int[]{0xff262626,0xff1d1d1d}:new int[]{0xffe6e7ea,0xffd5d7dc});
  d.setCornerRadius(24*dp); d.setStroke(Math.max(1,(int)(dp*.6f)),dark?0xff393939:0xfff0f0f0);
  slabOriginal=v.getBackground();slab=d;slabView=new WeakReference<>(v);
  setBackgroundPreservingPadding(v,d);
 }
 private void restoreSlab(){
  View v=slabView.get();
  if(v!=null && v.getBackground()==slab) setBackgroundPreservingPadding(v,slabOriginal);
  slab=null;slabOriginal=null;slabView.clear();
 }
 private void setBackgroundPreservingPadding(View v,Drawable d){
  int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
  v.setBackground(d);v.setPadding(l,t,r,b);
 }
 private boolean isSecure(EditorInfo e){
  if(e==null) return true;
  int type=e.inputType, cls=type&InputType.TYPE_MASK_CLASS, var=type&InputType.TYPE_MASK_VARIATION;
  if((e.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0) return true;
  return cls==InputType.TYPE_CLASS_TEXT && (var==InputType.TYPE_TEXT_VARIATION_PASSWORD || var==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || var==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
   || cls==InputType.TYPE_CLASS_NUMBER && var==InputType.TYPE_NUMBER_VARIATION_PASSWORD;
 }

 private void style(View v){
  Drawable d=v.getBackground();
  if(d instanceof GlassKey) return;
  if(d==null){keys.put(v,null); return;}
  GlassKey g=new GlassKey(v,d);
  int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
  v.setBackground(g); v.setPadding(l,t,r,b); keys.put(v,g);
 }
 private void restore(){
  clearPress(); restoreSlab(); layout.restore();
  for(View v:new ArrayList<>(keys.keySet())){
   if(v==null) continue;
   if(v.getBackground() instanceof GlassKey g){
    int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),b=v.getPaddingBottom();
    v.setBackground(g.original);v.setPadding(l,t,r,b);
   }
   keys.put(v,null);
  }
 }
 private void touch(View base,MotionEvent event){
  int action=event.getActionMasked();
  if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL || action==MotionEvent.ACTION_POINTER_UP){clearPress();return;}
  if(action!=MotionEvent.ACTION_DOWN && action!=MotionEvent.ACTION_MOVE) return;
  int[] xy=new int[2]; base.getLocationInWindow(xy);
  float x=xy[0]+event.getX(), y=xy[1]+event.getY();
  View hit=null; int[] pos=new int[2];
  for(View v:new ArrayList<>(keys.keySet())){
   if(v==null || !v.isShown() || !v.isAttachedToWindow() || !(v.getBackground() instanceof GlassKey)) continue;
   v.getLocationInWindow(pos);
   if(x>=pos[0]&&x<pos[0]+v.getWidth()&&y>=pos[1]&&y<pos[1]+v.getHeight()){hit=v;break;}
  }
  View old=active.get(); if(hit==old)return;
  clearPress(); if(hit==null)return; active=new WeakReference<>(hit);
  hit.getLocationInWindow(pos); float cx=pos[0]+hit.getWidth()/2f,cy=pos[1]+hit.getHeight()/2f;
  for(View v:new ArrayList<>(keys.keySet())){
   if(v==null || !v.isShown() || !(v.getBackground() instanceof GlassKey g))continue;
   v.getLocationInWindow(pos);
   float dx=cx-pos[0],dy=cy-pos[1];
   float dist=(float)Math.hypot(dx-v.getWidth()/2f,dy-v.getHeight()/2f);
   float range=Math.max(hit.getHeight(),Math.min(hit.getWidth(),hit.getHeight()*1.8f))*1.65f;
   if(v==hit)g.animate(1,dx,dy); else if(dist<range)g.animate(0.65f*(1-dist/range),dx,dy);
  }
 }
 private void clearPress(){
  active.clear();
  for(GlassKey g:new ArrayList<>(keys.values())) if(g!=null)g.release();
 }
 private void report(Throwable t){if(!reported){reported=true;XposedBridge.log("iOSKeyboard visual fallback: "+t.getClass().getSimpleName());}}
}
