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
 private final Path surface=new Path();
 private float panelTop=0,panelHeight=1;
 private boolean compact=false;
 private final Typeface type=Typeface.create("sans-serif",Typeface.NORMAL);
 private android.graphics.drawable.Drawable globeArt,micArt;
 private final OpticalSurface optics=new OpticalSurface();
 private final ArrayList<Key> keys=new ArrayList<>();
 private float u=1,sy=1,lightX=-1000,lightY=-1000,light=0;
 private ValueAnimator glow;
 private Key shift,space,enter,mic;
 private boolean lastSymbols,lastGerman,first=true;
 private boolean dark;
 private boolean useOptics=true,useAnimations=true,useHaptics=true;
 private void readAppearance(){android.content.SharedPreferences p=ime.getSharedPreferences("keyboard_ui",Context.MODE_PRIVATE);String theme=p.getString("theme","system");dark="dark".equals(theme)||("system".equals(theme)&&(getResources().getConfiguration().uiMode&0x30)==0x20);useOptics=p.getBoolean("optics",true);useAnimations=p.getBoolean("animations",true);useHaptics=p.getBoolean("haptics",true);}
 ReferenceBoard(ReferenceIme ime){super(ime);this.ime=ime;readAppearance();setWillNotDraw(false);setClipChildren(false);setClipToPadding(false);setBackgroundColor(Color.TRANSPARENT);globeArt=ime.getDrawable(R.drawable.keyos_globe).mutate();micArt=ime.getDrawable(R.drawable.keyos_mic).mutate();rebuild();}
 private class Key extends View {
  String code,label;final float x,y,w,h;final int style;
  float press=0;ValueAnimator anim;
  Key(String c,String l,float x,float y,float w,float h,int style){super(ReferenceBoard.this.getContext());code=c;label=l;this.x=x;this.y=y;this.w=w;this.h=h;this.style=style;setClickable(true);setFocusable(true);setContentDescription(accessible());setOnClickListener(v->{if(code.equals("hand")){compact=!compact;requestLayout();invalidate();}else ime.key(code.equals("grid")?"symbols":code);});if(c.equals("globe"))setOnLongClickListener(v->{ime.key("picker");return true;});if(c.equals("delete"))setOnLongClickListener(v->{repeat=true;post(repeater);return true;});}
  private boolean repeat=false;
  private final Runnable repeater=new Runnable(){public void run(){if(repeat&&isPressed()&&isAttachedToWindow()){ime.key("delete");postDelayed(this,65);}else repeat=false;}};
  String accessible(){return switch(code){case "shift"->"Shift";case "delete"->"Delete";case "space"->"Space";case "symbols"->"Switch letters and symbols";case "enter"->"Enter";case "globe"->"Switch English and German. Hold for keyboard picker";case "mic"->"On-device voice input";case "grid"->"Switch letters and symbols";case "hand"->"Toggle compact keyboard height";default->label;};}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){animatePress(1);illuminate(getLeft()+getWidth()/2f,getTop()+getHeight()/2f);if(useHaptics)performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);}else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){repeat=false;removeCallbacks(repeater);animatePress(0);fade();}return super.onTouchEvent(e);}
  void animatePress(float end){if(anim!=null)anim.cancel();if(!useAnimations){press=0;invalidate();return;}anim=ValueAnimator.ofFloat(press,end);anim.setDuration(end>0?75:190);anim.setInterpolator(end>0?new DecelerateInterpolator(1.7f):new android.view.animation.OvershootInterpolator(.85f));anim.addUpdateListener(a->{press=(float)a.getAnimatedValue();invalidate();});anim.start();}
  @Override protected void onDraw(Canvas c){drawKey(c,this);}
  @Override protected void onDetachedFromWindow(){repeat=false;removeCallbacks(repeater);if(anim!=null)anim.cancel();super.onDetachedFromWindow();}
 }
 private Key add(String code,String label,float x,float y,float w,float h,int style){Key k=new Key(code,label,x,y,w,h,style);keys.add(k);addView(k,new LayoutParams(0,0));return k;}
 private void rebuild(){
  removeAllViews();keys.clear();lastSymbols=ime.isSymbols();lastGerman=ime.isGerman();first=false;
  String[] rows=lastSymbols?new String[]{"1234567890","@#$%&-+()","*\"':;!?"}:new String[]{lastGerman?"QWERTZUIOP":"QWERTYUIOP","ASDFGHJKL",lastGerman?"YXCVBNM":"ZXCVBNM"};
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
  add("grid","",34,72,100,88,2);
  add("hand","",1146,72,100,88,2);
  requestLayout();
 }
 void refresh(){
  readAppearance();
  if(first||lastSymbols!=ime.isSymbols()||lastGerman!=ime.isGerman())rebuild();
  for(Key k:keys){
   if(k.style==0&&k.code.length()==1&&!lastSymbols){k.label=ime.isUpper()?k.code.toUpperCase(Locale.ROOT):k.code.toLowerCase(Locale.ROOT);k.code=k.label;k.setContentDescription(k.label);}
   if(k==space)k.label=ime.wpm();
   if(k.style==3||k.code.equals("grid")||k.code.equals("hand")){k.setVisibility(ime.isSecure()?INVISIBLE:VISIBLE);}
   k.invalidate();
  }invalidate();
 }
 void cancelAnimations(){if(glow!=null)glow.cancel();light=0;for(Key k:keys){if(k.anim!=null)k.anim.cancel();k.press=0;k.invalidate();}}
 @Override protected void onMeasure(int ws,int hs){
  int w=MeasureSpec.getSize(ws);if(w<=0)w=getResources().getDisplayMetrics().widthPixels;
  android.content.res.Configuration cfg=getResources().getConfiguration();
  float density=getResources().getDisplayMetrics().density;
  int screenH=cfg.screenHeightDp>0?Math.round(cfg.screenHeightDp*density):getResources().getDisplayMetrics().heightPixels;
  boolean landscape=cfg.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;
  int percent=ime.getSharedPreferences("keyboard_ui",Context.MODE_PRIVATE).getInt("height_percent",90);
  percent=Math.max(70,Math.min(110,percent));
  float ratio=compact?.80f:1f;
  int preferred=Math.round(w*.77f*(percent/100f)*ratio);
  int limit=Math.round(screenH*(landscape?.44f:.36f));
  preferred=Math.max(1,Math.min(preferred,limit));
  int height=resolveSize(preferred,hs);
  height=Math.max(1,height);panelHeight=Math.min(height,preferred);panelTop=height-panelHeight;
  u=w/1280f;sy=panelHeight/984f;setMeasuredDimension(w,height);
  for(Key k:keys)k.measure(MeasureSpec.makeMeasureSpec(Math.max(1,Math.round(k.w*u)),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.max(1,Math.round(k.h*sy)),MeasureSpec.EXACTLY));
 }
 @Override protected void onLayout(boolean changed,int l,int t,int r,int b){for(Key k:keys){int x=Math.round(k.x*u),y=Math.round(panelTop+k.y*sy);k.layout(x,y,x+k.getMeasuredWidth(),y+k.getMeasuredHeight());}}
 @Override protected void onDraw(Canvas c){
  float w=getWidth(),h=getHeight();rect.set(.5f,panelTop+.5f,w-.5f,h-.5f);
  p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
  p.setShader(new LinearGradient(0,panelTop,0,h,dark?new int[]{0xff242424,0xff1f1f1f,0xff202020}:new int[]{0xffe6e8eb,0xffd5d8dd,0xffe0e1e4},null,Shader.TileMode.CLAMP));smoothRect(surface,rect,Math.min(80*u,panelHeight*.15f));c.drawPath(surface,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,1.6f*u));p.setColor(dark?0xff393939:0xfff8f8f8);c.drawPath(surface,p);p.setStyle(Paint.Style.FILL);
  if(!ime.isSecure()){p.setColor(dark?0xff484848:0xffaeb2b7);p.setStrokeWidth(Math.max(1,u));for(float x:new float[]{140,479,801,1140})c.drawLine(x*u,panelTop+95*sy,x*u,panelTop+142*sy,p);}
 }
 private void smoothRect(Path out,RectF r,float radius){
  float a=Math.max(0,Math.min(radius,Math.min(r.width(),r.height())/2));
  float l=r.left,t=r.top,rr=r.right,b=r.bottom,k=a*.72f;
  out.reset();out.moveTo(l+a,t);out.lineTo(rr-a,t);out.cubicTo(rr-a+k,t,rr,t+a-k,rr,t+a);
  out.lineTo(rr,b-a);out.cubicTo(rr,b-a+k,rr-a+k,b,rr-a,b);out.lineTo(l+a,b);
  out.cubicTo(l+a-k,b,l,b-a+k,l,b-a);out.lineTo(l,t+a);out.cubicTo(l,t+a-k,l+a-k,t,l+a,t);out.close();
 }
 private void illuminate(float x,float y){if(!useAnimations)return;if(glow!=null)glow.cancel();lightX=x;lightY=y;light=1;invalidateAll();}
 private void fade(){if(!useAnimations){light=0;invalidateAll();return;}if(glow!=null)glow.cancel();glow=ValueAnimator.ofFloat(light,0);glow.setDuration(240);glow.addUpdateListener(a->{light=(float)a.getAnimatedValue();invalidateAll();});glow.start();}
 private void invalidateAll(){invalidate();for(Key k:keys)k.invalidate();}
 private void drawKey(Canvas c,Key k){
  float w=k.getWidth(),h=k.getHeight();if(w<=0||h<=0)return;float scale=Math.min(u,sy);
  float inset=Math.max(-1,Math.min(1,k.press))*3.8f*scale;rect.set(inset+.5f,inset+.5f,w-inset-.5f,h-inset-.5f);
  if(k.style<=1){
   float radius=Math.min(w,h)*.31f;smoothRect(surface,rect,radius);boolean blue=k==shift&&ime.isUpper()&&!ime.isSymbols();
   p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
   p.setShader(new LinearGradient(0,0,0,h,blue?new int[]{0xff079eff,0xff078bfa,0xff087ee8}:dark?new int[]{0xff555555,0xff4a4a4a,0xff505050}:new int[]{0xfff9f9f9,0xffe5e7eb,0xffedf0f4},new float[]{0,.53f,1},Shader.TileMode.CLAMP));c.drawPath(surface,p);p.setShader(null);
   if(useOptics && !blue && c.isHardwareAccelerated() && optics.prepare(w,h,radius,dark,k.press)){
    p.setShader(optics.shader());c.drawPath(surface,p);p.setShader(null);
   }
   if(!blue&&ime.isUpper()&&!ime.isSymbols()&&shift!=null){float dx=shift.getLeft()+shift.getWidth()/2f-k.getLeft(),dy=shift.getTop()+shift.getHeight()/2f-k.getTop();p.setShader(new RadialGradient(dx,dy,Math.max(1,185*scale),new int[]{0xb0009fff,0x65008fff,0x00008fff},new float[]{0,.70f,1},Shader.TileMode.CLAMP));c.drawPath(surface,p);p.setShader(null);}
   if(light>.001f){float dx=lightX-k.getLeft(),dy=lightY-k.getTop();float reach=190*scale;int a=(int)(light*(k.press>0?180:90));p.setShader(new RadialGradient(dx,dy,Math.max(1,reach),new int[]{Color.argb(a,0,151,255),Color.argb(a/3,0,136,255),0x000088ff},null,Shader.TileMode.CLAMP));c.drawPath(surface,p);p.setShader(null);}
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(.7f,1.45f*scale));p.setShader(new LinearGradient(0,0,0,h,blue?0xff40b9ff:0x45ffffff,0x35ffffff,Shader.TileMode.CLAMP));c.drawPath(surface,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
  }
  p.setColor((k==shift&&ime.isUpper())||dark?0xfffafafa:0xff202124);
  if(k.style==1||k.style==2){icon(c,k,w,h,scale);return;}
  p.setTypeface(type);p.setTextScaleX(1.015f);p.setTextAlign(Paint.Align.CENTER);p.setTextSize((k.style==3?43:k==space?46:k.code.length()==1?64:46)*Math.min(u,sy*1.12f));Paint.FontMetrics fm=p.getFontMetrics();c.drawText(k.label,w/2,h/2-(fm.ascent+fm.descent)/2,p);p.setTextScaleX(1f);
 }
 private void icon(Canvas c,Key k,float w,float h,float s){
  c.save();c.translate(w/2,h/2);c.scale(s,s);p.setStrokeWidth(5);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);path.reset();
  switch(k.code){
   case "shift":path.moveTo(0,-25);path.lineTo(27,0);path.lineTo(12,0);path.lineTo(12,22);path.lineTo(-12,22);path.lineTo(-12,0);path.lineTo(-27,0);path.close();if(ime.isUpper())p.setStyle(Paint.Style.FILL);c.drawPath(path,p);break;
   case "delete":path.moveTo(-28,0);path.lineTo(-11,-22);path.lineTo(24,-22);path.quadTo(28,-22,28,-17);path.lineTo(28,17);path.quadTo(28,22,23,22);path.lineTo(-11,22);path.close();c.drawPath(path,p);c.drawLine(-2,-9,16,9,p);c.drawLine(-2,9,16,-9,p);break;
   case "enter":if("search".equals(ime.enterLabel())){c.drawCircle(-5,-6,19,p);c.drawLine(9,8,25,24,p);}else if("done".equals(ime.enterLabel())){c.drawLine(-23,0,-6,16,p);c.drawLine(-6,16,24,-19,p);}else{path.moveTo(25,-24);path.lineTo(25,1);path.quadTo(25,10,14,10);path.lineTo(-25,10);c.drawPath(path,p);c.drawLine(-25,10,-8,-6,p);c.drawLine(-25,10,-8,26,p);}break;
   case "grid":p.setStrokeWidth(4);for(int i=0;i<2;i++)for(int j=0;j<2;j++){float x=-24+i*28,y=-24+j*28;c.drawRoundRect(x,y,x+20,y+20,3,3,p);}break;
   case "hand":p.setStrokeWidth(4);path.moveTo(-20,1);path.lineTo(-20,-20);path.quadTo(-15,-29,-10,-20);path.lineTo(-10,-5);path.lineTo(-10,-32);path.quadTo(-5,-39,0,-32);path.lineTo(0,-5);path.lineTo(0,-34);path.quadTo(6,-41,10,-33);path.lineTo(10,-5);path.lineTo(10,-25);path.quadTo(16,-32,20,-24);path.lineTo(20,1);path.lineTo(25,-5);path.quadTo(34,-8,31,2);path.lineTo(19,23);path.quadTo(0,40,-17,23);path.close();p.setStyle(Paint.Style.FILL);c.drawPath(path,p);break;
   case "globe":globeArt.setTint(p.getColor());globeArt.setBounds(-39,-39,39,39);globeArt.draw(c);break;
   case "mic":micArt.setTint(ime.isListening()?0xff0a9aff:p.getColor());micArt.setBounds(-27,-41,27,41);micArt.draw(c);break;
  }
  p.setStyle(Paint.Style.FILL);c.restore();
 }
}
