package com.libertyrecomp;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import org.libsdl.app.SDLActivity;

public class LibertySDLActivity extends SDLActivity {
    static final String EXTRA_GAME_DIR = "game_dir";
    private static final String TAG = "LibertyRecomp";

    private String gameDir;
    private int performancePreset;

    private static native void nativeSetActivity(Activity activity, int apiLevel);
    private static native void nativeSetPaths(String internalPath, String obbPath);
    private static native void nativeSetGameRoot(String gameRoot);
    private static native void nativeSetContext(Context context);
    private static native void nativeSetPerformancePreset(int preset);

    @Override
    protected String[] getLibraries() {
        return new String[] { "LibertyRecomp" };
    }

    @Override
    protected String getMainFunction() {
        return "SDL_main";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        gameDir = getIntent().getStringExtra(EXTRA_GAME_DIR);
        performancePreset = getIntent().getIntExtra("performance_preset", 0);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void loadLibraries() {
        super.loadLibraries();
        try {
            nativeSetPerformancePreset(performancePreset);
            nativeSetActivity(this, Build.VERSION.SDK_INT);
            String internal = getFilesDir() != null ? getFilesDir().getAbsolutePath() : "";
            String obb = getObbDir() != null ? getObbDir().getAbsolutePath() : "";
            nativeSetPaths(internal, obb);
            nativeSetContext(this);
            if (gameDir != null && !gameDir.isEmpty()) {
                nativeSetGameRoot(gameDir);
            }
            Log.i(TAG, "Native context wired: game_dir=" + gameDir
                + ", internal=" + internal + ", obb=" + obb);
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "Native path setters unavailable: " + e.getMessage());
        } catch (Throwable t) {
            Log.e(TAG, "Native path setup failed", t);
        }
    }
}
