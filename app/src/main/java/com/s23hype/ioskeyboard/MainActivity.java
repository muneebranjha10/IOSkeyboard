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
  TextView info=new TextView(this);info.setText("Reference keyboard • Beta 0.6.1\n\nEnable and select the new keyboard below.\nNo root or LSPosed is needed for this mode.\nThe original Samsung visual module remains separate. Disable that module if it causes issues.");info.setTextColor(0xffcccccc);info.setGravity(Gravity.CENTER);info.setPadding(0,pad,0,pad);layout.addView(info);
  add(layout,"1. Enable keyboard",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  add(layout,"2. Select keyboard",()->getSystemService(InputMethodManager.class).showInputMethodPicker());
  add(layout,"Optional: enable on-device microphone",()->{if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},12);else Toast.makeText(this,"Microphone permission already granted",Toast.LENGTH_SHORT).show();});
  add(layout,"s23_hype",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/s23_hype")));}catch(Exception ignored){}});
  setContentView(layout);
 }
 private void add(LinearLayout layout,String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setOnClickListener(v->action.run());layout.addView(b,new LinearLayout.LayoutParams(-1,-2));}
}
