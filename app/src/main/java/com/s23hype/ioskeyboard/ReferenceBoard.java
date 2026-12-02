package com.s23hype.ioskeyboard;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.accessibility.AccessibilityEvent;
import java.util.ArrayList;
import java.util.Locale;

final class ReferenceBoard extends ViewGroup {
 private final ReferenceIme ime;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF rect=new RectF();
 private final Path path=new Path();
 private final ArrayList<Key> keys=new ArrayList<>();
 private float u=1,sy=1,lightX=-1000,lightY=-1000,light=0;
 private ValueAnimator glow;
 private Key shift,space,enter,mic;
 private boolean lastSymbols,lastGerman,first=true;
 private final boolean dark;
 ReferenceBoard(ReferenceIme ime){super(ime);this.ime=ime;dark=(getResources().getConfiguration().uiMode&0x30)==0x20;setWillNotDraw(false);setClipChildren(false);setClipToPadding(false);setBackgroundColor(Color.TRANSPARENT);rebuild();}
 private class Key extends View {
  String code,label;final float x,y,w,h;final int style;
  float press=0;ValueAnimator anim;
  Key(String c,String l,float x,float y,float w,float h,int style){super(ReferenceBoard.this.getContext());code=c;label=l;this.x=x;this.y=y;this.w=w;this.h=h;this.style=style;setClickable(true);setFocusable(true);setContentDescription(accessible());setOnClickListener(v->ime.key(code));if(c.equals("globe"))setOnLongClickListener(v->{ime.key("picker");return true;});if(c.equals("delete"))setOnLongClickListener(v->{repeat=true;post(repeater);return true;});}
  private boolean repeat=false;
  private final Runnable repeater=new Runnable(){public void run(){if(repeat&&isPressed()&&isAttachedToWindow()){ime.key("delete");postDelayed(this,65);}else repeat=false;}};
  String accessible(){return switch(code){case "shift"->"Shift";case "delete"->"Delete";case "space"->"Space";case "symbols"->"Switch letters and symbols";case "enter"->"Enter";case "globe"->"Switch English and German. Hold for keyboard picker";case "mic"->"On-device voice input";default->label;};}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){animatePress(1);illuminate(getLeft()+getWidth()/2f,getTop()+getHeight()/2f);performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);}else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){repeat=false;removeCallbacks(repeater);animatePress(0);fade();}return super.onTouchEvent(e);}
  void animatePress(float end){if(anim!=null)anim.cancel();anim=ValueAnimator.ofFloat(press,end);anim.setDuration(end>0?90:210);anim.setInterpolator(new DecelerateInterpolator(1.7f));anim.addUpdateListener(a->{press=(float)a.getAnimatedValue();invalidate();});anim.start();}
  @Override protected void onDraw(Canvas c){drawKey(c,this);}
  @Override protected void onDetachedFromWindow(){repeat=false;removeCallbacks(repeater);if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private Key add(String code,String label,float x,float y,float w,float h,int style){Key k=new Key(code,label,x,y,w,h,style);keys.add(k);addView(k,new LayoutParams(0,0));return k;}
 private void rebuild(){
  removeAllViews();keys.clear();lastSymbols=ime.isSymbols();lastGerman=ime.isGerman();first=false;
  String[] rows=lastSymbols?new String[]{"1234567890","@#$%&-+()","*\u0022':;!?"}:new String[]{lastGerman?"QWERTZUIOP":"QWERTYUIOP","ASDFGHJKL",lastGerman?"YXCVBNM":"ZXCVBNM"};
  for(int row=0;row<3;row++){
   String text=rows[row];float start=row==0?29:row==1?90:211;
   for(int i=0;i<text.length();i++){String s=text.substring(i,i+1);add(s,s,start+123*i,185+145*row,114,133,0);}
  }
  shift=add("shift","",29,475,172,133,1);
  add("delete","",1079,475,172,133,1);
  add("symbols",lastSymbols?"ABC":"123",29,620,301,133,0);
  space=add("space","0 wpm",339,620,602,133,0);
  enter=add("enter","",950,620,301,133,1);
  add("globe","",59,789,130,148,2);
  mic=add("mic","",1087,789,130,148,2);
  add("suggest:"+(lastGerman?"Ich":"I'm"),lastGerman?"Ich":"I'm",145,72,330,88,3);
  add("suggest:"+(lastGerman?"Und":"I"),lastGerman?"Und":"I",482,72,318,88,3);
  add("suggest:"+(lastGerman?"Das":"The"),lastGerman?"Das":"The",807,72,330,88,3);
  requestLayout();
 }
 void refresh(){
  if(first||lastSymbols!=ime.isSymbols()||lastGerman!=ime.isGerman())rebuild();
  for(Key k:keys){
   if(k.style==0&&k.code.length()==1&&!lastSymbols){k.label=ime.isUpper()?k.code.toUpperCase(Locale.ROOT):k.code.toLowerCase(Locale.ROOT);k.code=k.label;k.setContentDescription(k.label);}
   if(k==space)k.label=ime.wpm();
   if(k.style==3){k.setVisibility(ime.isSecure()?INVISIBLE:VISIBLE);}
   k.invalidate();
  }invalidate();
 }
 void cancelAnimations(){if(glow!=null)glow.cancel();light=0;for(Key k:keys){if(k.anim!=null)k.anim.cancel();k.press=0;k.invalidate();}}
 @Override protected void onMeasure(int ws,int hs){
  int w=MeasureSpec.getSize(ws);if(w<=0)w=getResources().getDisplayMetrics().widthPixels;
  int height=Math.round(w*0.77f);
  if(getResources().getConfiguration().orientation==2)height=Math.min(height,Math.round(getResources().getDisplayMetrics().heightPixels*.48f));
  if(MeasureSpec.getMode(hs)==MeasureSpec.EXACTLY)height=MeasureSpec.getSize(hs);else if(MeasureSpec.getMode(hs)==MeasureSpec.AT_MOST)height=Math.min(height,MeasureSpec.getSize(hs));
  height=Math.max(1,height);u=w/1280f;sy=height/984f;setMeasuredDimension(w,height);
  for(Key k:keys)k.measure(MeasureSpec.makeMeasureSpec(Math.max(1,Math.round(k.w*u)),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.max(1,Math.round(k.h*sy)),MeasureSpec.EXACTLY));
 }
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){for(Key k:keys){int x=Math.round(k.x*u),y=Math.round(k.y*sy);k.layout(x,y,x+k.getMeasuredWidth(),y+k.getMeasuredHeight());}}
 @Override protected void onDraw(Canvas c){
  float w=getWidth(),h=getHeight();rect.set(.5f,.5f,w-.5f,h-.5f);
  p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
  p.setShader(new LinearGradient(0,0,0,h,dark?new int[]{0xff262626,0xff1d1d1d,0xff202020}:new int[]{0xffe6e8eb,0xffd5d8dd,0xffe0e1e4},null,Shader.TileMode.CLAMP));c.drawRoundRect(rect,80*u,80*u,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,2*u));p.setColor(dark?0xff3c3c3c:0xfff8f8f8);c.drawRoundRect(rect,80*u,80*u,p);p.setStyle(Paint.Style.FILL);
  if(!ime.isSecure()){p.setColor(dark?0xff4a4a4a:0xffaeb2b7);p.setStrokeWidth(Math.max(1,u));for(float x:new float[]{140,479,801,1140})c.drawLine(x*u,95*sy,x*u,142*sy,p);}
 }
 private void illuminate(float x,float y){if(glow!=null)glow.cancel();lightX=x;lightY=y;light=1;invalidateAll();}
 private void fade(){if(glow!=null)glow.cancel();glow=ValueAnimator.ofFloat(light,0);glow.setDuration(240);glow.addUpdateListener(a->{light=(float)a.getAnimatedValue();invalidateAll();});glow.start();}
 private void invalidateAll(){invalidate();for(Key k:keys)k.invalidate();}
 private void drawKey(Canvas c,Key k){
  float w=k.getWidth(),h=k.getHeight();if(w<=0||h<=0)return;float scale=Math.min(u,sy);
  float inset=k.press*2.5f*scale;rect.set(inset+.5f,inset+.5f,w-inset-.5f,h-inset-.5f);
  if(k.style<=1){
   float radius=Math.min(w,h)*.29f;boolean blue=k==shift&&ime.isUpper()&&!ime.isSymbols();
   p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
   p.setShader(new LinearGradient(0,0,0,h,blue?new int[]{0xff079eff,0xff078bfa,0xff087ee8}:dark?new int[]{0xff555555,0xff4b4b4b,0xff505050}:new int[]{0xfff9f9f9,0xffe5e7eb,0xffedf0f4},new float[]{0,.53f,1},Shader.TileMode.CLAMP));c.drawRoundRect(rect,radius,radius,p);p.setShader(null);
   if(light>.001f){float dx=lightX-k.getLeft(),dy=lightY-k.getTop();float reach=155*scale;int a=(int)(light*(k.press>0?180:90));p.setShader(new RadialGradient(dx,dy,Math.max(1,reach),new int[]{Color.argb(a,0,151,255),Color.argb(a/3,0,136,255),0x000088ff},null,Shader.TileMode.CLAMP));c.drawRoundRect(rect,radius,radius,p);p.setShader(null);}
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,1.8f*scale));p.setShader(new LinearGradient(0,0,0,h,blue?0xff40b9ff:0x58ffffff,0x55ffffff,Shader.TileMode.CLAMP));c.drawRoundRect(rect,radius,radius,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
  }
  p.setColor((k==shift&&ime.isUpper())||dark?0xfffafafa:0xff202124);
  if(k.style==1||k.style==2){icon(c,k,w,h,scale);return;}
  p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);p.setTextSize((k.style==3?43:k==space?46:k.code.length()==1?64:46)*scale);Paint.FontMetrics fm=p.getFontMetrics();c.drawText(k.label,w/2,h/2-(fm.ascent+fm.descent)/2,p);
 }
 private void icon(Canvas c,Key k,float w,float h,float s){
  c.save();c.translate(w/2,h/2);c.scale(s,s);p.setStrokeWidth(5);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);path.reset();
  switch(k.code){
   case "shift":path.moveTo(0,-25);path.lineTo(27,0);path.lineTo(12,0);path.lineTo(12,22);path.lineTo(-12,22);path.lineTo(-12,0);path.lineTo(-27,0);path.close();if(ime.isUpper())p.setStyle(Paint.Style.FILL);c.drawPath(path,p);break;
   case "delete":path.moveTo(-28,0);path.lineTo(-11,-22);path.lineTo(24,-22);path.quadTo(28,-22,28,-17);path.lineTo(28,17);path.quadTo(28,22,23,22);path.lineTo(-11,22);path.close();c.drawPath(path,p);c.drawLine(-2,-9,16,9,p);c.drawLine(-2,9,16,-9,p);break;
   case "enter":if("search".equals(ime.enterLabel())){c.drawCircle(-5,-6,19,p);c.drawLine(9,8,25,24,p);}else if("done".equals(ime.enterLabel())){c.drawLine(-23,0,-6,16,p);c.drawLine(-6,16,24,-19,p);}else{path.moveTo(25,-24);path.lineTo(25,1);path.quadTo(25,10,14,10);path.lineTo(-25,10);c.drawPath(path,p);c.drawLine(-25,10,-8,-6,p);c.drawLine(-25,10,-8,26,p);}break;
   case "globe":c.drawCircle(0,0,36,p);c.drawOval(-17,-36,17,36,p);c.drawLine(-35,0,35,0,p);c.drawLine(-28,-20,28,-20,p);c.drawLine(-28,20,28,20,p);break;
   case "mic":if(ime.isListening())p.setColor(0xff0a9aff);c.drawRoundRect(-13,-37,13,9,13,13,p);path.moveTo(-25,-5);path.lineTo(-25,3);path.cubicTo(-25,37,25,37,25,3);path.lineTo(25,-5);c.drawPath(path,p);c.drawLine(0,27,0,43,p);c.drawLine(-15,43,15,43,p);break;
  }
  p.setStyle(Paint.Style.FILL);c.restore();
 }
}
