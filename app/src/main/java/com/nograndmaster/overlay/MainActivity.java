package com.nograndmaster.overlay;
import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Random random=new Random();
 private LinearLayout root,panel,controls;
 private TextView eval,badge,heading;
 private int delay=3000,error=5,theme=0;
 private boolean minimized=false;
 private final Runnable tick=new Runnable(){public void run(){
 double value=random.nextDouble()*4-2;
 eval.setText(String.format(Locale.US,"%+.2f",value));
 eval.setTextColor(value>=0?0xff36c879:0xff6495ed);
 badge.setText(random.nextInt(100)<error?"SIMULATED BLUNDER":random.nextInt(10)==0?"BRILLIANT (DEMO)":"");
 badge.setVisibility(badge.getText().length()==0?View.GONE:View.VISIBLE);
 handler.postDelayed(this,delay);
 }};
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setGravity(Gravity.CENTER);return t;}
 private Button button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->action.run());return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);
 root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(32),dp(16),dp(16));setContentView(root);
 heading=text("NoGrandmaster V2 • Simulation",22);root.addView(heading);
 FrameLayout area=new FrameLayout(this);root.addView(area,new LinearLayout.LayoutParams(-1,0,1));
 panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(12),dp(12),dp(12),dp(12));area.addView(panel,new FrameLayout.LayoutParams(dp(270),-2,Gravity.TOP|Gravity.LEFT));
 TextView handle=text("Drag panel",16);panel.addView(handle);
 handle.setOnTouchListener(new View.OnTouchListener(){float x,y;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX()-panel.getX();y=e.getRawY()-panel.getY();return true;case MotionEvent.ACTION_MOVE:panel.setX(Math.max(0,Math.min(area.getWidth()-panel.getWidth(),e.getRawX()-x)));panel.setY(Math.max(0,Math.min(area.getHeight()-panel.getHeight(),e.getRawY()-y)));return true;default:return true;}}});
 controls=new LinearLayout(this);controls.setOrientation(1);panel.addView(controls);
 eval=text("+0.00",32);controls.addView(eval);badge=text("",16);badge.setBackgroundColor(0xffffd700);badge.setTextColor(Color.BLACK);badge.setVisibility(View.GONE);controls.addView(badge);
 controls.addView(button("Settings",()->settings()));
 Button toggle=new Button(this);toggle.setText("Minimize");toggle.setOnClickListener(v->{minimized=!minimized;controls.setVisibility(minimized?View.GONE:View.VISIBLE);toggle.setText(minimized?"Restore":"Minimize");});panel.addView(toggle);
 applyTheme();}
 private void applyTheme(){boolean light=theme==1;root.setBackgroundColor(light?0xffeeeeee:theme==2?Color.BLACK:0xff151922);panel.setBackgroundColor(light?Color.WHITE:0xff252a35);heading.setTextColor(light?Color.BLACK:Color.WHITE);}
 private void settings(){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(20),dp(12),dp(20),dp(12));TextView d=text("Delay: "+delay+" ms",16);box.addView(d);SeekBar ds=new SeekBar(this);ds.setMax(9);ds.setProgress(delay/1000-1);box.addView(ds);ds.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){delay=(p+1)*1000;d.setText("Delay: "+delay+" ms");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
 TextView er=text("Simulated error rate: "+error+"%",16);box.addView(er);SeekBar es=new SeekBar(this);es.setMax(100);es.setProgress(error);box.addView(es);es.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){error=p;er.setText("Simulated error rate: "+p+"%");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
 box.addView(button("Cycle theme",()->{theme=(theme+1)%3;applyTheme();}));new AlertDialog.Builder(this).setTitle("Demo settings").setView(box).setPositiveButton("Done",null).show();}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);handler.postDelayed(tick,delay);}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
 @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
}