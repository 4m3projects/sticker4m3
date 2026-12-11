package de.game4m3.sticker4m3;

import android.content.Context;
import android.graphics.ImageDecoder;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;

final class Store {
    static final String BASE=Pack.SITE+"stickers/whatsapp/";
    static final int CATALOG_MAX=500000;
    static Map<String,Pack> installed(Context c) {
        Map<String,Pack> found=new LinkedHashMap<>();
        try(InputStream in=c.getAssets().open(Pack.ID+"/catalog.json")) {
            found.put(Pack.ID,new Pack(Pack.ID,Pack.NAME,Pack.BASE_VERSION,null,null,0,
                Pack.readStickers(new JSONArray(string(read(in,16000)))),null));
        } catch(Exception e) { throw new IllegalStateException("Startpaket fehlt",e); }
        File[] dirs=root(c).listFiles();
        if(dirs!=null)for(File d:dirs)if(d.isDirectory()&&!d.getName().startsWith(".")) {
            try(InputStream in=new FileInputStream(new File(d,"pack.json"))) {
                Pack p=Pack.parse(new JSONObject(string(read(in,24000))),d);
                Pack prev=found.get(p.id);
                if(d.getName().equals(p.id+"."+p.version)&&(prev==null||p.version>prev.version))
                    found.put(p.id,p);
            } catch(Exception ignored) {}
        }
        return found;
    }
    static List<Pack> catalog()throws Exception {
        JSONObject o=new JSONObject(string(fetch("app/catalog-v1.json",CATALOG_MAX)));
        if(o.getInt("schema")!=1)throw new IOException("Unbekanntes Katalogformat");
        JSONArray a=o.getJSONArray("packs");
        if(a.length()>10)throw new IOException("Katalog zu groß");
        List<Pack> out=new ArrayList<>(); Set<String> ids=new HashSet<>();
        for(int i=0;i<a.length();i++){
            Pack p=Pack.parse(a.getJSONObject(i),null);
            if(!ids.add(p.id))throw new IOException("Doppelte Paket-ID");
            out.add(p);
        }
        return out;
    }
    static synchronized void download(Context c,Pack p)throws Exception {
        Pack current=installed(c).get(p.id);
        if(current!=null&&current.version>=p.version)return;
        if(current==null&&installed(c).size()>=10)throw new IOException("Es sind bereits zehn Pakete gespeichert.");
        byte[] zip=fetch(p.archive,p.bytes);
        if(zip.length!=p.bytes||!sha(zip).equals(p.hash))throw new IOException("Paketdatei stimmt nicht mit dem Katalog überein");
        File root=root(c);
        if(!root.isDirectory()&&!root.mkdirs())throw new IOException("Speicher nicht verfügbar");
        File temp=Files.createTempDirectory(root.toPath(),".pending-").toFile();
        Set<String> found=new HashSet<>();
        try {
            try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(zip))) {
                ZipEntry e;int entries=0;
                while((e=z.getNextEntry())!=null) {
                    String n=e.getName();
                    if(++entries>p.stickers.size()+3||e.isDirectory()||!found.add(n))throw new IOException("Unerwartete Paketdatei");
                    if(n.equals("title.txt")||n.equals("author.txt")){read(z,2048);continue;}
                    if(!p.has(n))throw new IOException("Unerwarteter Dateiname");
                    boolean cover=Pack.COVER.equals(n);
                    byte[] image=read(z,cover?50000:500000);
                    if(!cover&&(image.length<12||!string(Arrays.copyOfRange(image,0,4)).equals("RIFF")
                            ||!string(Arrays.copyOfRange(image,8,12)).equals("WEBP")))throw new IOException("WebP erwartet");
                    File file=new File(temp,n);
                    write(file,image);
                    ImageDecoder.decodeDrawable(ImageDecoder.createSource(file),(decoder,info,source)->{
                        int size=cover?96:512;
                        if(info.getSize().getWidth()!=size||info.getSize().getHeight()!=size||info.isAnimated()==cover
                            ||!(cover?"image/png":"image/webp").equals(info.getMimeType()))throw new IllegalArgumentException("Unpassendes Bildformat");
                        if(!cover)decoder.setTargetSize(64,64);
                    });
                }
            }
            if(!found.contains(Pack.COVER))throw new IOException("Paketbild fehlt");
            JSONArray list=new JSONArray();
            for(Pack.Sticker s:p.stickers) {
                if(!found.contains(s.file))throw new IOException("Sticker fehlt");
                list.put(new JSONObject().put("file",s.file).put("emoji",s.emoji).put("title",s.title));
            }
            JSONObject meta=new JSONObject().put("id",p.id).put("name",p.name).put("version",p.version)
                .put("archive",p.archive).put("sha256",p.hash).put("bytes",p.bytes).put("stickers",list);
            write(new File(temp,"pack.json"),meta.toString().getBytes(StandardCharsets.UTF_8));
            // Publish only the completely checked folder. Older versions aren't mutated in place.
            Files.move(temp.toPath(),new File(root,p.id+"."+p.version).toPath(),StandardCopyOption.ATOMIC_MOVE);
            File[] old=root.listFiles();
            if(old!=null)for(File d:old)if(d.getName().startsWith(p.id+".")&&!d.getName().equals(p.id+"."+p.version)) {
                // In-flight readers holding an open descriptor can finish.
                File[] files=d.listFiles();if(files!=null)for(File f:files)f.delete();d.delete();
            }
        } finally {
            File[] partial=temp.listFiles();if(partial!=null)for(File f:partial)f.delete();temp.delete();
        }
    }
    static synchronized void remove(Context c, Pack pack)throws IOException {
        if(pack.id.equals(Pack.ID))throw new IOException("Startpaket bleibt erhalten");
        File[] dirs=root(c).listFiles();
        if(dirs==null)return;
        for(File d:dirs)if(d.getName().startsWith(pack.id+".")){
            File hidden=new File(root(c),".removed-"+UUID.randomUUID());
            Files.move(d.toPath(),hidden.toPath(),StandardCopyOption.ATOMIC_MOVE);
            File[] files=hidden.listFiles();if(files!=null)for(File f:files)f.delete();
            hidden.delete();
        }
    }

    private static File root(Context c){return new File(c.getFilesDir(),"packs");}
    private static byte[] fetch(String path,int max)throws IOException {
        HttpsURLConnection cn=(HttpsURLConnection)new URL(BASE+path).openConnection();
        cn.setInstanceFollowRedirects(false);cn.setConnectTimeout(12000);cn.setReadTimeout(20000);
        cn.setUseCaches(false);cn.setRequestProperty("Accept-Encoding","identity");
        try {
            if(cn.getResponseCode()!=200||cn.getContentLengthLong()>max)throw new IOException("Download nicht verfügbar");
            try(InputStream in=cn.getInputStream()){return read(in,max);}
        } finally{ cn.disconnect(); }
    }
    static byte[] read(InputStream in,int max)throws IOException {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] buffer=new byte[8192];int n;
        while((n=in.read(buffer))!=-1) {
            if(n>max-out.size())throw new IOException("Datei zu groß");
            out.write(buffer,0,n);
        }
        return out.toByteArray();
    }
    private static void write(File f,byte[] b)throws IOException {
        try(FileOutputStream s=new FileOutputStream(f)){s.write(b);s.getFD().sync();}
    }
    private static String string(byte[] b){return new String(b,StandardCharsets.UTF_8);}
    private static String sha(byte[] b)throws NoSuchAlgorithmException{
        StringBuilder s=new StringBuilder();for(byte v:MessageDigest.getInstance("SHA-256").digest(b))s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();
    }
}
