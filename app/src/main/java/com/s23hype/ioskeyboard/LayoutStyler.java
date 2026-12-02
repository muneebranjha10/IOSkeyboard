package com.s23hype.ioskeyboard;

import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.TypedValue;
import java.util.ArrayList;
import java.util.WeakHashMap;
import de.robv.android.xposed.*;

final class LayoutStyler {
 private static final String B="com.samsung.android.honeyboard.textboard.databinding.";
 private static final String L="com.samsung.android.honeyboard.textboard.keyboard.presenter.viewmodel.keylabel.";
 private static final Typeface FONT=Typeface.create(Typeface.create("sans-serif",Typeface.NORMAL),400,false);
 private final WeakHashMap<TextView,LabelState> labels=new WeakHashMap<>();
 private final WeakHashMap<ImageView,Backdrop> backgrounds=new WeakHashMap<>();
 private final WeakHashMap<ImageView,Boolean> shifts=new WeakHashMap<>();
 private final WeakHashMap<View,Boolean> shiftKeys=new WeakHashMap<>();
 private final WeakHashMap<ImageView,ColorStateList> iconTints=new WeakHashMap<>();
 private boolean secure=true;
 private static final class LabelState {
  final Typeface face; final float size; final ColorStateList colors; final boolean main,space;
  LabelState(TextView v,boolean main,boolean space){face=v.getTypeface();size=v.getTextSize();colors=v.getTextColors();this.main=main;this.space=space;}
 }
 private static final class Backdrop {
  final Drawable original,glass;final ImageView.ScaleType scale;final ColorStateList tint;
  Backdrop(ImageView v,Drawable d){original=v.getDrawable();glass=d;scale=v.getScaleType();tint=v.getImageTintList();}
 }
 void setSecure(boolean value){secure=value;}
 void install(ClassLoader cl){
  bind(cl,B+"KeyLabelViewBindingImpl",p->{
   Object label=XposedHelpers.getObjectField(p.thisObject,"keyLabelView");
   Object model=XposedHelpers.getObjectField(p.thisObject,"mViewModel");
   if(!(label instanceof TextView v)||model==null)return;
   // Only the confirmed main/space key label models; never editor or prediction text.
   boolean space=isA(model,L+"SpaceKeyMainKeyLabelViewModel");
   boolean main=isA(model,L+"MainKeyLabelViewModel");
   if(!main)return;
   LabelState s=labels.get(v);
   if(s==null){s=new LabelState(v,main,space);labels.put(v,s);}
   if(!secure) styleLabel(v,s);
  });
  bind(cl,"com.samsung.android.honeyboard.databinding.LayoutBaseFrameBindingImpl",p->{
   Object v=XposedHelpers.getObjectField(p.thisObject,"layoutBackground");
   if(v instanceof ImageView image){ if(!secure) styleBackdrop(image);else if(!backgrounds.containsKey(image))backgrounds.put(image,null);}
  });
  bind(cl,B+"KeyIconViewBindingImpl",p->{
   Object icon=XposedHelpers.getObjectField(p.thisObject,"keyIconView");
   Object model=XposedHelpers.getObjectField(p.thisObject,"mViewModel");
   if(!(icon instanceof ImageView v)||model==null)return;
   int id=XposedHelpers.getIntField(model,"currDrawableResId");
   String name=id==0?"":v.getResources().getResourceEntryName(id);
   boolean isShift=name.startsWith("shift_key_main_icon");
   if(!isShift && !shifts.containsKey(v))return;
   boolean selected=isShift&&(name.contains("_shifted")||name.contains("_caps_locked"));
   shifts.put(v,selected);
   if(!secure){applyIcon(v,selected);v.post(()->{if(!secure&&v.isAttachedToWindow())applyIcon(v,Boolean.TRUE.equals(shifts.get(v)));});}
  });
 }
 private static boolean isA(Object o,String name){for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())if(c.getName().equals(name))return true;return false;}
 private interface Binding {void apply(XC_MethodHook.MethodHookParam p) throws Throwable;}
 private void bind(ClassLoader cl,String name,Binding fn){
  try{XposedHelpers.findAndHookMethod(name,cl,"executeBindings",new XC_MethodHook(){
   @Override protected void afterHookedMethod(MethodHookParam p){try{fn.apply(p);}catch(Throwable ignored){}}
  });}catch(Throwable t){XposedBridge.log("iOSKeyboard optional binding unavailable: "+name);}
 }
 private boolean dark(View v){return (v.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
 private void styleLabel(TextView v,LabelState s){
  v.setTypeface(FONT);
  // Match reference weight and relative size while retaining native glyphs and hit regions.
  float density=v.getResources().getDisplayMetrics().scaledDensity;
  float px=s.space?Math.min(s.size,17*density):Math.min(28*density,Math.max(s.size,23*density));
  if(v.getTextSize()!=px)v.setTextSize(TypedValue.COMPLEX_UNIT_PX,px);
  v.setTextColor(dark(v)?0xfff8f8f8:0xff202124);
 }
 private void styleBackdrop(ImageView v){
  Backdrop b=backgrounds.get(v);
  if(b!=null && v.getDrawable()==b.glass)return;
  float dp=v.getResources().getDisplayMetrics().density;
  GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,dark(v)?new int[]{0xff252525,0xff1d1d1d}:new int[]{0xffe7e8eb,0xffd5d7dc});
  d.setCornerRadius(dp*27);d.setStroke(Math.max(1,(int)(dp*.6f)),dark(v)?0xff424242:0xfff2f2f2);
  b=new Backdrop(v,d);backgrounds.put(v,b);
  v.setImageTintList(null);v.setScaleType(ImageView.ScaleType.FIT_XY);v.setImageDrawable(d);
 }
 private void applyIcon(ImageView v,boolean selected){
  for(ViewParent p=v.getParent();p instanceof View; p=p.getParent()){
   View key=(View)p;
   if(key.getBackground() instanceof GlassKey g){
    shiftKeys.put(key,selected);g.setShifted(selected);
    if(selected){if(!iconTints.containsKey(v))iconTints.put(v,v.getImageTintList());v.setImageTintList(ColorStateList.valueOf(Color.WHITE));}
    else if(iconTints.containsKey(v))v.setImageTintList(iconTints.remove(v));
    break;
   }
  }
 }
 void applyShift(View v){if(v.getBackground() instanceof GlassKey g)g.setShifted(Boolean.TRUE.equals(shiftKeys.get(v)));}
 void reapply(){
  if(secure)return;
  for(TextView v:new ArrayList<>(labels.keySet()))if(v!=null&&v.isAttachedToWindow())styleLabel(v,labels.get(v));
  for(ImageView v:new ArrayList<>(backgrounds.keySet()))if(v!=null&&v.isAttachedToWindow())styleBackdrop(v);
  for(ImageView v:new ArrayList<>(shifts.keySet()))if(v!=null&&v.isAttachedToWindow())applyIcon(v,Boolean.TRUE.equals(shifts.get(v)));
 }
 void restore(){
  for(TextView v:new ArrayList<>(labels.keySet())){
   LabelState s=labels.get(v);if(v==null||s==null)continue;
   v.setTypeface(s.face);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,s.size);v.setTextColor(s.colors);
  }
  for(ImageView v:new ArrayList<>(backgrounds.keySet())){
   Backdrop b=backgrounds.get(v);if(v==null||b==null)continue;
   if(v.getDrawable()==b.glass){v.setImageDrawable(b.original);v.setScaleType(b.scale);v.setImageTintList(b.tint);}
   backgrounds.put(v,null);
  }
  for(ImageView v:new ArrayList<>(iconTints.keySet()))if(v!=null)v.setImageTintList(iconTints.get(v));iconTints.clear();
  shiftKeys.clear();
 }
}
