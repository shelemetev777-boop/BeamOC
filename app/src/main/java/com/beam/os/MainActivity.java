package com.beam.os;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
 private static final int BG=Color.rgb(8,13,24),PANEL=Color.rgb(18,29,47),CYAN=Color.rgb(69,200,255),MUTED=Color.rgb(145,164,190);
 private LinearLayout root; private GridLayout grid; private TextView clock;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){if(clock!=null)clock.setText(new SimpleDateFormat("EEE, d MMM  HH:mm",Locale.getDefault()).format(new Date()));handler.postDelayed(this,30000);}};
 private static class AppEntry{String label,pkg;android.graphics.drawable.Drawable icon;AppEntry(String l,String p,android.graphics.drawable.Drawable i){label=l;pkg=p;icon=i;}}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);build();loadApps();}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(tick);handler.post(tick);loadApps();}
 @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
 private GradientDrawable shape(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(22);if(stroke!=0)d.setStroke(2,stroke);return d;}
 private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(Gravity.CENTER_VERTICAL);return t;}
 private void build(){
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(34,22,34,18);root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(12,23,41),BG,Color.rgb(5,9,17)}));setContentView(root);
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);root.addView(top,new LinearLayout.LayoutParams(-1,58));top.addView(label("BEAM",27,Color.WHITE,true));top.addView(label("  OS / HOME",13,CYAN,true));View sp=new View(this);top.addView(sp,new LinearLayout.LayoutParams(0,1,1));clock=label("",16,Color.WHITE,true);top.addView(clock);top.addView(label("   ● READY",12,CYAN,true));
  LinearLayout hero=new LinearLayout(this);hero.setOrientation(1);hero.setPadding(22,14,22,14);hero.setBackground(shape(PANEL,Color.rgb(37,66,95)));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,92);hp.setMargins(0,12,0,14);root.addView(hero,hp);hero.addView(label("YOUR SPACE. YOUR CONTENT.",21,Color.WHITE,true));hero.addView(label("Быстрый доступ к приложениям XREAL Beam",14,MUTED,false));
  LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);root.addView(head,new LinearLayout.LayoutParams(-1,38));head.addView(label("ПРИЛОЖЕНИЯ",13,CYAN,true));View gap=new View(this);head.addView(gap,new LinearLayout.LayoutParams(0,1,1));TextView refresh=label("↻ ОБНОВИТЬ",12,MUTED,true);refresh.setFocusable(true);refresh.setPadding(12,4,12,4);refresh.setBackground(shape(PANEL,CYAN));refresh.setOnClickListener(v->loadApps());head.addView(refresh);
  ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));grid=new GridLayout(this);grid.setColumnCount(4);scroll.addView(grid);
  LinearLayout foot=new LinearLayout(this);foot.setGravity(Gravity.CENTER_VERTICAL);root.addView(foot,new LinearLayout.LayoutParams(-1,30));foot.addView(label("BEAM OS 1.0",11,MUTED,true));View fsp=new View(this);foot.addView(fsp,new LinearLayout.LayoutParams(0,1,1));TextView settings=label("⚙ НАСТРОЙКИ ANDROID",11,MUTED,true);settings.setFocusable(true);settings.setOnClickListener(v->{try{startActivity(new Intent("android.settings.SETTINGS"));}catch(Exception ignored){}});foot.addView(settings);
 }
 private void loadApps(){if(grid==null)return;grid.removeAllViews();PackageManager pm=getPackageManager();Intent q=new Intent(Intent.ACTION_MAIN,null);q.addCategory(Intent.CATEGORY_LAUNCHER);List<android.content.pm.ResolveInfo> found=pm.queryIntentActivities(q,0);List<AppEntry> apps=new ArrayList<>();for(android.content.pm.ResolveInfo r:found){String p=r.activityInfo.packageName;if(!p.equals(getPackageName()))apps.add(new AppEntry(r.loadLabel(pm).toString(),p,r.loadIcon(pm)));}Collections.sort(apps,(a,b)->a.label.compareToIgnoreCase(b.label));if(apps.isEmpty()){grid.addView(label("Приложения пока не найдены.",16,MUTED,false));return;}
  for(AppEntry a:apps){LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setGravity(Gravity.CENTER);card.setPadding(8,8,8,8);card.setBackground(shape(PANEL,Color.rgb(34,54,78)));card.setFocusable(true);card.setClickable(true);card.setOnFocusChangeListener((v,f)->v.setBackground(shape(f?Color.rgb(26,55,80):PANEL,f?CYAN:Color.rgb(34,54,78))));card.setOnClickListener(v->launch(a.pkg));ImageView icon=new ImageView(this);icon.setImageDrawable(a.icon);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(52,52);ip.bottomMargin=6;card.addView(icon,ip);TextView name=label(a.label,13,Color.WHITE,true);name.setGravity(Gravity.CENTER);name.setMaxLines(2);card.addView(name,new LinearLayout.LayoutParams(-1,38));GridLayout.LayoutParams gp=new GridLayout.LayoutParams();gp.width=0;gp.height=112;gp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);gp.setMargins(5,5,5,5);grid.addView(card,gp);}
 }
 private void launch(String pkg){Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i!=null)try{startActivity(i);}catch(Exception ignored){}}
 @Override public boolean onKeyDown(int code,KeyEvent e){if(code==KeyEvent.KEYCODE_MENU){try{startActivity(new Intent("android.settings.SETTINGS"));}catch(Exception ignored){}return true;}return super.onKeyDown(code,e);}
}
