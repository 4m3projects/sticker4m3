package de.game4m3.sticker4m3;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class MainActivity extends Activity {
    private static final int ADD_PACK=4;
    private static final int BG=0xff111c27, CARD=0xff1a2b3a, TEXT=0xfffff6e8, MUTED=0xffbfd1dc, TEAL=0xff9de4d5, BLUE=0xff345b6b;
    private Pack active;
    private LinearLayout packages;
    private Button refresh;
    private boolean busy;
    private List<Pack> remote=new ArrayList<>();
    private AnimatedImageDrawable playing;
    private ImageView image;
    private TextView imageTitle,status;
    private Button previewButton;
    private int selected=20;  // Andy winkt
    private boolean previewRequested;
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}

    private GradientDrawable box(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    private TextView text(String value, int sp, int color, boolean bold) {
        TextView t=new TextView(this);t.setText(value);t.setTextSize(sp);t.setTextColor(color);
        if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);
        return t;
    }
    private void add(LinearLayout view,android.view.View child,int top) {
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin=dp(top);view.addView(child,lp);
    }
    private Button button(String label, boolean primary) {
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(primary?17:14);
        b.setMinHeight(dp(48));b.setTextColor(primary?Color.BLACK:TEXT);
        b.setBackgroundTintList(ColorStateList.valueOf(primary?TEAL:BLUE));
        return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        active=Store.installed(this).get(Pack.ID);
        if(state!=null){
            Pack remembered=Store.installed(this).get(state.getString("pack",Pack.ID));
            if(remembered!=null)active=remembered;
            selected=Math.max(0,Math.min(active.stickers.size()-1,state.getInt("selected",20)));
        }
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView root=new ScrollView(this);root.setFillViewport(true);root.setBackgroundColor(BG);root.setClipToPadding(false);
        root.setOnApplyWindowInsetsListener((v,insets)->{
            if(Build.VERSION.SDK_INT>=30) {
                android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setPadding(dp(20),dp(18),dp(20),dp(24));
        root.addView(page,new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        add(page,text("Sticker4M3",32,TEXT,true),0);
        add(page,text("Animierte Sticker für WhatsApp",16,MUTED,false),5);
        refresh=button("Nach neuen Paketen suchen",true);
        add(page,refresh,12);
        refresh.setOnClickListener(v->work(null));
        status=text("Andy Top 30 ist auch ohne Internet verfügbar.",14,MUTED,false);
        status.setTextIsSelectable(true);status.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(page,status,6);
        packages=new LinearLayout(this);packages.setOrientation(LinearLayout.VERTICAL);add(page,packages,8);
        renderPacks();

        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(box(CARD,20));card.setPadding(dp(14),dp(12),dp(14),dp(14));add(page,card,18);
        LinearLayout preview=new LinearLayout(this);preview.setOrientation(LinearLayout.VERTICAL);preview.setGravity(Gravity.CENTER_HORIZONTAL);
        add(card,preview,0);
        image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        preview.addView(image,new LinearLayout.LayoutParams(dp(140),dp(140)));
        imageTitle=text("",16,TEXT,true);imageTitle.setGravity(Gravity.CENTER);add(preview,imageTitle,2);
        previewButton=button("Vorschau abspielen",false);add(card,previewButton,6);
        previewButton.setOnClickListener(v->showPreview(!previewRequested));
        Button motifs=button("Motiv für Vorschau auswählen",false);add(card,motifs,4);
        motifs.setOnClickListener(v->{
            String[] options=new String[active.stickers.size()];
            for(int i=0;i<options.length;i++)options[i]=active.stickers.get(i).emoji+"  "+active.stickers.get(i).title;
            new AlertDialog.Builder(this).setTitle(active.name)
                .setSingleChoiceItems(options,selected,(dialog,index)->{
                    selected=index;showPreview(false);dialog.dismiss();
                }).setNegativeButton("Schließen",null).show();
        });
        add(page,text("Keine Werbung, kein Konto. Die App verbindet sich nur auf deinen Wunsch mit der Sticker4M3-Seite. Bereits geladene Pakete bleiben offline verfügbar.",13,MUTED,false),16);
        setContentView(root);root.requestApplyInsets();showPreview(false);
    }

    private void renderPacks() {
        packages.removeAllViews();
        java.util.Map<String,Pack> local=Store.installed(this);
        for(Pack p:local.values()){
            LinearLayout row=packCard(p,"Auf diesem Handy");
            Button addPack=button("Zu WhatsApp hinzufügen",false);add(row,addPack,4);
            addPack.setOnClickListener(v->chooseWhatsApp(p));
            Button preview=button("Motive ansehen",false);add(row,preview,2);
            preview.setOnClickListener(v->{ active=p;selected=0;showPreview(false);
                image.requestFocus();image.requestRectangleOnScreen(new android.graphics.Rect(0,0,image.getWidth(),image.getHeight()),false); });
            if(!p.id.equals(Pack.ID)){
                Button remove=button("Aus Sticker4M3 entfernen",false);add(row,remove,2);
                remove.setEnabled(!busy);
                remove.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Paket entfernen?")
                    .setMessage("Das Paket wird von diesem Handy gelöscht. Falls nötig, entferne es auch in WhatsApp.")
                    .setNegativeButton("Abbrechen",null).setPositiveButton("Entfernen",(dialog,index)->{
                        try {
                            Store.remove(this,p);
                            active=Store.installed(this).get(Pack.ID);selected=20;showPreview(false);
                            renderPacks();status.setText("Paket aus Sticker4M3 entfernt.");
                        } catch(IOException e){ status.setText("Paket konnte nicht entfernt werden."); }
                    }).show());
            }
        }
        for(Pack p:remote){
            Pack have=local.get(p.id);
            if(have!=null&&have.version>=p.version)continue;
            LinearLayout row=packCard(p,have==null?"Neu im Katalog":"Neue Paketversion verfügbar");
            Button download=button(have==null?"Paket herunterladen":"Paket aktualisieren",false);
            add(row,download,4);download.setEnabled(!busy);
            download.setOnClickListener(v->{
                if(have==null&&local.size()>=10)status.setText("Du kannst bis zu zehn Pakete speichern. Entferne zuerst ein anderes Paket.");
                else work(p);
            });
        }
    }

    private LinearLayout packCard(Pack p,String label) {
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.VERTICAL);
        row.setBackground(box(CARD,16));row.setPadding(dp(13),dp(10),dp(13),dp(10));add(packages,row,8);
        add(row,text(p.name,19,TEXT,true),0);
        add(row,text(label+" · "+p.stickers.size()+" Sticker",14,MUTED,false),2);
        return row;
    }

    private void work(Pack requested){
        if(busy)return;
        busy=true;refresh.setEnabled(false);renderPacks();
        status.setText(requested==null?"Suche nach neuen Paketen …":"Paket wird heruntergeladen und geprüft …");
        new Thread(()->{
            List<Pack> result=null;Exception failure=null;
            try {
                if(requested==null) result=Store.catalog();
                else Store.download(getApplicationContext(),requested);
            } catch(Exception e){failure=e;}
            final List<Pack> fetched=result;final boolean ok=failure==null;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                busy=false;refresh.setEnabled(true);
                if(ok&&requested==null){
                    remote=fetched;
                    java.util.Map<String,Pack> local=Store.installed(this);
                    long count=remote.stream().filter(p->!local.containsKey(p.id)||local.get(p.id).version<p.version).count();
                    status.setText(count==0?"Alle angebotenen Pakete sind aktuell.":count==1?"Ein neues oder aktualisiertes Paket verfügbar.":count+" neue oder aktualisierte Pakete verfügbar.");
                } else if(ok) {
                    active=Store.installed(this).get(requested.id);selected=0;showPreview(false);
                    status.setText("Paket gespeichert. Jetzt kannst du es zu WhatsApp hinzufügen.");
                } else {
                    status.setText(requested==null?"Katalog gerade nicht erreichbar. Deine gespeicherten Pakete bleiben verfügbar.":"Download fehlgeschlagen oder Paket ungültig. Bitte versuche es erneut.");
                }
                renderPacks();
            });
        },"sticker4m3-catalog").start();
    }

    private void showPreview(boolean animate) {
        if(playing!=null){playing.stop();playing=null;}
        Pack.Sticker s=active.stickers.get(selected);
        imageTitle.setText(s.emoji+"  "+s.title);
        previewRequested=animate;
        try {
            ImageDecoder.Source source=active.folder==null?ImageDecoder.createSource(getAssets(),active.id+"/"+s.file):ImageDecoder.createSource(new java.io.File(active.folder,s.file));
            Drawable d=ImageDecoder.decodeDrawable(source,(dec,info,src)->dec.setTargetSize(256,256));
            image.setImageDrawable(d);
            if(d instanceof AnimatedImageDrawable) {
                playing=(AnimatedImageDrawable)d;
                if(animate){playing.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);playing.start();}
            }
            previewButton.setText(animate?"Vorschau stoppen":"Vorschau abspielen");
        } catch(IOException e) {
            previewRequested=false;image.setImageResource(de.game4m3.sticker4m3.R.drawable.sticker_icon);
            previewButton.setText("Vorschau nicht verfügbar");
        }
    }

    @Override protected void onPause() {
        super.onPause();
        if(playing!=null&&playing.isRunning())showPreview(false);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("selected",selected);out.putString("pack",active.id);super.onSaveInstanceState(out);
    }

    private Intent addIntent(Pack pack,String target) {
        return new Intent("com.whatsapp.intent.action.ENABLE_STICKER_PACK")
            .setPackage(target)
            .putExtra("sticker_pack_id",pack.id)
            .putExtra("sticker_pack_authority",Pack.AUTHORITY)
            .putExtra("sticker_pack_name",pack.name);
    }

    private void chooseWhatsApp(Pack pack) {
        List<String> names=new ArrayList<>(2),packages=new ArrayList<>(2);
        for(String p:new String[]{"com.whatsapp","com.whatsapp.w4b"}) {
            if(addIntent(pack,p).resolveActivity(getPackageManager())!=null) {
                packages.add(p);names.add(p.endsWith("w4b")?"WhatsApp Business":"WhatsApp");
            }
        }
        if(packages.isEmpty()) {
            status.setText("WhatsApp wurde nicht gefunden oder unterstützt den Paketimport in dieser Version nicht. Prüfe, ob WhatsApp aktuell ist.");
        } else if(packages.size()==1) {
            startImport(pack,packages.get(0));
        } else {
            new AlertDialog.Builder(this).setTitle("In welche App?")
                .setItems(names.toArray(new String[0]),(d,n)->startImport(pack,packages.get(n)))
                .setNegativeButton("Abbrechen",null).show();
        }
    }

    private void startImport(Pack pack,String target) {
        try {
            status.setText("Paket in WhatsApp bestätigen.");
            startActivityForResult(addIntent(pack,target),ADD_PACK);
        } catch(ActivityNotFoundException|SecurityException e) {
            status.setText("WhatsApp konnte den Import nicht öffnen. Prüfe bitte die installierte Version.");
        }
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=ADD_PACK)return;
        if(resultCode==RESULT_OK) {
            status.setText("WhatsApp hat das Hinzufügen bestätigt. Du findest das Paket jetzt bei deinen Stickern.");
        } else {
            String error=data==null?null:data.getStringExtra("validation_error");
            if(error==null||error.trim().isEmpty())status.setText("Nicht hinzugefügt. Du kannst es erneut versuchen.");
            else status.setText("WhatsApp meldet: "+error.substring(0,Math.min(350,error.length())));
        }
    }
}
