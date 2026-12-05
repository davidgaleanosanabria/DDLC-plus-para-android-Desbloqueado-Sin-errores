package org.renpy.android;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.os.Environment;

import java.io.File;
import java.io.FileWriter;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Reproductor de música del jukebox para Android.
 * Implementa la API que usa desktop-music.rpy y desktop-gallery.rpy
 * vía pyjnius (jnius.autoclass("org.renpy.android.PlaybackService")).
 * Todos los métodos son static porque el código Python los llama así.
 */
public class PlaybackService {

    private static MediaPlayer player = null;
    private static Context appContext = null;
    private static final List<String[]> playlist = new ArrayList<String[]>(); // [mid, nombre, artista, archivo]
    private static int currentIndex = -1;
    private static int loopMode = 0;      // 0 = sin loop, 1 = repetir una, 2 = repetir lista
    private static float volume = 1.0f;
    private static String currentUri = "";

    /** Se llama al abrir la pantalla de música. */
    public static void Init() {
        // Nada que inicializar en particular; el contexto se toma de PythonSDLActivity cuando hace falta.
        getContext();
    }

    /** Detiene la reproducción actual. */
    public static void Stop() {
        if (player != null) {
            try {
                if (player.isPlaying()) player.stop();
            } catch (Exception ignored) {}
            player.release();
            player = null;
        }
        currentUri = "";
    }

    public static void ClearPlaylist() {
        playlist.clear();
    }

    public static void AddPlaylist(String mid, String name, String artist, String assetName) {
        playlist.add(new String[] { mid, name, artist, assetName });
    }

    public static void SetLoop(int mode) {
        loopMode = mode;
        if (player != null) {
            player.setLooping(mode == 1);
        }
    }

    public static void SetVolume(float value) {
        volume = value;
        if (player != null) {
            try {
                player.setVolume(value, value);
            } catch (Exception ignored) {}
        }
    }

    /** Reproduce la pista en la posición index de la playlist. */
    public static void Play(int index) {
        log("Play(" + index + ") playlist=" + playlist.size());
        if (index < 0 || index >= playlist.size()) { log("indice fuera de rango"); return; }
        currentIndex = index;
        String[] track = playlist.get(index);
        log("pista mid=" + track[0] + " archivo=" + track[3]);
        Stop();
        try {
            player = new MediaPlayer();
            player.setVolume(volume, volume);
            player.setLooping(loopMode == 1);

            AssetFileDescriptor afd = openAsset(track[3]);
            if (afd == null) afd = openAsset(track[0]);
            if (afd == null) { log("NO se encontro asset: " + track[3] + " ni " + track[0]); return; }
            log("asset abierto ok, length=" + afd.getLength());

            player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            player.prepare();
            player.start();
            currentUri = track[0];

            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    if (loopMode == 2) {
                        Next();
                    }
                }
            });
        } catch (Exception e) {
            log("ERROR en Play: " + stack(e));
        }
    }

    /** Avanza a la siguiente pista de la playlist (modo lista). */
    private static void Next() {
        if (playlist.isEmpty()) return;
        int next = (currentIndex + 1) % playlist.size();
        Play(next);
    }

    public static boolean IsPlaying() {
        try {
            return player != null && player.isPlaying();
        } catch (Exception e) {
            return false;
        }
    }

    /** Identificador de la pista que suena (mid o ruta). */
    public static String CurrentlyPlaying() {
        return currentUri == null ? "" : currentUri;
    }

    /** Posición actual en segundos (float), o 0 si no hay nada. */
    public static float SeekPosition() {
        try {
            if (player != null) return player.getCurrentPosition() / 1000.0f;
        } catch (Exception ignored) {}
        return 0.0f;
    }

    /** Descarga una imagen de la galería a la carpeta de Imágenes del teléfono. */
    public static void DownloadPhoto(String assetPath, String imageName, String description) {
        try {
            Context ctx = getContext();
            if (ctx == null) return;
            AssetFileDescriptor afd = openAsset(assetPath);
            if (afd == null) return;

            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            File outDir = new File(dir, "DDLC Plus");
            outDir.mkdirs();
            String name = imageName == null || imageName.isEmpty() ? "imagen.png" : imageName;
            File outFile = new File(outDir, name);

            InputStream in = afd.createInputStream();
            OutputStream out = new FileOutputStream(outFile);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            out.close();
            afd.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---- utilidades internas ----

    /** Escribe en Android/data/<paquete>/files/playback_log.txt (legible sin adb). */
    private static void log(String msg) {
        try {
            Context ctx = getContext();
            if (ctx == null) return;
            File dir = ctx.getExternalFilesDir(null);
            if (dir == null) return;
            File f = new File(dir, "playback_log.txt");
            FileWriter w = new FileWriter(f, true);
            w.write(new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US)
                    .format(new java.util.Date()) + " " + msg + "\n");
            w.close();
        } catch (Exception ignored) {}
    }

    private static String stack(Exception e) {
        java.io.StringWriter sw = new java.io.StringWriter();
        e.printStackTrace(new java.io.PrintWriter(sw));
        return sw.toString();
    }

    private static Context getContext() {
        if (appContext == null) {
            try {
                appContext = org.libsdl.app.SDLActivity.getContext().getApplicationContext();
            } catch (Exception ignored) {}
        }
        return appContext;
    }

    /**
     * Abre un asset empaquetado con el juego. Ren'Py suele guardar las rutas
     * relativas a "game/", así que probamos ambas.
     */
    private static AssetFileDescriptor openAsset(String path) {
        Context ctx = getContext();
        if (ctx == null) { log("contexto nulo"); return null; }
        if (path == null || path.isEmpty()) return null;
        String[] candidates = { path, "game/" + path };
        for (String c : candidates) {
            try {
                return ctx.getAssets().openFd(c);
            } catch (Exception e) {
                log("openFd fallo para " + c + ": " + e.getMessage());
            }
        }
        return null;
    }
}
