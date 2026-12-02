package com.s23hype.ioskeyboard;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public final class MainActivity extends Activity {
 private static final int BG=0xff12151b,CARD=0xff20252e,TEXT=0xfff2f5fa,MUTED=0xffaeb9ca,BLUE=0xff65b8ff;
 private SharedPreferences prefs;
 private LinearLayout content;
 private TextView status,heightLabel;
 private Preview preview;
 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  prefs=getSharedPreferences("keyboard_ui",MODE_PRIVATE);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);scroll.setClipToPadding(false);
  content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(20),dp(22),dp(20),dp(30));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));setContentView(scroll);
  TextView mark=text("S23 HYPE  /  KEYBOARD",12,BLUE,true);mark.setLetterSpacing(.15f);content.addView(mark);
  content.addView(text("Make it yours.",32,TEXT,true));
  content.addView(text("Glass keyboard  ·  0.10 beta",14,MUTED,false));gap(18);
  LinearLayout hero=card();
  preview=new Preview();hero.addView(preview,new LinearLayout.LayoutParams(-1,dp(150)));
  status=text("",13,MUTED,false);hero.addView(status);gapInside(hero,9);
  action(hero,"Enable keyboard",true,()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  action(hero,"Choose active keyboard",false,()->getSystemService(InputMethodManager.class).showInputMethodPicker());
  section("APPEARANCE");
  LinearLayout appearance=card();
  appearance.addView(text("Theme",17,TEXT,true));
  RadioGroup modes=new RadioGroup(this);modes.setOrientation(RadioGroup.HORIZONTAL);
  String[] names={"System","Dark","Light"};String[] values={"system","dark","light"};
  String current=prefs.getString("theme","system");
  for(int i=0;i<names.length;i++){RadioButton r=new RadioButton(this);r.setId(View.generateViewId());r.setText(names[i]);r.setTextSize(13);r.setTextColor(TEXT);r.setButtonTintList(ColorStateList.valueOf(BLUE));r.setTag(values[i]);modes.addView(r,new RadioGroup.LayoutParams(0,-2,1));if(values[i].equals(current))modes.check(r.getId());}
  modes.setOnCheckedChangeListener((g,id)->{View v=g.findViewById(id);if(v!=null){prefs.edit().putString("theme",(String)v.getTag()).apply();preview.invalidate();}});appearance.addView(modes);
  gapInside(appearance,12);
  int size=Math.max(70,Math.min(110,prefs.getInt("height_percent",90)));
  heightLabel=text("Keyboard height  ·  "+size+"%",15,TEXT,true);appearance.addView(heightLabel);
  SeekBar slider=new SeekBar(this);slider.setMax(40);slider.setProgress(size-70);slider.setProgressTintList(ColorStateList.valueOf(BLUE));slider.setThumbTintList(ColorStateList.valueOf(BLUE));
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){heightLabel.setText("Keyboard height  ·  "+(p+70)+"%");if(user)prefs.edit().putInt("height_percent",p+70).apply();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});appearance.addView(slider);
  toggle(appearance,"Optical glass highlights","optics",true);
  toggle(appearance,"Key press animations","animations",true);
  toggle(appearance,"Typing haptics","haptics",true);
  section("TRY YOUR KEYBOARD");
  LinearLayout test=card();EditText input=new EditText(this);input.setTextColor(TEXT);input.setHintTextColor(MUTED);input.setHint("Type here to test");input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);input.setTextSize(16);input.setBackground(shape(0xff141820,12,0xff3a4656));input.setPadding(dp(12),dp(12),dp(12),dp(12));test.addView(input,new LinearLayout.LayoutParams(-1,-2));
  gapInside(test,10);action(test,"Enable optional voice input",false,()->{if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},12);else Toast.makeText(this,"Microphone permission granted",Toast.LENGTH_SHORT).show();});
  section("KEYOS THEME ADD-ON");
  LinearLayout addon=card();addon.addView(text("Optional LSPosed mode",17,TEXT,true));addon.addView(text("Use the original KeyOS keyboard with the experimental S23 Hype theme adapter. This does not replace KeyOS settings.",14,MUTED,false));gapInside(addon,8);action(addon,"Choose installed keyboard",false,()->getSystemService(InputMethodManager.class).showInputMethodPicker());
  section("ABOUT");
  LinearLayout about=card();about.addView(text("S23 Hype",19,TEXT,true));about.addView(text("Original interface and reference keyboard. KeyOS keyboard and adapted icon artwork credited to their original developer, Feng-Dev.",13,MUTED,false));gapInside(about,6);action(about,"Telegram  /  @s23_hype",false,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/s23_hype")));}catch(Exception ignored){}});
  updateStatus();
 }
 @Override protected void onResume(){super.onResume();updateStatus();}
 private void updateStatus(){if(status==null)return;String id=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);status.setText(id!=null&&id.startsWith(getPackageName()+"/")?"Active · S23 Hype keyboard":"Select S23 Hype in Android keyboard settings");}
 private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private GradientDrawable shape(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
 private TextView text(String value,int sp,int color,boolean bold){TextView v=new TextView(this);v.setText(value);v.setTextSize(sp);v.setTextColor(color);v.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));v.setLineSpacing(dp(2),1);return v;}
 private void gap(int amount){gapInside(content,amount);}
 private void gapInside(LinearLayout l,int amount){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(amount)));}
 private void section(String title){gap(22);TextView t=text(title,12,BLUE,true);t.setLetterSpacing(.12f);content.addView(t);gap(8);}
 private LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(15),dp(15),dp(15),dp(15));l.setBackground(shape(CARD,22,0xff303947));content.addView(l,new LinearLayout.LayoutParams(-1,-2));return l;}
 private void action(LinearLayout l,String label,boolean primary,Runnable work){TextView b=text(label,15,primary?0xff101b26:TEXT,true);b.setGravity(Gravity.CENTER);b.setBackground(shape(primary?BLUE:0xff2e3744,13,0));b.setMinHeight(dp(48));b.setPadding(dp(8),dp(9),dp(8),dp(9));b.setClickable(true);b.setFocusable(true);b.setOnClickListener(v->work.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(7);l.addView(b,p);}
 private void toggle(LinearLayout l,String label,String key,boolean fallback){Switch s=new Switch(this);s.setText(label);s.setTextColor(TEXT);s.setTextSize(15);s.setMinHeight(dp(48));s.setChecked(prefs.getBoolean(key,fallback));s.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean(key,checked).apply());l.addView(s,new LinearLayout.LayoutParams(-1,-2));}
 private class Preview extends View{
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final RectF r=new RectF();
  Preview(){super(MainActivity.this);setContentDescription("Illustrative glass keyboard theme preview");}
  @Override protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),unit=w/320f;boolean dark=!"light".equals(prefs.getString("theme","system"));p.setColor(dark?0xff191d23:0xffe0e5ec);c.drawRoundRect(0,0,w,h,dp(16),dp(16),p);String[] rows={"QWERTYUIOP","ASDFGHJKL","ZXCVBNM"};float hh=h*.235f;
   p.setTypeface(Typeface.create("sans-serif",0));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(14*unit);
   for(int j=0;j<3;j++){String row=rows[j];float x=(w-row.length()*30*unit)/2;for(int i=0;i<row.length();i++){r.set(x+i*30*unit,8*unit+j*hh,x+(i+1)*30*unit-3*unit,8*unit+(j+1)*hh-3*unit);drawKey(c,r,false,dark);p.setColor(dark?TEXT:0xff252b35);c.drawText(row.substring(i,i+1),r.centerX(),r.centerY()-(p.ascent()+p.descent())/2,p);}}
   r.set(w*.08f,h*.77f,w*.24f,h*.93f);drawKey(c,r,true,dark);p.setColor(Color.WHITE);c.drawText("123",r.centerX(),r.centerY()-(p.ascent()+p.descent())/2,p);
   r.set(w*.26f,h*.77f,w*.75f,h*.93f);drawKey(c,r,false,dark);p.setColor(dark?TEXT:0xff252b35);c.drawText("0 wpm",r.centerX(),r.centerY()-(p.ascent()+p.descent())/2,p);
   r.set(w*.77f,h*.77f,w*.92f,h*.93f);drawKey(c,r,false,dark);p.setColor(dark?TEXT:0xff252b35);c.drawText("↵",r.centerX(),r.centerY()-(p.ascent()+p.descent())/2,p);
  }
  private void drawKey(Canvas c,RectF r,boolean blue,boolean dark){p.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,blue?0xff159fff:dark?0xff5d6370:0xfff9fafb,blue?0xff0876da:dark?0xff373e49:0xffd0d6df,Shader.TileMode.CLAMP));c.drawRoundRect(r,dp(7),dp(7),p);p.setShader(null);}
 }
}
