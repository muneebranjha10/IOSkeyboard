package com.s23hype.ioskeyboard;
import android.animation.ValueAnimator;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.OvershootInterpolator;

final class GlassKey extends Drawable {
 final Drawable original;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF rect=new RectF();
 private final boolean dark;
 private final float density;
 private float intensity=0,target=0,cx,cy;
 private ValueAnimator animator;
 GlassKey(View v, Drawable original){
  this.original=original;density=v.getResources().getDisplayMetrics().density;
  dark=(v.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
 }
 void animate(float to,float x,float y){
  if(animator!=null)animator.cancel();target=to;cx=x;cy=y;
  animator=ValueAnimator.ofFloat(intensity,to);animator.setDuration(to>0?110:220);
  animator.setInterpolator(new OvershootInterpolator(to>0?0.65f:1.15f));
  animator.addUpdateListener(a->{intensity=(float)a.getAnimatedValue();invalidateSelf();});animator.start();
 }
 void release(){if(target!=0)animate(0,cx,cy);}
 @Override public void draw(Canvas canvas){
  Rect b=getBounds();if(b.isEmpty())return;
  float t=Math.max(0,Math.min(1,intensity)),inset=density*(0.6f+0.9f*t);
  rect.set(b.left+inset,b.top+inset,b.right-inset,b.bottom-inset);
  if(rect.isEmpty())return;
  float radius=Math.min(rect.width(),rect.height())*.26f;
  p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
  p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,dark?new int[]{0xff606064,0xff48484c,0xff505054}:new int[]{0xfffafafa,0xffd9dce1,0xffe6e8ed},new float[]{0,.58f,1},Shader.TileMode.CLAMP));
  canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);
  if(t>0.001f){
   int a=Math.min(235,(int)(235*t));
   p.setShader(new RadialGradient(b.left+cx,b.top+cy,Math.max(rect.width(),rect.height())*1.25f,new int[]{Color.argb(a,0,145,255),Color.argb(a/2,0,110,255),0x000080ff},new float[]{0,.55f,1},Shader.TileMode.CLAMP));
   canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);
  }
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,density*.55f));p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,0x65ffffff,0x26ffffff,Shader.TileMode.CLAMP));
  canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
 }
 @Override public void setAlpha(int a){ }
 @Override public void setColorFilter(ColorFilter f){ }
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 @Override public boolean isStateful(){return true;}
 @Override protected boolean onStateChange(int[] states){
  boolean pressed=false;for(int s:states)if(s==android.R.attr.state_pressed)pressed=true;
  if(pressed&&target<.9f)animate(1,getBounds().width()/2f,getBounds().height()/2f);
  else if(!pressed&&target>=.9f)release();
  return true;
 }
 @Override public boolean getPadding(Rect out){return original.getPadding(out);}
}
