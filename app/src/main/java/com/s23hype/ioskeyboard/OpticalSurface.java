package com.s23hype.ioskeyboard;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;

/** Original procedural lighting, not a capture or refraction of the app behind the IME. */
final class OpticalSurface {
 private RuntimeShader effect;
 private boolean failed;
 private static final String SOURCE =
 "uniform float2 size; uniform float radius; uniform float night; uniform float pressed;"+
 "half4 main(float2 xy) {"+
 "float2 p=xy-size*.5; float2 q=abs(p)-(size*.5-radius);"+
 "float d=length(max(q,float2(0.0)))+min(max(q.x,q.y),0.0)-radius;"+
 "float edge=max(0.0,-d); float b=max(1.0,min(size.x,size.y));"+
 "float2 n=(xy/size)*2.0-1.0;"+
 "float rim=exp(-edge/(b*.035+0.2));"+
 "float halo=exp(-edge/(b*.12+0.2));"+
 "float top=clamp(.52-n.y*.42+n.x*.12,0.0,1.0);"+
 "float bottom=smoothstep(.28,1.0,n.y);"+
 "float spec=rim*(.10+.26*top+.16*bottom)+halo*.035;"+
 "float broad=exp(-dot(n-float2(-.32,-.78),n-float2(-.32,-.78))*2.1)*.045;"+
 "float a=clamp((spec+broad)*(0.48+night*.52)*(1.0+.18*pressed),0.0,.45);"+
 "return half4(half3(a),half(a)); }";
 boolean prepare(float w,float h,float r,boolean dark,float pressed){
  if(Build.VERSION.SDK_INT<33||failed||w<2||h<2)return false;
  try{if(effect==null)effect=new RuntimeShader(SOURCE);
   effect.setFloatUniform("size",w,h);effect.setFloatUniform("radius",r);
   effect.setFloatUniform("night",dark?1f:0f);effect.setFloatUniform("pressed",Math.max(0,pressed));return true;
  }catch(Throwable e){failed=true;effect=null;return false;}
 }
 Shader shader(){return effect;}
}
