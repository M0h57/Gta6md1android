package com.othman.gta6mods;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private EditText ipBox;
    private TextView status;
    private LinearLayout content;
    private Ps5Rpc rpc;
    private int pid;
    private JSONObject pack;
    private JSONArray mods;
    private boolean verified = false;
    private final int BG = Color.rgb(14,17,24), PANEL=Color.rgb(25,31,43), ACCENT=Color.rgb(99,180,255);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        try {
            byte[] raw = readAsset("gta6_ppsa38500_0100.json");
            pack = new JSONObject(new String(raw, "UTF-8")); mods = pack.getJSONArray("mods");
        } catch(Exception e) { toast("Could not load game definitions: "+e.getMessage()); }
        buildUi();
    }
    private byte[] readAsset(String n) throws Exception {
        InputStream in=getAssets().open(n); ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] b=new byte[8192]; int r; while((r=in.read(b))!=-1) out.write(b,0,r); in.close(); return out.toByteArray();
    }
    private void buildUi() {
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(BG);
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(18),dp(22),dp(18),dp(28));
        scroll.addView(content); setContentView(scroll);
        TextView title=label("GTA VI LIVE MODS",25,true); content.addView(title);
        TextView sub=label("Android controller · Story Mode only",13,false); sub.setTextColor(0xff9ba8bb); content.addView(sub);
        LinearLayout connect=card(); content.addView(connect);
        ipBox=new EditText(this); ipBox.setSingleLine(true); ipBox.setHint("PS5 IP address (e.g. 192.168.1.105)");
        ipBox.setTextColor(Color.WHITE); ipBox.setHintTextColor(0xff8b96a8); ipBox.setInputType( android.text.InputType.TYPE_CLASS_TEXT);
        connect.addView(ipBox,new LinearLayout.LayoutParams(-1,dp(52)));
        Button btn=button("CONNECT"); connect.addView(btn,new LinearLayout.LayoutParams(-1,dp(48)));
        btn.setOnClickListener(v->connect());
        status=label("Disconnected · Enter your PS5 IP",13,false); status.setTextColor(0xffb2bdcc); content.addView(status);
        TextView warning=label("Supported game: PPSA38500 v01.002.001. Connect requires ps5debug on TCP 744. The app verifies the game build before enabling memory writes.",12,false);
        warning.setTextColor(0xffffc66d); warning.setPadding(0,dp(8),0,dp(14)); content.addView(warning);
        addSection("AVAILABLE IN THIS ANDROID BUILD");
        if(mods!=null) for(int i=0;i<mods.length();i++) {
            JSONObject m=mods.optJSONObject(i); if(m==null) continue;
            String type=m.optString("type");
            if(type.equals("checkbox") || type.equals("list")) {
                // The frame-rate overlay relies on executable injection/native hooks and is deliberately excluded.
                if(m.has("requires") || m.optString("id").equals("gta6_fps_counter")) { addUnsupportedMod(m); continue; }
                addSupportedMod(m);
            } else {
                addUnsupportedMod(m);
            }
        }
        addSection("NOTES");
        TextView note=label("This is an initial Android port. It currently implements verified ps5debug connection, process discovery, exact build verification, and generic checkbox/list memory patches. Native-call mods, inventory breakpoint mods, FPS overlay injection and the 120 Hz video-output hook are not yet ported. Changes are volatile and reset when GTA VI restarts. Save often.",12,false);
        note.setTextColor(0xff9ba8bb); content.addView(note);
    }
    private void addSection(String s){ TextView t=label(s,12,true); t.setTextColor(ACCENT); t.setPadding(0,dp(22),0,dp(8)); content.addView(t); }
    private void addSupportedMod(JSONObject m) {
        LinearLayout c=card(); content.addView(c);
        String name=m.optString("name","Mod"); String desc=m.optString("description","");
        c.addView(label(name,17,true));
        if(!desc.isEmpty()){TextView d=label(desc,12,false); d.setTextColor(0xff9ba8bb); c.addView(d);}
        String type=m.optString("type");
        if(type.equals("checkbox")) {
            Button b=button("READ / TOGGLE"); c.addView(b);
            b.setOnClickListener(v->runMod(m,-1,b));
        } else {
            JSONArray opts=m.optJSONArray("options");
            if(opts!=null) for(int i=0;i<opts.length();i++) {
                final int idx=i; JSONObject o=opts.optJSONObject(i); if(o==null) continue;
                Button b=button(o.optString("name","Apply")); c.addView(b);
                b.setOnClickListener(v->runMod(m,idx,b));
            }
        }
    }
    private void addUnsupportedMod(JSONObject m) {
        LinearLayout c=card(); content.addView(c);
        c.addView(label(m.optString("name","Advanced mod"),16,true));
        TextView t=label("Not yet implemented in this Android port · "+m.optString("type"),12,false);
        t.setTextColor(0xff8792a4); c.addView(t);
    }
    private void connect() {
        String ip=ipBox.getText().toString().trim();
        if(ip.isEmpty()){status.setText("Enter PS5 IP address");return;}
        status.setText("Connecting to "+ip+":744 …");
        io.execute(()->{
            try {
                if(rpc!=null) rpc.close();
                rpc=new Ps5Rpc(ip,744); String ver=rpc.version();
                pid=rpc.findPid(pack.optString("process","eboot.bin"));
                if(pid==0) throw new IOException("Connected to ps5debug "+ver+", but eboot.bin was not found. Start GTA VI first.");
                verifyGame();
                main.post(()->{
                    if(verified) status.setText("CONNECTED · ps5debug "+ver+" · GTA VI build verified · PID "+pid);
                    else status.setText("CONNECTED · Wrong game build. All writes blocked.");
                    status.setTextColor(verified?0xff70dc9b:0xffff7777);
                });
            } catch(Exception e) {
                if(rpc!=null) rpc.close();
                main.post(()->{status.setText("Connection failed: "+e.getMessage());status.setTextColor(0xffff7777);});
            }
        });
    }
    private void verifyGame() throws Exception {
        verified=true; JSONArray va=pack.getJSONArray("verify");
        for(int i=0;i<va.length();i++){
            JSONObject v=va.getJSONObject(i);
            byte[] expected=hex(v.getString("bytes"));
            byte[] actual=rpc.read(pid,0x400000L+parseHex(v.getString("offset")),expected.length);
            if(!Arrays.equals(expected,actual)){verified=false;break;}
        }
    }
    private void runMod(JSONObject mod,int opt,Button button) {
        if(rpc==null || !rpc.connected()){toast("Connect to PS5 first");return;}
        if(!verified){toast("Game version verification failed. Writes are blocked.");return;}
        button.setEnabled(false);
        io.execute(()->{
            try {
                JSONArray mem;
                if(opt<0) mem=mod.getJSONArray("memory");
                else mem=mod.getJSONArray("options").getJSONObject(opt).getJSONArray("memory");
                boolean checkbox=opt<0;
                boolean allOn=true;
                if(checkbox) {
                    for(int i=0;i<mem.length();i++){
                        JSONObject e=mem.getJSONObject(i); if(e.optBoolean("init",false)) continue;
                        byte[] on=hex(e.getString("on"));
                        byte[] cur=rpc.read(pid,0x400000L+parseHex(e.getString("offset")),on.length);
                        if(!Arrays.equals(cur,on)) allOn=false;
                    }
                }
                int writes=0;
                for(int i=0;i<mem.length();i++){
                    JSONObject e=mem.getJSONObject(i);
                    if(e.optBoolean("init",false)) continue;
                    String key=(checkbox && allOn)?"off":"on";
                    if(!e.has(key)) throw new IOException("This patch has no safe '"+key+"' byte sequence.");
                    byte[] bytes=hex(e.getString(key));
                    long addr=0x400000L+parseHex(e.getString("offset"));
                    rpc.writeVerified(pid,addr,bytes); writes++;
                }
                final String msg=checkbox?(allOn?"Disabled ":"Enabled ")+mod.optString("name"):"Applied "+mod.optString("name")+" · "+mod.getJSONArray("options").getJSONObject(opt).optString("name");
                main.post(()->{toast(msg+" ("+writes+" writes verified)");button.setEnabled(true);});
            } catch(Exception e) { main.post(()->{toast("Mod failed: "+e.getMessage());button.setEnabled(true);}); }
        });
    }
    private LinearLayout card(){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(dp(14),dp(13),dp(14),dp(13));
        l.setBackgroundColor(PANEL); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(10); l.setLayoutParams(p); return l;
    }
    private TextView label(String s,int size,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setPadding(0,dp(3),0,dp(5)); return t;}
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextSize(12); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff27649a)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(46)); p.topMargin=dp(6); b.setLayoutParams(p); return b;}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private long parseHex(String s){return Long.parseUnsignedLong(s.replace("0x","").replace("0X",""),16);}
    private byte[] hex(String s)throws Exception{
        String x=s.replaceAll("[\\s-]",""); if(x.length()%2!=0)throw new Exception("Invalid hex definition");
        byte[] b=new byte[x.length()/2]; for(int i=0;i<b.length;i++) b[i]=(byte)Integer.parseInt(x.substring(i*2,i*2+2),16); return b;
    }
    @Override protected void onDestroy(){super.onDestroy();io.shutdownNow();if(rpc!=null)rpc.close();}

    private static class Ps5Rpc {
        static final int MAGIC=0xFFAABBCC, SUCCESS=0x80000000;
        static final int VERSION=0xBD000001, PROC_LIST=0xBDAA0001, PROC_READ=0xBDAA0002, PROC_WRITE=0xBDAA0003;
        Socket socket; DataInputStream in; OutputStream out;
        Ps5Rpc(String ip,int port)throws Exception{
            socket=new Socket(); socket.connect(new InetSocketAddress(ip,port),5000); socket.setSoTimeout(15000); socket.setTcpNoDelay(true);
            in=new DataInputStream(new BufferedInputStream(socket.getInputStream())); out=new BufferedOutputStream(socket.getOutputStream());
        }
        boolean connected(){return socket!=null && socket.isConnected() && !socket.isClosed();}
        void close(){try{if(socket!=null)socket.close();}catch(Exception ignored){}}
        void sendCmd(int cmd,byte[] data)throws Exception{
            ByteBuffer h=ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
            h.putInt(MAGIC).putInt(cmd).putInt(data==null?0:data.length); out.write(h.array()); if(data!=null)out.write(data); out.flush();
        }
        int status()throws Exception{return readIntLE();}
        int readIntLE()throws Exception{byte[] b=new byte[4];in.readFully(b);return ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).getInt();}
        byte[] le(int n){return ByteBuffer.allocate(n).order(ByteOrder.LITTLE_ENDIAN).array();}
        String version()throws Exception{
            sendCmd(VERSION,null); int n=readIntLE(); if(n<=0||n>=256)throw new IOException("Bad ps5debug version response");
            byte[] b=new byte[n]; in.readFully(b); return new String(b,"UTF-8");
        }
        int findPid(String name)throws Exception{
            sendCmd(PROC_LIST,null); if(status()!=SUCCESS)throw new IOException("Process list request rejected");
            int count=readIntLE(); if(count<0||count>10000)throw new IOException("Invalid process list");
            int found=0;
            for(int i=0;i<count;i++){byte[] b=new byte[36];in.readFully(b);String nm=new String(b,0,32,"UTF-8").replace("\u0000","").trim();int p=ByteBuffer.wrap(b,32,4).order(ByteOrder.LITTLE_ENDIAN).getInt();if(found==0&&nm.equals(name))found=p;}
            return found;
        }
        byte[] read(int pid,long addr,int len)throws Exception{
            ByteArrayOutputStream result=new ByteArrayOutputStream(); long at=addr; int remain=len;
            while(remain>0){int n=Math.min(remain,0x4000);ByteBuffer q=ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);q.putInt(pid).putLong(at).putInt(n);
                sendCmd(PROC_READ,q.array());if(status()!=SUCCESS)throw new IOException("Memory read rejected at 0x"+Long.toHexString(at));
                byte[] b=new byte[n];in.readFully(b);result.write(b);at+=n;remain-=n;}
            return result.toByteArray();
        }
        void writeVerified(int pid,long addr,byte[] bytes)throws Exception{
            int pos=0;while(pos<bytes.length){int n=Math.min(bytes.length-pos,0x100);
                ByteBuffer q=ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);q.putInt(pid).putLong(addr+pos).putInt(n);
                sendCmd(PROC_WRITE,q.array());if(status()!=SUCCESS)throw new IOException("Memory write request rejected");
                out.write(bytes,pos,n);out.flush();if(status()!=SUCCESS)throw new IOException("Memory write failed");
                pos+=n;
            }
            byte[] check=read(pid,addr,bytes.length);if(!Arrays.equals(check,bytes))throw new IOException("Read-back verification failed at 0x"+Long.toHexString(addr));
        }
    }
}
