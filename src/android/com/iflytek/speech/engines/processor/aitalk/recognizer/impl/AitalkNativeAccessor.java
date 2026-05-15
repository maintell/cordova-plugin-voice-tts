package com.iflytek.speech.engines.processor.aitalk.recognizer.impl;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import com.iflytek.speech.engines.processor.aitalk.recognizer.abstracts.AitalkAccessor;
import com.iflytek.speech.engines.processor.aitalk.recognizer.abstracts.AitalkContent;
import com.iflytek.speech.engines.processor.aitalk.recognizer.abstracts.IAitalkListener;
import com.iflytek.speech.engines.processor.aitalk.recognizer.abstracts.Slot;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class AitalkNativeAccessor extends AitalkAccessor {
    private static final String TAG = "AitalkNativeAccessor";
    private static String libPath;
    private IAitalkListener mListener;
    private boolean mNativeLoaded = false;

    static {
        try {
            System.loadLibrary("aitalk5");
            System.loadLibrary("ivw");
            System.loadLibrary("ivp");
            libPath = "";
        } catch (Exception e) {
            Log.e(TAG, "loadLibrary error", e);
        }
    }

    public native int appendData(byte[] bArr, int i);

    public native int endData();

    public native int startTalk(String str);

    public native int stopTalk();

    public native int addLexicon(String str, String[] strArr, int i);

    public native int deleteLexicon(String str, String[] strArr);

    public native int insertLexicon(String str, String[] strArr, int i);

    public native int setDeNoiseEnable(boolean z);

    public native int setGrammarPath(String str);

    public native int setSampleRate(int i);

    public native boolean loadGrammar(String str);

    public native boolean buildGrammar(byte[] bArr);

    public native int updateGrammar(String str);

    public native int SwitchMode(boolean z);

    public native int destroy();

    public native boolean creatAitalkEngine(Context context);

    public boolean creatAitalkEngine(Context context) {
        if (!TextUtils.isEmpty(libPath)) {
            System.load(libPath + "libaitalk5.so");
            System.load(libPath + "libivw.so");
            System.load(libPath + "libivp.so");
        }
        return nativeCreatAitalkEngine(context);
    }

    private native boolean nativeCreatAitalkEngine(Context context);

    public int startTalk(String str, IAitalkListener listener) {
        this.mListener = listener;
        return startTalk(str);
    }

    public void stopTalk() {
        stopTalk();
        this.mListener = null;
    }

    private void onResults(int sentenceId, int confidence, int slots) {
        if (this.mListener != null) {
            List<AitalkContent> contents = new ArrayList();
            AitalkContent content = new AitalkContent(sentenceId, confidence, slots);
            contents.add(content);
            this.mListener.onResults(contents);
        }
    }

    private void onSlot(int slotIndex, String slotName, int slotType, int itemCount, int[] itemIds, String[] itemTexts, LinkedList<String> itemTestsList, int confidence) {
        Log.d(TAG, "onSlot: " + slotName);
    }

    private void onError(int errorCode) {
        if (this.mListener != null) {
            this.mListener.onError(errorCode);
        }
    }
}