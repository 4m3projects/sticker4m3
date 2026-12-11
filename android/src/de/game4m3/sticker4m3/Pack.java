package de.game4m3.sticker4m3;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.os.ParcelFileDescriptor;
import java.io.*;
import java.util.*;
import org.json.*;

final class Pack {
    static final String ID="andy-top-30", NAME="Andy 4M3 · Top 30";
    static final String AUTHORITY="de.game4m3.sticker4m3.stickers";
    static final String PUBLISHER="Sticker4M3";
    static final String SITE="https://4m3projects.github.io/sticker4m3/";
    static final String COVER="cover.png";
    static final int BASE_VERSION=2026121101;
    final String id, name, archive, hash;
    final int version, bytes;
    final List<Sticker> stickers;
    final File folder;
    static final class Sticker {
        final String file, emoji, title;
        Sticker(String f,String e,String t){file=f;emoji=e;title=t;}
    }
    Pack(String i,String n,int v,String a,String h,int b,List<Sticker> s,File f) {
        id=i;name=n;version=v;archive=a;hash=h;bytes=b;stickers=s;folder=f;
    }
    static Pack parse(JSONObject o, File folder)throws JSONException {
        String id=o.getString("id"), name=o.getString("name"), archive=o.getString("archive"),hash=o.getString("sha256");
        int ver=o.getInt("version"), bytes=o.getInt("bytes");
        if(!id.matches("[a-z0-9][a-z0-9-]{0,62}")||name.trim().isEmpty()||name.length()>90||ver<1
            ||!archive.matches("(?:[a-z0-9][a-z0-9-]*/){0,4}[a-z0-9][a-z0-9-]*\\.wastickers")
            ||!hash.matches("[a-f0-9]{64}")||bytes<1||bytes>16000000)throw new JSONException("Ungültige Paketdaten");
        return new Pack(id,name,ver,archive,hash,bytes,readStickers(o.getJSONArray("stickers")),folder);
    }
    static List<Sticker> readStickers(JSONArray items)throws JSONException {
        if(items.length()<3||items.length()>30)throw new JSONException("3 bis 30 Sticker erwartet");
        List<Sticker> result=new ArrayList<>(); Set<String> seen=new HashSet<>();
        for(int i=0;i<items.length();i++) {
            JSONObject item=items.getJSONObject(i);
            String file=item.getString("file"), emoji=item.getString("emoji"), title=item.getString("title");
            if(!file.matches("[a-z0-9][a-z0-9_-]{0,70}\\.webp")||!seen.add(file)
                ||emoji.trim().isEmpty()||emoji.length()>24||emoji.contains(",")||title.trim().isEmpty()||title.length()>100)
                throw new JSONException("Ungültiger Sticker");
            result.add(new Sticker(file,emoji,title));
        }
        return Collections.unmodifiableList(result);
    }
    boolean has(String name) {
        if(COVER.equals(name))return true;
        for(Sticker s:stickers)if(s.file.equals(name))return true;
        return false;
    }
    AssetFileDescriptor open(Context c,String name)throws IOException {
        if(!has(name))throw new FileNotFoundException();
        if(folder==null)return c.getAssets().openFd(id+"/"+name);
        ParcelFileDescriptor fd=ParcelFileDescriptor.open(new File(folder,name),ParcelFileDescriptor.MODE_READ_ONLY);
        return new AssetFileDescriptor(fd,0,fd.getStatSize());
    }
    String whatsappVersion(){return id.equals(ID)&&version==BASE_VERSION?"20261211-1":Integer.toString(version);}
}
