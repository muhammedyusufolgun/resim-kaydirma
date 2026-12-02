package com.olgun.resimkaydirma;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.*;import android.view.*;import android.widget.*;import java.util.*;
public class MainActivity extends Activity {
 int n=3; int[] tiles; Bitmap photo; boolean running=false; long start,elapsed,lastTap; TextView timer; Button play; Spinner grid; Board board; Handler h=new Handler(Looper.getMainLooper());
 int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
 int c(String s){return Color.parseColor(s);}
 Runnable tick=new Runnable(){public void run(){if(running){elapsed=SystemClock.elapsedRealtime()-start;showTime();h.postDelayed(this,16);}}};
 void showTime(){timer.setText(String.format(Locale.US,"%02d:%02d:%02d",elapsed/60000,(elapsed/1000)%60,(elapsed/10)%100));}
 void stop(){running=false;h.removeCallbacks(tick);play.setText("Başla");play.setBackgroundTintList(android.content.res.ColorStateList.valueOf(c("#B9E8B5")));showTime();}
 void resetClock(){elapsed=0;stop();}
 void identity(){tiles=new int[n*n];for(int i=0;i<tiles.length;i++)tiles[i]=i;board.invalidate();}
 Button button(String s,String color){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.BLACK);b.setTextSize(12);b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(c(color)));return b;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.WHITE);getWindow().setNavigationBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(Color.WHITE);root.setSaveEnabled(false);setContentView(root);
 root.setOnApplyWindowInsetsListener((v,in)->{android.graphics.Insets bars=android.os.Build.VERSION.SDK_INT>=30?in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()):null;if(bars!=null)v.setPadding(bars.left,bars.top,bars.right,bars.bottom);else v.setPadding(0,in.getSystemWindowInsetTop(),0,in.getSystemWindowInsetBottom());return in;});root.requestApplyInsets();
 View space=new View(this);root.addView(space,new LinearLayout.LayoutParams(-1,dp(48)));
 TextView title=new TextView(this);title.setText("Resim Kaydırma");title.setTextColor(Color.WHITE);title.setBackgroundColor(Color.BLACK);title.setGravity(17);title.setTextSize(21);title.setTypeface(null,1);root.addView(title,new LinearLayout.LayoutParams(-1,dp(36)));
 title.setOnClickListener(v->{long now=SystemClock.elapsedRealtime();if(now-lastTap<400){lastTap=0;new AlertDialog.Builder(this).setItems(new String[]{"Sıfırla"},(d,w)->confirm()).show();}else lastTap=now;});
 LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);root.addView(row,new LinearLayout.LayoutParams(-1,dp(48)));
 Button file=button("Dosya","#B8E3FA");row.addView(file,new LinearLayout.LayoutParams(0,-1,1));
 grid=new Spinner(this);grid.setBackgroundColor(c("#FFD5A5"));ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Izgara 3x3","Izgara 4x4","Izgara 5x5","Izgara 6x6"});grid.setAdapter(a);row.addView(grid,new LinearLayout.LayoutParams(0,-1,1.55f));
 play=button("Başla","#B9E8B5");row.addView(play,new LinearLayout.LayoutParams(0,-1,1));
 timer=new TextView(this);timer.setGravity(17);timer.setTextColor(Color.BLACK);timer.setTypeface(Typeface.MONOSPACE,1);timer.setTextSize(14);row.addView(timer,new LinearLayout.LayoutParams(0,-1,1.4f));
 board=new Board();root.addView(board,new LinearLayout.LayoutParams(-1,0,1));
 TextView footer=new TextView(this);footer.setText("Muhammed Yusuf OLGUN");footer.setTextColor(Color.GRAY);footer.setGravity(17);footer.setTextSize(12);root.addView(footer,new LinearLayout.LayoutParams(-1,dp(26)));
 identity();resetClock();
 grid.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long id){if(n!=pos+3){n=pos+3;resetClock();identity();}}});
 file.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_LOCAL_ONLY,true);startActivityForResult(i,1);});
 play.setOnClickListener(v->{if(running){elapsed=SystemClock.elapsedRealtime()-start;stop();return;}if(photo==null){Toast.makeText(this,"Önce resim seçin",0).show();return;}identity();Random r=new Random();for(int i=tiles.length-1;i>0;i--){int j=r.nextInt(i+1);int t=tiles[i];tiles[i]=tiles[j];tiles[j]=t;}if(solved()){tiles[0]=1;tiles[1]=0;}elapsed=0;start=SystemClock.elapsedRealtime();running=true;play.setText("Bitir");play.setBackgroundTintList(android.content.res.ColorStateList.valueOf(c("#FFB5B5")));board.invalidate();h.post(tick);});
 }
 void confirm(){new AlertDialog.Builder(this).setMessage("Resim ve sayaç sıfırlansın mı?").setNegativeButton("Hayır",null).setPositiveButton("Evet",(d,w)->new AlertDialog.Builder(this).setMessage("Sıfırlamayı onaylıyor musunuz?").setNegativeButton("İptal",null).setPositiveButton("Sıfırla",(e,z)->{photo=null;n=3;grid.setSelection(0);resetClock();identity();}).show()).show();}
 protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==1&&result==RESULT_OK&&data!=null){try{BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(java.io.InputStream s=getContentResolver().openInputStream(data.getData())){BitmapFactory.decodeStream(s,null,o);}o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>2400)o.inSampleSize*=2;o.inJustDecodeBounds=false;Bitmap p;try(java.io.InputStream s=getContentResolver().openInputStream(data.getData())){p=BitmapFactory.decodeStream(s,null,o);}if(p==null)throw new Exception();photo=p;resetClock();identity();}catch(Exception e){Toast.makeText(this,"Resim açılamadı",0).show();}}}
 boolean solved(){for(int i=0;i<tiles.length;i++)if(tiles[i]!=i)return false;return true;}
 void win(){elapsed=SystemClock.elapsedRealtime()-start;stop();Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator())v.vibrate(VibrationEffect.createOneShot(1000,VibrationEffect.DEFAULT_AMPLITUDE));new AlertDialog.Builder(this).setTitle("Tebrikler").setMessage(timer.getText()).setPositiveButton("Tamam",null).show();}
 protected void onDestroy(){h.removeCallbacks(tick);photo=null;super.onDestroy();}
 class Board extends View{Paint p=new Paint(3);int selected=-1;Board(){super(MainActivity.this);}protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth()/(float)n,hh=getHeight()/(float)n;if(photo==null)return;for(int i=0;i<tiles.length;i++){int t=tiles[i];int x=t%n,y=t/n;Rect src=new Rect(x*photo.getWidth()/n,y*photo.getHeight()/n,(x+1)*photo.getWidth()/n,(y+1)*photo.getHeight()/n);RectF dst=new RectF(i%n*w,i/n*hh,(i%n+1)*w,(i/n+1)*hh);p.setStyle(Paint.Style.FILL);canvas.drawBitmap(photo,src,dst,p);p.setStyle(Paint.Style.STROKE);p.setColor(Color.BLACK);p.setStrokeWidth(dp(2));canvas.drawRect(dst,p);}p.setStrokeWidth(dp(5));canvas.drawRect(0,0,getWidth(),getHeight(),p);p.setStyle(Paint.Style.FILL);}
 int cell(float x,float y){if(x<0||y<0||x>=getWidth()||y>=getHeight())return -1;return (int)(y*n/getHeight())*n+(int)(x*n/getWidth());}
 public boolean onTouchEvent(android.view.MotionEvent e){if(!running)return false;if(e.getAction()==MotionEvent.ACTION_DOWN){selected=cell(e.getX(),e.getY());return true;}if(e.getAction()==MotionEvent.ACTION_UP){int dest=cell(e.getX(),e.getY());if(selected>=0&&dest>=0&&dest!=selected){int t=tiles[selected];tiles[selected]=tiles[dest];tiles[dest]=t;invalidate();if(solved())win();}selected=-1;return true;}return true;}
 }
}
