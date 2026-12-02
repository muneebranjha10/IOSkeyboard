package com.s23hype.ioskeyboard;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;

public final class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) {
  super.onCreate(b);
  LinearLayout layout=new LinearLayout(this);
  layout.setOrientation(1); layout.setGravity(Gravity.CENTER); layout.setBackgroundColor(Color.BLACK);
  int pad=(int)(24*getResources().getDisplayMetrics().density); layout.setPadding(pad,pad,pad,pad);
  TextView title=new TextView(this); title.setText("iOS 27 Keyboard"); title.setTextSize(30); title.setTextColor(Color.WHITE); layout.addView(title);
  TextView info=new TextView(this); info.setText("Experimental blur beta 0.5\nEnable in LSPosed • Samsung Keyboard only\nRestart keyboard or reboot to apply.\n\nFor the reference layout: turn off Number keys and Keyboard toolbar in Samsung Keyboard settings. Keep Predictive text enabled."); info.setTextColor(0xffaaaaaa); info.setGravity(Gravity.CENTER); info.setPadding(0,pad,0,pad); layout.addView(info);
  Button channel=new Button(this); channel.setText("s23_hype"); channel.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/s23_hype")));}catch(Exception ignored){}}); layout.addView(channel);
  setContentView(layout);
 }
}
