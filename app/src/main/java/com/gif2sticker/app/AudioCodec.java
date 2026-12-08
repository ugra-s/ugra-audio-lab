package com.gif2sticker.app;
import android.content.Context;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
/** Experimental MP4 muxing only; does not modify the WebP sticker format. */
final class AudioCodec {
 static String num(double x){return String.format(Locale.US,"%.4f",x);}
 static void mix(Context c,File video,File audio,File dest,double start,double length,double audioStart,double gain)throws Exception{
  File bin=new File(c.getApplicationInfo().nativeLibraryDir,"libgifffmpeg.so");if(!bin.canExecute())throw new IOException("FFmpeg not installed");
  File log=new File(dest.getParentFile(),dest.getName()+".log");
  List<String> args=Arrays.asList(bin.getAbsolutePath(),"-hide_banner","-nostdin","-loglevel","error","-y","-protocol_whitelist","file,pipe","-ss",num(start),"-i",video.getAbsolutePath(),"-protocol_whitelist","file,pipe","-ss",num(audioStart),"-i",audio.getAbsolutePath(),"-map","0:v:0","-map","1:a:0","-vf","scale=480:480:force_original_aspect_ratio=decrease:force_divisible_by=2,fps=24,format=yuv420p","-af","volume="+num(gain)+",apad","-c:v","mpeg4","-q:v","4","-c:a","aac","-b:a","96k","-ar","44100","-ac","2","-t",num(length),"-shortest","-movflags","+faststart",dest.getAbsolutePath());
  Process p=new ProcessBuilder(args).redirectErrorStream(true).redirectOutput(log).start();try{if(!p.waitFor(180,TimeUnit.SECONDS)){p.destroyForcibly();throw new IOException("Audio rendering timed out");}if(p.exitValue()!=0||!dest.isFile()||dest.length()<32){String error="";try(InputStream in=new FileInputStream(log)){byte[] b=new byte[2048];int n=in.read(b);if(n>0)error=new String(b,0,n,java.nio.charset.StandardCharsets.UTF_8);}throw new IOException("FFmpeg: "+error);}}finally{if(p.isAlive())p.destroyForcibly();log.delete();}
 }
}
