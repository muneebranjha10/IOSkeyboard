package com.s23hype.ioskeyboard;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.widget.TextView;
import java.util.WeakHashMap;
import de.robv.android.xposed.*;

final class LabelDraw {
 private final WeakHashMap<TextView,Boolean> tracked=new WeakHashMap<>();
 private boolean secure=true;
 private Typeface normal;
 private static final String B="com.samsung.android.honeyboard.textboard.databinding.KeyLabelViewBindingImpl";
 private static final String M="com.samsung.android.honeyboard.textboard.keyboard.presenter.viewmodel.keylabel.MainKeyLabelViewModel";
 void setSecure(boolean s){secure=s;}
 void install(ClassLoader cl){
  try{
   XposedHelpers.findAndHookMethod(B,cl,"executeBindings",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){
     try {
      if(p.hasThrowable())return;
      Object o=XposedHelpers.getObjectField(p.thisObject,"keyLabelView");
      Object model=XposedHelpers.getObjectField(p.thisObject,"mViewModel");
      if(!(o instanceof TextView v))return;
      boolean main=false;
      for(Class<?> c=model==null?null:model.getClass();c!=null;c=c.getSuperclass())if(M.equals(c.getName())){main=true;break;}
      if(main)tracked.put(v,Boolean.TRUE);else tracked.remove(v);
     }catch(Throwable ignored){}
    }
   });
   XposedHelpers.findAndHookMethod(TextView.class,"onDraw",Canvas.class,new XC_MethodHook(){
    @Override protected void beforeHookedMethod(MethodHookParam p){
     try{
      if(secure || !(p.thisObject instanceof TextView v) || !tracked.containsKey(v))return;
      TextPaint paint=v.getPaint();
      if(normal==null)normal=Typeface.create("sans-serif",Typeface.NORMAL);
      p.setObjectExtra("ioskb.oldTypeface",new Typeface[]{paint.getTypeface()});
      paint.setTypeface(normal);
     }catch(Throwable ignored){}
    }
    @Override protected void afterHookedMethod(MethodHookParam p){
     try{
      Object old=p.getObjectExtra("ioskb.oldTypeface");
      if(old instanceof Typeface[] a)((TextView)p.thisObject).getPaint().setTypeface(a[0]);
     }catch(Throwable ignored){}
    }
   });
  }catch(Throwable t){XposedBridge.log("iOSKeyboard: optional paint hook unavailable");}
 }
}
