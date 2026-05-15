package com.cczhr.voicetts;

import android.content.Context;

import com.cczhr.TTS;
import com.cczhr.TTSCallback;
import com.cczhr.TTSConstants;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;

public class VoiceTTS extends CordovaPlugin {

    private TTS tts;

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        Context context = cordova.getActivity().getApplicationContext();

        if (tts == null) {
            tts = TTS.getInstance(context);
        }

        switch (action) {
            case "init":
                init(context, args, callbackContext);
                return true;
            case "speak":
                speak(args, callbackContext);
                return true;
            case "stop":
                stop(callbackContext);
                return true;
            case "stopAndSpeak":
                stopAndSpeak(args, callbackContext);
                return true;
            case "isSpeaking":
                isSpeaking(callbackContext);
                return true;
            case "release":
                release(callbackContext);
                return true;
            case "setRate":
                setRate(args, callbackContext);
                return true;
            case "setPitch":
                setPitch(args, callbackContext);
                return true;
            default:
                callbackContext.error("Invalid action: " + action);
                return false;
        }
    }

    private void init(Context context, JSONArray args, CallbackContext callbackContext) {
        try {
            String speaker = TTSConstants.TTS_JIAJIA;
            int rate = 100;
            int pitch = 50;

            if (args.length() > 0 && !args.isNull(0)) {
                speaker = args.getString(0);
            }
            if (args.length() > 1 && !args.isNull(1)) {
                rate = args.getInt(1);
            }
            if (args.length() > 2 && !args.isNull(2)) {
                pitch = args.getInt(2);
            }

            tts.setTTSCallback(new TTSCallback() {
                @Override
                public void onStart() {
                    cordova.getActivity().runOnUiThread(() -> {
                        fireEvent("tts-start", null);
                    });
                }

                @Override
                public void onFinish() {
                    cordova.getActivity().runOnUiThread(() -> {
                        fireEvent("tts-finish", null);
                    });
                }
            });

            speaker = TTSConstants.TTS_XIAOYAN; //必须在这里加上，不然会随机发声人

            tts.init(context, speaker, rate, pitch);
            callbackContext.success("TTS initialized");
        } catch (JSONException e) {
            callbackContext.error("Init error: " + e.getMessage());
        }
    }

    private void speak(JSONArray args, CallbackContext callbackContext) {
        try {
            String text = args.getString(0);
            tts.speakText(text);
            callbackContext.success("Added to queue");
        } catch (JSONException e) {
            callbackContext.error("Speak error: " + e.getMessage());
        }
    }

    private void stop(CallbackContext callbackContext) {
        tts.stop();
        callbackContext.success("Stopped");
    }

    private void stopAndSpeak(JSONArray args, CallbackContext callbackContext) {
        try {
            String text = args.getString(0);
            tts.stopAndSpeakText(text);
            callbackContext.success("Stopped and speaking new text");
        } catch (JSONException e) {
            callbackContext.error("Stop and speak error: " + e.getMessage());
        }
    }

    private void isSpeaking(CallbackContext callbackContext) {
        boolean speaking = tts.isSpeaking();
        callbackContext.success(String.valueOf(speaking));
    }

    private void release(CallbackContext callbackContext) {
        tts.release();
        tts = null;
        callbackContext.success("Released");
    }

    private void setRate(JSONArray args, CallbackContext callbackContext) {
        try {
            int rate = args.getInt(0);
            tts.setRate(rate);
            callbackContext.success("Rate set to " + rate);
        } catch (JSONException e) {
            callbackContext.error("Set rate error: " + e.getMessage());
        }
    }

    private void setPitch(JSONArray args, CallbackContext callbackContext) {
        try {
            int pitch = args.getInt(0);
            tts.setPitch(pitch);
            callbackContext.success("Pitch set to " + pitch);
        } catch (JSONException e) {
            callbackContext.error("Set pitch error: " + e.getMessage());
        }
    }

    private void fireEvent(String eventName, String data) {
        String js = String.format("document.dispatchEvent(new CustomEvent('%s', { detail: %s }));",
                eventName, data != null ? "'" + data + "'" : "null");
        cordova.getActivity().runOnUiThread(() -> {
            webView.loadUrl("javascript:" + js);
        });
    }
}