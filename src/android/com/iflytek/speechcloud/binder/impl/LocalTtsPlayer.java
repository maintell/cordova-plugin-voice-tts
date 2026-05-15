package com.iflytek.speechcloud.binder.impl;

import android.content.Context;
import android.content.Intent;

import com.iflytek.speechcloud.tts.impl.AisoundEngine;

import java.util.ArrayList;

public class LocalTtsPlayer {
    private static final int MSG_TTS = 0;
    public static final String STANDERD_VOICE_NAME = "standard_voice_name";
    private static final String TAG = "LocalTtsPlayer";
    private static final int ivTTS_PARAM_MAX = 32767;
    private static final int ivTTS_PARAM_MIN = -32768;
    private static LocalTtsPlayer mInstance = null;
    public AisoundEngine mAisound;
    public boolean mAudioFocus = true;

    public Context mContext = null;
    public ArrayList<byte[]> mDatas = null;

    public String mParams = null;
    public int mPitch = 0;
    public boolean mPlayStarted = false;


    private Intent mResPathOrName = null;
    private String mRole_cn = "";
    public int mSpeed = 0;


    public int mUnicodeIndex = 0;
    public int mUnicodeLength = 0;
    private boolean mVoiceChanged = false;
    private String mVoiceName = "";
    public int mVolume = 0;

    public enum ResMode {
        STANDARD,
        YUDIAN
    }
}