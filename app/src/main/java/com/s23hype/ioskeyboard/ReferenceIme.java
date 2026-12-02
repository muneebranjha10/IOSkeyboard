package com.s23hype.ioskeyboard;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.os.SystemClock;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.ArrayDeque;

public final class ReferenceIme extends InputMethodService {
 private ReferenceBoard board;
 private boolean upper=true,caps=false,secure=true,german=false,symbols=false;
 private long lastShift=0;
 private int generation=0;
 private EditorInfo editor;
 private final ArrayDeque<Long> strokes=new ArrayDeque<>();
 private SpeechRecognizer speech;
 private boolean listening;
 @Override public View onCreateInputView(){board=new ReferenceBoard(this);board.setLayoutParams(new android.widget.FrameLayout.LayoutParams(-1,-2));refresh();return board;}
 @Override public boolean onEvaluateFullscreenMode(){return false;}
 @Override public void onStartInput(EditorInfo e,boolean restarting){super.onStartInput(e,restarting);generation++;stopSpeech();editor=e;secure=isSecure(e);strokes.clear();caps=false;lastShift=0;symbols=e!=null&&((e.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_NUMBER||(e.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_PHONE||(e.inputType&InputType.TYPE_MASK_CLASS)==InputType.TYPE_CLASS_DATETIME);updateCaps();refresh();}
 @Override public void onStartInputView(EditorInfo e,boolean restarting){super.onStartInputView(e,restarting);editor=e;secure=isSecure(e);if(board!=null)board.requestLayout();refresh();}
 @Override public void onFinishInputView(boolean finishingInput){generation++;secure=true;strokes.clear();stopSpeech();if(board!=null)board.cancelAnimations();super.onFinishInputView(finishingInput);}
 @Override public void onFinishInput(){generation++;secure=true;strokes.clear();stopSpeech();editor=null;super.onFinishInput();}
 @Override public void onDestroy(){stopSpeech();super.onDestroy();}
 private boolean isSecure(EditorInfo e){if(e==null)return true;int c=e.inputType&InputType.TYPE_MASK_CLASS,v=e.inputType&InputType.TYPE_MASK_VARIATION;return (e.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0||c==InputType.TYPE_NULL||(c==InputType.TYPE_CLASS_TEXT&&(v==InputType.TYPE_TEXT_VARIATION_PASSWORD||v==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||v==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||(c==InputType.TYPE_CLASS_NUMBER&&v==InputType.TYPE_NUMBER_VARIATION_PASSWORD);}
 void refresh(){if(board!=null)board.refresh();}
 boolean isUpper(){return upper||caps;}
 boolean isGerman(){return german;}
 boolean isSymbols(){return symbols;}
 boolean isSecure(){return secure;}
 boolean isListening(){return listening;}
 String enterLabel(){int a=editor==null?0:editor.imeOptions&EditorInfo.IME_MASK_ACTION;if(editor!=null&&(editor.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)!=0)return "return";return a==EditorInfo.IME_ACTION_SEARCH?"search":a==EditorInfo.IME_ACTION_DONE?"done":a==EditorInfo.IME_ACTION_GO?"go":a==EditorInfo.IME_ACTION_SEND?"send":a==EditorInfo.IME_ACTION_NEXT?"next":"return";}
 private void updateCaps(){if(caps)return;InputConnection ic=getCurrentInputConnection();upper=ic!=null&&editor!=null&&ic.getCursorCapsMode(editor.inputType)!=0;}
 private void count(){if(secure)return;long now=SystemClock.elapsedRealtime();strokes.addLast(now);while(!strokes.isEmpty()&&now-strokes.peekFirst()>60000)strokes.removeFirst();}
 String wpm(){if(secure)return german?"Deutsch":"English";long now=SystemClock.elapsedRealtime();while(!strokes.isEmpty()&&now-strokes.peekFirst()>60000)strokes.removeFirst();if(strokes.isEmpty())return "0 wpm";long elapsed=Math.max(10000,now-strokes.peekFirst());return Math.round(strokes.size()*12000f/elapsed)+" wpm";}
 void key(String code){
  InputConnection ic=getCurrentInputConnection();
  switch(code){
   case "shift": if(symbols){symbols=false;break;}long now=SystemClock.elapsedRealtime();if(now-lastShift<350&&!caps){caps=true;upper=true;}else{upper=!isUpper();caps=false;}lastShift=now;break;
   case "symbols": symbols=!symbols;break;
   case "globe": german=!german;break;
   case "picker": getSystemService(InputMethodManager.class).showInputMethodPicker();return;
   case "mic": startSpeech();return;
   case "delete": if(ic!=null){if(!ic.deleteSurroundingTextInCodePoints(1,0))ic.deleteSurroundingText(1,0);}break;
   case "enter": if(ic!=null){if("return".equals(enterLabel())||!sendDefaultEditorAction(true))ic.commitText("\n",1);}updateCaps();break;
   case "space": if(ic!=null){ic.commitText(" ",1);count();}updateCaps();break;
   default: if(ic!=null){String text=code.startsWith("suggest:")?code.substring(8)+" ":code;ic.commitText(text,1);if(!code.startsWith("suggest:"))count();updateCaps();}break;
  }
  refresh();
 }
 private void stopSpeech(){SpeechRecognizer old=speech;speech=null;listening=false;if(old!=null){try{old.cancel();old.destroy();}catch(Exception ignored){}}}
 private void startSpeech(){
  if(secure){Toast.makeText(this,"Voice input disabled for private fields",Toast.LENGTH_SHORT).show();return;}
  if(listening){stopSpeech();refresh();return;}
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){Toast.makeText(this,"Enable microphone permission in the keyboard app",Toast.LENGTH_SHORT).show();return;}
  if(!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){Toast.makeText(this,"On-device voice recognition unavailable",Toast.LENGTH_SHORT).show();return;}
  final int session=generation;
  try{
   speech=SpeechRecognizer.createOnDeviceSpeechRecognizer(this);
   speech.setRecognitionListener(new RecognitionListener(){
    public void onReadyForSpeech(Bundle p){}public void onBeginningOfSpeech(){}public void onRmsChanged(float v){}public void onBufferReceived(byte[] b){}public void onEndOfSpeech(){}public void onPartialResults(Bundle b){}public void onEvent(int t,Bundle b){}
    public void onError(int e){if(session!=generation)return;stopSpeech();refresh();Toast.makeText(ReferenceIme.this,"Voice input unavailable ("+e+")",Toast.LENGTH_SHORT).show();}
    public void onResults(Bundle b){if(session!=generation)return;ArrayList<String> r=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);InputConnection ic=getCurrentInputConnection();if(!secure&&ic!=null&&r!=null&&!r.isEmpty())ic.commitText(r.get(0),1);stopSpeech();updateCaps();refresh();}
   });
   Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,german?"de-DE":"en-US");i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,false);i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
   listening=true;speech.startListening(i);refresh();
  }catch(Exception e){stopSpeech();refresh();Toast.makeText(this,"On-device microphone unavailable",Toast.LENGTH_SHORT).show();}
 }
}
