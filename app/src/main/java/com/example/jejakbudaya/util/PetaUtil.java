package com.example.jejakbudaya.util;

import android.content.Context;
import android.preference.PreferenceManager;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.MapTileIndex;

/** Pengaturan peta yang dipakai bersama oleh PetaFragment dan RuteFragment. */
public class PetaUtil {

    // GANTI dengan emailmu sendiri
    public static final String USER_AGENT = "JejakBudaya-UAS/1.0 (emailmu@gmail.com)";

    // Panggil di onCreateView, SEBELUM layout di-inflate
    public static void konfigurasi(Context context) {
        Context ctx = context.getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue(USER_AGENT);
    }

    // Esri World Street Map. Urutan alamat tile-nya {z}/{y}/{x}.
    public static OnlineTileSourceBase sumberTile() {
        return new OnlineTileSourceBase("EsriWorldStreet", 0, 19, 256, "",
                new String[]{"https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"}) {
            @Override
            public String getTileURLString(long pMapTileIndex) {
                return getBaseUrl()
                        + MapTileIndex.getZoom(pMapTileIndex) + "/"
                        + MapTileIndex.getY(pMapTileIndex) + "/"
                        + MapTileIndex.getX(pMapTileIndex);
            }
        };
    }
}
