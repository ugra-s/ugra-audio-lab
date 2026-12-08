package com.gif2sticker.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaExtractor;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** Independent audio workspace. Exports ordinary MP4, not a WhatsApp sound sticker. */
public class AudioActivity extends Activity {
    private File source, audio, rendered, recording, work;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private MediaRecorder recorder;
    private VideoView video;
    private TextView status, audioLabel, volumeLabel;
    private EditText videoStart, videoLength, audioStart;
    private SeekBar volume;
    private LinearLayout body;
    private Button original, pick, record, preview, save;
    private boolean busy, hasOriginal, dark;
    private int ink, muted, panel, background;
    private static final int PICK_AUDIO=51, SAVE_VIDEO=52, MIC=53;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        String path=getIntent().getStringExtra("source");
        try {
            source=path==null?null:new File(path).getCanonicalFile();
            if(source==null||!source.isFile()||!source.getPath().startsWith(getCacheDir().getCanonicalPath()+File.separator)) throw new IOException("Import media in Studio first.");
            work=new File(getCacheDir(),"audio_lab_"+System.nanoTime());
            if(!work.mkdirs()) throw new IOException("Cannot create audio workspace");
        }catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();finish();return;}
        dark=getIntent().getBooleanExtra("dark",false);
        ink=dark?0xffeeeeef:0xff202024; muted=dark?0xffb3b3b9:0xff63636b; panel=dark?0xff29292d:0xffffffff; background=dark?0xff121214:0xfff1f1f4;
        getWindow().setStatusBarColor(background);getWindow().setNavigationBarColor(background);
        if(!dark)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(background);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(20),dp(14),dp(20),dp(28));scroll.addView(body);setContentView(scroll);
        Button back=button("‹  Studio",()->finish());body.addView(back);
        TextView title=text("Audio Lab",29,ink);title.setTypeface(null,1);body.addView(title);
        body.addView(text("Experimental • synchronized MP4 preview",13,muted));
        video=new VideoView(this);video.setBackgroundColor(Color.BLACK);LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,dp(215));vp.topMargin=dp(14);body.addView(video,vp);
        audioLabel=text("Checking source audio…",14,ink);body.addView(audioLabel);
        original=button("Use original sound",()->{if(hasOriginal){audio=source;changed("Original sound selected");audioStart.setText(videoStart.getText());}});body.addView(original);
        pick=button("Import audio file",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("audio/*");startActivityForResult(i,PICK_AUDIO);});body.addView(pick);
        record=button("Record sound",()->{if(recorder!=null)stopRecording();else if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},MIC);else startRecording();});body.addView(record);
        videoStart=number("Video start (seconds)",Math.max(0,getIntent().getFloatExtra("start",0)));
        videoLength=number("Video length (seconds, 0.3–9.8)",Math.min(9.8,Math.max(.3,getIntent().getFloatExtra("length",3))));
        audioStart=number("Audio start (seconds)",0);
        volumeLabel=text("Volume · 100%",14,ink);body.addView(volumeLabel);volume=new SeekBar(this);volume.setMax(200);volume.setProgress(100);body.addView(volume);volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int p,boolean user){volumeLabel.setText("Volume · "+p+"%");}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
        preview=button("Render & preview with sound",()->render(false));body.addView(preview);save=button("Export MP4 with sound",()->render(true));body.addView(save);
        status=text("",13,muted);body.addView(status);body.addView(text("Audio is not included in ordinary WebP stickers. Direct WhatsApp sound-sticker export awaits official third-party support. This screen uses the source media, not Studio crop, speed, text or reverse edits.",12,muted));
        setBusy(true,"Checking media…");io.execute(()->{boolean found=hasAudio(source);runOnUiThread(()->{if(isFinishing()||isDestroyed())return;hasOriginal=found;audio=found?source:null;if(found)audioStart.setText(videoStart.getText());audioLabel.setText(found?"Original sound selected":"No original audio — import or record sound");setBusy(false,"Choose sound and render a preview.");});});
    }
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int sp,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);t.setPadding(0,dp(8),0,dp(8));return t;}
    private Button button(String s,Runnable click){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(ink);GradientDrawable bg=new GradientDrawable();bg.setColor(panel);bg.setCornerRadius(dp(24));bg.setStroke(dp(1),dark?0xff444449:0xffdddddf);b.setBackground(bg);b.setMinHeight(dp(46));b.setPadding(dp(12),dp(8),dp(12),dp(8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);b.setLayoutParams(lp);b.setOnClickListener(v->click.run());return b;}
    private EditText number(String label,double value){body.addView(text(label,13,ink));EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(ink);e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);e.setText(String.format(Locale.US,"%.2f",value));body.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
    private static boolean hasAudio(File f){MediaExtractor ex=new MediaExtractor();try{ex.setDataSource(f.getAbsolutePath());for(int j=0;j<ex.getTrackCount();j++){String m=ex.getTrackFormat(j).getString("mime");if(m!=null&&m.startsWith("audio/"))return true;}}catch(Exception ignored){}finally{ex.release();}return false;}
    private void setBusy(boolean v,String message){busy=v;status.setText(message);refresh();}
    private void refresh(){boolean ready=!busy&&recorder==null;original.setEnabled(ready&&hasOriginal);pick.setEnabled(ready);record.setEnabled(!busy);preview.setEnabled(ready&&audio!=null);save.setEnabled(ready&&audio!=null);videoStart.setEnabled(ready);videoLength.setEnabled(ready);audioStart.setEnabled(ready);volume.setEnabled(ready);}
    private void changed(String label){video.stopPlayback();audioLabel.setText(label);audioStart.setText("0.00");status.setText("Render to hear the updated mix.");refresh();}
    @Override public void onRequestPermissionsResult(int req,String[] permissions,int[] results){super.onRequestPermissionsResult(req,permissions,results);if(req==MIC&&results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)startRecording();else if(req==MIC)status.setText("Microphone permission denied.");}
    private void startRecording(){if(busy||recorder!=null)return;try{video.stopPlayback();recording=new File(work,"record_"+System.nanoTime()+".m4a");recorder=new MediaRecorder(this);recorder.setAudioSource(MediaRecorder.AudioSource.MIC);recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);recorder.setAudioEncodingBitRate(96000);recorder.setMaxDuration(30000);recorder.setOutputFile(recording.getAbsolutePath());recorder.setOnInfoListener((r,what,extra)->{if(what==MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED)stopRecording();});recorder.prepare();recorder.start();record.setText("Stop recording");status.setText("Recording… (maximum 30 seconds)");refresh();}catch(Exception e){releaseRecorder();status.setText("Recording failed: "+e.getMessage());refresh();}}
    private void releaseRecorder(){if(recorder!=null){try{recorder.release();}catch(Exception ignored){}recorder=null;}if(record!=null)record.setText("Record sound");}
    private void stopRecording(){if(recorder==null)return;boolean ok=false;try{recorder.stop();ok=recording.isFile()&&recording.length()>100;}catch(Exception ignored){}finally{releaseRecorder();}if(ok){audio=recording;changed("Recorded sound selected");}else{if(recording!=null)recording.delete();status.setText("Recording too short or failed.");refresh();}}
    @Override protected void onPause(){super.onPause();if(recorder!=null)stopRecording();if(video!=null&&video.isPlaying())video.pause();}
    private double read(EditText field,double min,double max){double d=Double.parseDouble(field.getText().toString());if(!Double.isFinite(d)||d<min||d>max)throw new IllegalArgumentException("Invalid trim value");return d;}
    private void render(boolean export){if(busy||recorder!=null||audio==null)return;double vs,len,as;try{vs=read(videoStart,0,3600);len=read(videoLength,.3,9.8);as=read(audioStart,0,3600);}catch(Exception e){status.setText("Enter valid trim values.");return;}File sound=audio;double gain=volume.getProgress()/100.0;video.stopPlayback();setBusy(true,"Rendering synchronized preview…");io.execute(()->{File out=new File(work,"mix_"+System.nanoTime()+".mp4");try{AudioCodec.mix(this,source,sound,out,vs,len,as,gain);runOnUiThread(()->{if(isFinishing()||isDestroyed())return;File old=rendered;rendered=out;if(old!=null)old.delete();setBusy(false,"Preview ready — MP4 with sound");video.setOnPreparedListener(mp->{mp.setLooping(true);video.start();});video.setOnErrorListener((mp,w,e)->{status.setText("Device could not play preview; MP4 export remains available.");return true;});video.setVideoURI(Uri.fromFile(out));if(export){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("video/mp4");i.putExtra(Intent.EXTRA_TITLE,"UgraAudio_"+System.currentTimeMillis()+".mp4");startActivityForResult(i,SAVE_VIDEO);}});}catch(Exception e){out.delete();runOnUiThread(()->{if(!isDestroyed())setBusy(false,"Render failed: "+e.getMessage());});}});}
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();if(req==PICK_AUDIO){setBusy(true,"Importing sound…");io.execute(()->{File f=new File(work,"import_"+System.nanoTime()+".audio");try{try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(f)){if(in==null)throw new IOException("Cannot read audio");MainActivity.copy(in,out,50000000);}if(!hasAudio(f))throw new IOException("No supported audio track");runOnUiThread(()->{if(isDestroyed())return;audio=f;setBusy(false,"Audio imported");changed("Imported sound selected");});}catch(Exception e){f.delete();runOnUiThread(()->{if(!isDestroyed())setBusy(false,"Import failed: "+e.getMessage());});}});}else if(req==SAVE_VIDEO&&rendered!=null){File f=rendered;setBusy(true,"Saving MP4…");io.execute(()->{try(InputStream in=new FileInputStream(f);OutputStream out=getContentResolver().openOutputStream(uri)){if(out==null)throw new IOException("Cannot open destination");MainActivity.copy(in,out,100000000);runOnUiThread(()->{if(!isDestroyed())setBusy(false,"MP4 saved successfully");});}catch(Exception e){runOnUiThread(()->{if(!isDestroyed())setBusy(false,"Save failed: "+e.getMessage());});}});}}
    @Override protected void onDestroy(){if(video!=null)video.stopPlayback();releaseRecorder();File dir=work;if(dir!=null)io.execute(()->{File[] files=dir.listFiles();if(files!=null)for(File f:files)f.delete();dir.delete();});io.shutdown();super.onDestroy();}
}
