package net.kdt.pojavlaunch;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class BlockRushActivity extends Activity {
    private static final int PICK=29;
    private static final int BG=0xff171c20, CARD=0xff252d33, GREEN=0xff77db48;
    private android.content.SharedPreferences prefs;
    private TextView profile, info;
    private SkinView skin;
    private boolean slim;
    private String name;
    private static native String sha256(byte[] input);
    static { try { System.loadLibrary("blockrush_core"); } catch (UnsatisfiedLinkError ignored) {} }

    int dp(float v) { return Math.round(v*getResources().getDisplayMetrics().density); }
    android.graphics.drawable.GradientDrawable bg(int color) {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(14)); return d;
    }
    TextView label(String t,int size,int color) {
        TextView v=new TextView(this); v.setText(t); v.setTextSize(size); v.setTextColor(color); v.setPadding(dp(8),dp(8),dp(8),dp(8)); return v;
    }
    Button button(String t,int color,Runnable r) {
        Button b=new Button(this); b.setText(t); b.setAllCaps(false); b.setTextColor(color==GREEN?0xff152510:Color.WHITE);
        b.setBackground(bg(color)); b.setMinHeight(dp(48)); b.setOnClickListener(v->r.run()); return b;
    }
    void add(LinearLayout l,View v,int h) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,h<0?h:dp(h)); p.bottomMargin=dp(10); l.addView(v,p);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        prefs=getSharedPreferences("blockrush_profiles",0);
        name=prefs.getString("active","Player"); 
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(16),dp(10),dp(16),dp(18)); scroll.addView(root); setContentView(scroll);
        add(root,label("▣  BlockRush",27,GREEN),-2);
        profile=label("",20,Color.WHITE); add(root,profile,-2);
        add(root,button("Сменить / создать локальный профиль",CARD,this::pickProfile),48);
        skin=new SkinView(this); skin.setBackground(bg(0xff183c2c)); skin.setClipToOutline(true); add(root,skin,320);
        LinearLayout row=new LinearLayout(this);
        row.addView(button("Загрузить PNG",0xff634a90,this::choose),new LinearLayout.LayoutParams(0,dp(50),1));
        row.addView(button("Помахать",0xff24649a,()->skin.wave()),new LinearLayout.LayoutParams(0,dp(50),1)); add(root,row,-2);
        add(root,button("Модель Classic / Slim",CARD,()->{slim=!slim;prefs.edit().putBoolean(name+".slim",slim).apply();skin.slim=slim;skin.invalidate();refresh();}),48);
        info=label("",12,0xffb5c2c7); add(root,info,-2);
        TextView build=label("MINECRAFT JAVA EDITION\nВерсии • Forge • Fabric",23,Color.WHITE); build.setBackground(bg(0xff24559a)); add(root,build,86);
        add(root,button("▶  Открыть игровой лаунчер",GREEN,()->startActivity(new Intent(this,TestStorageActivity.class))),58);
        add(root,label("Выбор версии, игровой аккаунт и установка игры — в лаунчере Amethyst. Скин и локальный профиль на этом экране пока относятся только к предпросмотру.",14,0xffb5c2c7),-2);
        add(root,label("BlockRush — неофициальная модификация Amethyst / PojavLauncher. LGPLv3; исходники и лицензии прилагаются к сборке.",12,0xff99a6ae),-2);
        loadProfile();
    }
    void refresh() {
        profile.setText(name+"  •  Локальный профиль");
        info.setText((slim?"Slim":"Classic")+" · "+prefs.getString(name+".hash","Стандартный скин"));
    }
    File file() {return new File(getFilesDir(),"skin_"+name+".png");}
    void loadProfile() {
        slim=prefs.getBoolean(name+".slim",false);
        skin.slim=slim; skin.tex=BitmapFactory.decodeFile(file().getAbsolutePath()); skin.invalidate(); refresh();
    }
    void pickProfile() {
        EditText e=new EditText(this);e.setSingleLine();e.setText(name);
        new AlertDialog.Builder(this).setTitle("Имя локального профиля").setView(e)
            .setPositiveButton("Выбрать",(d,w)->{
                String n=e.getText().toString().trim();
                if(!n.matches("[A-Za-z0-9_]{3,16}")){Toast.makeText(this,"3–16 латинских букв, цифр или _",Toast.LENGTH_LONG).show();return;}
                name=n;prefs.edit().putString("active",name).apply();loadProfile();
            }).setNegativeButton("Отмена",null).show();
    }
    void choose() {
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/png");i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i,PICK);
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request!=PICK||result!=RESULT_OK||data==null||data.getData()==null)return;
        try(InputStream in=getContentResolver().openInputStream(data.getData());ByteArrayOutputStream out=new ByteArrayOutputStream()){
            if(in==null)throw new IOException("Нет файла");
            byte[] buf=new byte[4096];int n;
            while((n=in.read(buf))!=-1){if(out.size()+n>1024*1024)throw new IOException("PNG слишком большой");out.write(buf,0,n);}
            byte[] bytes=out.toByteArray();
            if(bytes.length<8 || (bytes[0]&255)!=137 || bytes[1]!=80 || bytes[2]!=78 || bytes[3]!=71 || bytes[4]!=13 || bytes[5]!=10 || bytes[6]!=26 || bytes[7]!=10)throw new IOException("Нужен PNG");
            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
            BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);
            if(opts.outWidth!=64||(opts.outHeight!=64&&opts.outHeight!=32))throw new IOException("Нужен PNG 64×64 или 64×32");
            Bitmap bmp=BitmapFactory.decodeByteArray(bytes,0,bytes.length);
            if(bmp==null)throw new IOException("PNG повреждён");
            String hash;try{hash="SHA256 "+sha256(bytes);}catch(UnsatisfiedLinkError err){hash="PNG сохранён (Rust недоступен)";}
            android.util.AtomicFile f=new android.util.AtomicFile(file());FileOutputStream stream=f.startWrite();
            try{stream.write(bytes);f.finishWrite(stream);}catch(IOException err){f.failWrite(stream);throw err;}
            prefs.edit().putString(name+".hash",hash).apply();skin.tex=bmp;skin.invalidate();refresh();
        }catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}
    }

    static class SkinView extends View {
        Bitmap tex; boolean slim; float yaw=.25f,target=.25f; long waveStart=-10000; Paint p=new Paint(); ArrayList<Face> faces=new ArrayList<>();
        SkinView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);setContentDescription("Предпросмотр Minecraft скина; проведи пальцем для поворота");}
        void wave(){waveStart=android.os.SystemClock.uptimeMillis();invalidate();}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN||e.getAction()==MotionEvent.ACTION_MOVE){target=Math.max(-.8f,Math.min(.8f,(e.getX()/getWidth()-.5f)*1.6f));invalidate();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){target=.25f;wave();performClick();return true;} return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
        @Override public boolean onGenericMotionEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_HOVER_MOVE){target=Math.max(-.8f,Math.min(.8f,(e.getX()/getWidth()-.5f)*1.6f));invalidate();return true;}return super.onGenericMotionEvent(e);}
        static class Face{float[] xy;float depth;int u,v,w,h,color;Face(float[] q,float z,int a,int b,int c,int d,int col){xy=q;depth=z;u=a;v=b;w=c;h=d;color=col;}}
        void box(float x,float y,float z,float w,float h,float d,int u,int v,int color,float arm,float head){
            float[][] pts={{x,y,z},{x+w,y,z},{x+w,y+h,z},{x,y+h,z},{x,y,z-d},{x+w,y,z-d},{x+w,y+h,z-d},{x,y+h,z-d}};
            float cx=x+w/2,cz=z-d/2;
            for(float[] a:pts){
                if(arm!=0){float dx=a[0]-cx,dy=a[1]-y; a[0]=cx+(float)(dx*Math.cos(arm)-dy*Math.sin(arm));a[1]=y+(float)(dx*Math.sin(arm)+dy*Math.cos(arm));}
                if(head!=0){float dx=a[0]-cx,dz=a[2]-cz;a[0]=cx+(float)(dx*Math.cos(head)+dz*Math.sin(head));a[2]=cz+(float)(-dx*Math.sin(head)+dz*Math.cos(head));}
                float xx=a[0],zz=a[2];a[0]=(float)(xx*Math.cos(yaw)+zz*Math.sin(yaw));a[2]=(float)(-xx*Math.sin(yaw)+zz*Math.cos(yaw));a[1]+=a[2]*.20f;
            }
            int W=(int)w,H=(int)h,D=(int)d;
            int[][] ids={{0,1,2,3},{1,5,6,2},{5,4,7,6},{4,0,3,7},{4,5,1,0},{3,2,6,7}};
            int[][] uv={{u+D,v+D,W,H},{u+D+W,v+D,D,H},{u+2*D+W,v+D,W,H},{u,v+D,D,H},{u+D,v,W,D},{u+D+W,v,W,D}};
            for(int i=0;i<6;i++){float[] q=new float[8];float depth=0;for(int j=0;j<4;j++){float[] a=pts[ids[i][j]];q[j*2]=a[0];q[j*2+1]=a[1];depth+=a[2]/4;}
                float cross=(q[2]-q[0])*(q[5]-q[1])-(q[3]-q[1])*(q[4]-q[0]);
                if(cross<=.001f)continue;
                int[] t=uv[i];faces.add(new Face(q,depth,t[0],t[1],t[2],t[3],color));
            }
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);yaw+=(target-yaw)*.12f;float scale=Math.min(getWidth()/32f,getHeight()/41f);
            c.save();c.translate(getWidth()/2f,getHeight()*.13f);c.scale(scale,scale);
            p.setColor(0xff4b9b3b);c.drawRect(-12,33,12,35,p);p.setColor(0xff765234);c.drawRect(-12,35,12,38,p);
            long elapsed=android.os.SystemClock.uptimeMillis()-waveStart;
            float a=elapsed<1600?(float)(2.1*Math.sin(Math.PI*elapsed/1600)*(1+.12*Math.sin(elapsed*.025))):0;
            faces.clear();int aw=slim?3:4;boolean legacy=tex!=null&&tex.getHeight()==32;
            box(-4,0,4,8,8,8,0,0,0xffc39975,0,(target-yaw)*.5f);
            box(-4,8,2,8,12,4,16,16,0xff2b9f9e,0,0);
            box(-4-aw,8,2,aw,12,4,40,16,0xffc39975,a,0);
            box(4,8,2,aw,12,4,legacy?40:32,legacy?16:48,0xffc39975,0,0);
            box(-4,20,2,4,12,4,0,16,0xff3d477f,0,0);
            box(0,20,2,4,12,4,legacy?0:16,legacy?16:48,0xff3d477f,0,0);
            Collections.sort(faces,(l,r)->Float.compare(l.depth,r.depth));
            for(Face f:faces){Path path=new Path();path.moveTo(f.xy[0],f.xy[1]);for(int i=2;i<8;i+=2)path.lineTo(f.xy[i],f.xy[i+1]);path.close();
                p.setColor(f.color);p.setFilterBitmap(false);
                if(tex!=null&&f.u+f.w<=tex.getWidth()&&f.v+f.h<=tex.getHeight()){
                    Bitmap tile=Bitmap.createBitmap(tex,f.u,f.v,f.w,f.h);
                    Matrix m=new Matrix();float[] from={0,0,f.w,0,f.w,f.h,0,f.h};
                    if(m.setPolyToPoly(from,0,f.xy,0,4)){c.save();c.clipPath(path);p.setColor(Color.WHITE);c.drawBitmap(tile,m,p);c.restore();}
                }else{c.drawPath(path,p);}
            }
            c.restore(); if(elapsed<1600||Math.abs(target-yaw)>.002f)postInvalidateOnAnimation();
        }
    }
}
