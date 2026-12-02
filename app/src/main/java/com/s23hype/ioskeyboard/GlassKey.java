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
 private int alpha=255;
 private boolean shifted;
 void setShifted(boolean value){ if(shifted!=value){shifted=value;invalidateSelf();} }
 private ColorFilter colorFilter;
 private final Path outline=new Path();
 private ValueAnimator animator;
 GlassKey(View v, Drawable original){
  this.original=original;density=v.getResources().getDisplayMetrics().density;
  dark=(v.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
 }
 void animate(float to,float x,float y){
  if(animator!=null)animator.cancel();target=to;cx=x;cy=y;
  animator=ValueAnimator.ofFloat(intensity,to);animator.setDuration(to>0?95:240);
  animator.setInterpolator(new OvershootInterpolator(to>0?0.7f:1.1f));
  animator.addUpdateListener(a->{intensity=(float)a.getAnimatedValue();invalidateSelf();});animator.start();
 }
 void release(){if(target!=0)animate(0,cx,cy);}
 @Override public void draw(Canvas canvas){
  Rect b=getBounds();if(b.isEmpty())return;
  int layer=alpha==255?canvas.save():canvas.saveLayerAlpha(b.left,b.top,b.right,b.bottom,alpha);p.setColorFilter(colorFilter);
  float t=Math.max(0,Math.min(1,intensity)),inset=density*(0.15f+0.65f*t);
  rect.set(b.left+inset,b.top+inset,b.right-inset,b.bottom-inset);
  if(rect.isEmpty()){canvas.restoreToCount(layer);return;}
  float radius=Math.min(rect.width(),rect.height())*.29f;
  p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
  p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,shifted?new int[]{0xff149bff,0xff078bfa,0xff087de8}:dark?new int[]{0xff535353,0xff484848,0xff505050}:new int[]{0xfffafafa,0xffe4e6eb,0xffe8e9ed},new float[]{0,.58f,1},Shader.TileMode.CLAMP));
  canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);
  if(t>0.001f){
   int a=Math.min(255,(int)(255*t));
   p.setShader(new RadialGradient(b.left+cx,b.top+cy,Math.max(rect.width(),rect.height())*1.25f,new int[]{Color.argb(a,0,145,255),Color.argb((int)(a*.72f),0,125,255),0x000080ff},new float[]{0,.55f,1},Shader.TileMode.CLAMP));
   canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);
  }
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,density*.65f));p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,shifted?0x70b6efff:0x58ffffff,shifted?0x50c5efff:0x45ffffff,Shader.TileMode.CLAMP));
  canvas.drawRoundRect(rect,radius,radius,p);p.setShader(null);p.setStyle(Paint.Style.FILL);canvas.restoreToCount(layer);
 }
 @Override public void setAlpha(int a){ alpha=a;invalidateSelf(); }
 @Override public void setColorFilter(ColorFilter f){ colorFilter=f;invalidateSelf(); }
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
