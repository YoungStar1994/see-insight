package com.see.insight;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.ActivityCallback;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import androidx.activity.result.ActivityResult;

@CapacitorPlugin(name = "ChatOverlay")
public class ChatOverlayPlugin extends Plugin {

    @PluginMethod
    public void start(PluginCall call) {
        Log.d("ChatOverlayPlugin", "Start method called");
        Context context = getContext();
        if (!Settings.canDrawOverlays(context)) {
            Log.d("ChatOverlayPlugin", "Overlay permission missing, requesting...");
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + context.getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            call.reject("Permission required. Please grant overlay permission and try again.");
            return;
        }

        Log.d("ChatOverlayPlugin", "Overlay permission granted. Requesting screen capture...");
        MediaProjectionManager projectionManager = (MediaProjectionManager) context.getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        Intent intent = projectionManager.createScreenCaptureIntent();
        startActivityForResult(call, intent, "handleProjectionResult");
    }

    @ActivityCallback
    private void handleProjectionResult(PluginCall call, ActivityResult result) {
        Log.d("ChatOverlayPlugin", "handleProjectionResult called with code: " + result.getResultCode());
        if (call == null) {
            Log.e("ChatOverlayPlugin", "PluginCall is null in callback");
            return;
        }

        if (result.getResultCode() == Activity.RESULT_OK) {
            Log.d("ChatOverlayPlugin", "Screen capture permission granted. Starting service...");
            Intent data = result.getData();
            Context context = getContext();
            Intent serviceIntent = new Intent(context, FloatingService.class);
            serviceIntent.putExtra("RESULT_CODE", result.getResultCode());
            serviceIntent.putExtra("DATA", data);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
            Log.d("ChatOverlayPlugin", "Service start command sent.");
            call.resolve();
        } else {
            Log.e("ChatOverlayPlugin", "Screen capture permission denied");
            call.reject("Screen recording permission denied");
        }
    }

    @PluginMethod
    public void stop(PluginCall call) {
        Context context = getContext();
        Intent serviceIntent = new Intent(context, FloatingService.class);
        context.stopService(serviceIntent);
        call.resolve();
    }
}
