package com.s23hype.ioskeyboard;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.RadialGradient;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import java.lang.ref.WeakReference;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Theme-only adapter for the supplied KeyOS build. No keyboard events, labels,
 * text, clipboard, predictions, settings or input connection are intercepted. */
public final class KeyOsThemeHook implements IXposedHookLoadPackage {
 private static final String PKG="com.feng.ioskeyboard";
 private final ThreadLocal<Frame> frame=new ThreadLocal<>();
 private WeakReference<InputMethodService> service=new WeakReference<>(null);
 private boolean logged;
 private static final class Frame {
  final Paint original;
  final boolean light;
  final int shadow,blue,blueDown;
  final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),edge=new Paint(Paint.ANTI_ALIAS_FLAG);
  boolean inKey,pressed,first=true,overlay;
  Frame(Object v){
   original=(Paint)XposedHelpers.getObjectField(v,"pKey");
   light=XposedHelpers.getBooleanField(v,"light");
   shadow=XposedHelpers.getIntField(v,"cShadow");
   blue=XposedHelpers.getIntField(v,"cBlue");
   blueDown=XposedHelpers.getIntField(v,"cBlueDown");
  }
 }
 @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp){
  if(!PKG.equals(lp.packageName)||!PKG.equals(lp.processName))return;
  try{
   Class<?> view=XposedHelpers.findClass(PKG+".KeyboardView",lp.classLoader);
   Class<?> key=XposedHelpers.findClass(PKG+".KeyboardView$Key",lp.classLoader);
   Class<?> svc=XposedHelpers.findClass(PKG+".IosKeyboardService",lp.classLoader);
   XposedHelpers.findAndHookMethod(svc,"onCreateInputView",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){
     if(!p.hasThrowable()&&p.thisObject instanceof InputMethodService s)service=new WeakReference<>(s);
    }
   });
   XposedHelpers.findAndHookMethod(view,"onDraw",Canvas.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){
     try{
      if(!(p.args[0] instanceof Canvas c)||!c.isHardwareAccelerated()||privateField())return;
      if(XposedHelpers.getBooleanField(p.thisObject,"capturing")||XposedHelpers.getBooleanField(p.thisObject,"menuOpen"))return;
      Frame prev=frame.get();Frame next=new Frame(p.thisObject);
      p.setObjectExtra("s23theme.prev",prev==null?Boolean.FALSE:prev);
      frame.set(next);
     }catch(Throwable ignored){}
    }
    @Override protected void afterHookedMethod(MethodHookParam p){
     Object prev=p.getObjectExtra("s23theme.prev");
     if(prev==Boolean.FALSE)frame.remove();else if(prev instanceof Frame f)frame.set(f);
    }
   });
   XposedHelpers.findAndHookMethod(view,"drawKey",Canvas.class,key,boolean.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){
     Frame f=frame.get();if(f!=null){f.inKey=true;f.pressed=Boolean.TRUE.equals(p.args[2]);}
    }
    @Override protected void afterHookedMethod(MethodHookParam p){
     Frame f=frame.get();if(f!=null){f.inKey=false;f.pressed=false;}
    }
   });
   XposedHelpers.findAndHookMethod(Canvas.class,"drawRoundRect",RectF.class,float.class,float.class,Paint.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){
     Frame f=frame.get();if(f==null||f.overlay||p.args[3]!=f.original)return;
     try{
      RectF r=(RectF)p.args[0];if(r.width()<2||r.height()<2)return;
      boolean panel=f.first;f.first=false;
      if(!panel&&!f.inKey)return;
      int color=f.original.getColor();
      if(!panel&&color==f.shadow)return;
      // Preserve native geometry and all text and icon drawing; substitute only the surface paint.
      boolean blue=!panel&&(color==f.blue||color==f.blueDown);
      float radius=Math.min(r.width(),r.height())*(panel?.085f:.30f);
      int[] colors=panel?(f.light?new int[]{0xffe6e8eb,0xffd5d8dd,0xffe0e1e4}:new int[]{0xff252525,0xff1e1e1e,0xff202020}):
       blue?new int[]{0xff159dff,0xff078bfa,0xff087ee8}:
       f.light?(f.pressed?new int[]{0xffdbeaff,0xffc7d9ef,0xffdfebfc}:new int[]{0xfffbfbfc,0xffe5e7eb,0xffedf0f4}):
       f.pressed?new int[]{0xff5d738a,0xff455c76,0xff526b83}:new int[]{0xff565656,0xff494949,0xff505050};
      Paint fill=f.fill;fill.set(f.original);fill.setStyle(Paint.Style.FILL);
      fill.setShader(new LinearGradient(r.left,r.top,r.left,r.bottom,colors,new float[]{0,.54f,1},Shader.TileMode.CLAMP));
      p.setObjectExtra("s23theme.rect",new RectF(r));p.setObjectExtra("s23theme.radius",radius);p.setObjectExtra("s23theme.panel",panel);p.setObjectExtra("s23theme.blue",blue);
      p.args[1]=radius;p.args[2]=radius;p.args[3]=fill;
     }catch(Throwable ignored){}
    }
    @Override protected void afterHookedMethod(MethodHookParam p){
     Frame f=frame.get();Object o=p.getObjectExtra("s23theme.rect");if(f==null||!(o instanceof RectF r)||p.hasThrowable())return;
     f.overlay=true;
     try{
      Canvas c=(Canvas)p.thisObject;float rad=(Float)p.getObjectExtra("s23theme.radius");
      boolean panel=Boolean.TRUE.equals(p.getObjectExtra("s23theme.panel")),blue=Boolean.TRUE.equals(p.getObjectExtra("s23theme.blue"));
      Paint edge=f.edge;edge.reset();edge.setAntiAlias(true);
      if(!panel){
       edge.setShader(new RadialGradient(r.left+r.width()*.22f,r.top,Math.max(1,r.width()*.86f),new int[]{blue?0x35ccf5ff:0x18ffffff,0x00ffffff},null,Shader.TileMode.CLAMP));
       c.drawRoundRect(r,rad,rad,edge);edge.setShader(null);
      }
      edge.setStyle(Paint.Style.STROKE);edge.setStrokeWidth(Math.max(.65f,Math.min(r.width(),r.height())*(panel?.002f:.012f)));
      edge.setShader(new LinearGradient(r.left,r.top,r.left,r.bottom,blue?0x90b5eaff:0x53ffffff,panel?0x10ffffff:0x36ffffff,Shader.TileMode.CLAMP));
      c.drawRoundRect(r,rad,rad,edge);edge.setShader(null);
     }catch(Throwable ignored){}finally{f.overlay=false;}
    }
   });
   XposedBridge.log("iOSKeyboard: KeyOS visual adapter installed");
  }catch(Throwable t){if(!logged){logged=true;XposedBridge.log("iOSKeyboard: KeyOS visual adapter unavailable: "+t.getClass().getSimpleName());}}
 }
 private boolean privateField(){
  InputMethodService s=service.get();if(s==null)return true;
  EditorInfo e=s.getCurrentInputEditorInfo();if(e==null)return true;
  int cls=e.inputType&InputType.TYPE_MASK_CLASS,var=e.inputType&InputType.TYPE_MASK_VARIATION;
  return (e.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0||cls==InputType.TYPE_NULL||
    (cls==InputType.TYPE_CLASS_TEXT&&(var==InputType.TYPE_TEXT_VARIATION_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||
    (cls==InputType.TYPE_CLASS_NUMBER&&var==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
 }
}
