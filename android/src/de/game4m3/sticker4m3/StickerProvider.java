package de.game4m3.sticker4m3;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/** Read-only implementation of the documented WhatsApp sticker ContentProvider contract. */
public final class StickerProvider extends ContentProvider {
    private static final String[] PACK_COLUMNS={
        "sticker_pack_identifier","sticker_pack_name","sticker_pack_publisher","sticker_pack_icon",
        "android_play_store_link","ios_app_download_link","sticker_pack_publisher_email",
        "sticker_pack_publisher_website","sticker_pack_privacy_policy_website",
        "sticker_pack_license_agreement_website","image_data_version",
        "whatsapp_will_not_cache_stickers","animated_sticker_pack"
    };
    private static final String[] STICKER_COLUMNS={
        "sticker_file_name","sticker_emoji","sticker_accessibility_text","sticker_sound_file_name"
    };

    @Override public boolean onCreate() {
        return true;
    }

    private List<String> segments(Uri uri) {
        if(!Pack.AUTHORITY.equals(uri.getAuthority())) throw new IllegalArgumentException("Unknown authority");
        return uri.getPathSegments();
    }

    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort) {
        List<String> p=segments(uri);
        java.util.Map<String,Pack> packs=Store.installed(getContext());
        if((p.size()==1||p.size()==2)&&"metadata".equals(p.get(0))) {
            MatrixCursor c=new MatrixCursor(PACK_COLUMNS);
            for(Pack pack:packs.values()) if(p.size()==1||pack.id.equals(p.get(1))) c.addRow(new Object[] {
                pack.id,pack.name,Pack.PUBLISHER,Pack.COVER,"","","",Pack.SITE,
                Pack.SITE+"stickers/whatsapp/#android-datenschutz","",pack.whatsappVersion(),0,1
            });
            return c;
        }
        if(p.size()==2 && "stickers".equals(p.get(0))) {
            MatrixCursor c=new MatrixCursor(STICKER_COLUMNS);
            Pack pack=packs.get(p.get(1));
            if(pack!=null)for(Pack.Sticker s:pack.stickers)c.addRow(new Object[]{s.file,s.emoji,s.title,""});
            return c;
        }
        throw new IllegalArgumentException("Unknown query");
    }

    private Pack assetPack(List<String> p) {
        if(p.size()!=3||!"stickers_asset".equals(p.get(0)))return null;
        Pack pack=Store.installed(getContext()).get(p.get(1));
        return pack!=null&&pack.has(p.get(2))?pack:null;
    }

    @Override public AssetFileDescriptor openAssetFile(Uri uri,String mode) throws FileNotFoundException {
        List<String> p=segments(uri);Pack pack=assetPack(p);
        if(!"r".equals(mode)||pack==null)throw new FileNotFoundException();
        try { return pack.open(getContext(),p.get(2)); }
        catch(IOException e) { throw new FileNotFoundException("Stickerdatei nicht gefunden"); }
    }

    @Override public String getType(Uri uri) {
        List<String> p=segments(uri);
        if(p.size()==1 && "metadata".equals(p.get(0)))
            return "vnd.android.cursor.dir/vnd."+Pack.AUTHORITY+".metadata";
        if(p.size()==2 && "metadata".equals(p.get(0)))
            return "vnd.android.cursor.item/vnd."+Pack.AUTHORITY+".metadata";
        if(p.size()==2 && "stickers".equals(p.get(0)))
            return "vnd.android.cursor.dir/vnd."+Pack.AUTHORITY+".stickers";
        if(assetPack(p)!=null)return p.get(2).equals(Pack.COVER)?"image/png":"image/webp";
        throw new IllegalArgumentException("Unknown sticker URI");
    }

    @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
    @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
