package com.s23hype.ioskeyboard;
import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.provider.Settings;

public final class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) {
  super.onCreate(b);
  LinearLayout layout=new LinearLayout(this);
  layout.setOrientation(1);layout.setGravity(Gravity.CENTER);layout.setBackgroundColor(0xff202020);
  int pad=(int)(24*getResources().getDisplayMetrics().density);layout.setPadding(pad,pad,pad,pad);
  TextView title=new TextView(this);title.setText("iOS 27 Keyboard");title.setTextSize(30);title.setTypeface(Typeface.create("sans-serif",0));title.setTextColor(Color.WHITE);layout.addView(title);
  TextView info=new TextView(this);info.setText("Keyboard themes • Beta 0.9\n\nEnable and select the new keyboard below.\nNo root or LSPosed is needed for this mode.\nKeyOS theme: install your friend's original app separately, enable this module for KeyOS only in LSPosed, restart and select KeyOS. Samsung module is optional.");info.setTextColor(0xffcccccc);info.setGravity(Gravity.CENTER);info.setPadding(0,pad,0,pad);layout.addView(info);
  add(layout,"1. Enable keyboard",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  add(layout,"2. Select keyboard",()->getSystemService(InputMethodManager.class).showInputMethodPicker());
  add(layout,"Optional: enable on-device microphone",()->{if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},12);else Toast.makeText(this,"Microphone permission already granted",Toast.LENGTH_SHORT).show();});
  TextView size=new TextView(this);size.setTextColor(Color.WHITE);size.setGravity(Gravity.CENTER);
  android.content.SharedPreferences prefs=getSharedPreferences("keyboard_ui",MODE_PRIVATE);
  int initial=Math.max(70,Math.min(110,prefs.getInt("height_percent",90)));
  size.setText("Keyboard height: "+initial+"%");layout.addView(size);
  SeekBar height=new SeekBar(this);height.setMax(40);height.setProgress(initial-70);
  height.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int progress,boolean user){int value=70+progress;size.setText("Keyboard height: "+value+"%");if(user)prefs.edit().putInt("height_percent",value).apply();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
  layout.addView(height,new LinearLayout.LayoutParams(-1,-2));
  add(layout,"s23_hype",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/s23_hype")));}catch(Exception ignored){}});
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(layout);setContentView(scroll);
 }
 private void add(LinearLayout layout,String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setOnClickListener(v->action.run());layout.addView(b,new LinearLayout.LayoutParams(-1,-2));}
}
