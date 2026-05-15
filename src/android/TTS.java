package com.cczhr;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.SystemClock;
import android.speech.tts.SynthesisCallback;

import com.iflytek.business.SpeechConfig;
import com.iflytek.speechcloud.TtsService;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TTS implements SynthesisCallback {
    private ExecutorService executorService;
    private AudioTrack audioTrack;
    private TtsService ttsService;
    @SuppressLint("StaticFieldLeak")
    private static volatile TTS singleton;
    private volatile int rate = 100;
    private volatile int pitch = 50;
    private Context context;
    private volatile boolean loop = true;
    private volatile boolean isSpeaking = false;
    private Queue<String> textQueue;
    private volatile String text = null;
    private volatile boolean isFlush = false;
    private TTSCallback ttsCallback;

    public void setTTSCallback(TTSCallback ttsCallback) {
        this.ttsCallback = ttsCallback;
    }

    public static TTS getInstance(Context context) {
        if (singleton == null) {
            synchronized (TTS.class) {
                if (singleton == null) {
                    singleton = new TTS(context);
                }
            }
        }
        return singleton;
    }

    private TTS(Context context) {
        this.context = context.getApplicationContext();
        if (textQueue == null)
            textQueue = new ConcurrentLinkedQueue<>();
        if (executorService == null)
            executorService = Executors.newFixedThreadPool(2);
        if (audioTrack == null) {
            audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC,
                    16000,
                    AudioFormat.CHANNEL_CONFIGURATION_MONO,AudioFormat.ENCODING_PCM_16BIT,
                    AudioTrack.getMinBufferSize(16000, AudioFormat.CHANNEL_CONFIGURATION_MONO , AudioFormat.ENCODING_PCM_16BIT)*2
                    , AudioTrack.MODE_STREAM);
            if (audioTrack.getState() != AudioTrack.STATE_UNINITIALIZED) {
                try { audioTrack.play(); } catch (Exception e) { e.printStackTrace(); }
            }
        }

        // 在 Java 层默认立刻初始化 TTS Engine，即便前端不调用 init 也能防止空指针
        if (ttsService == null) {
            try {
                ttsService = new TtsService();
                ttsService.onCreate(this.context);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        executorService.execute(() -> {
            while (loop) {
                try {
                    text = textQueue.poll();
                    if (text != null) {
                        TtsService service = ttsService; // 获取局部引用，防止多线程竞争被置空
                        if (service != null) {
                            service.onSynthesizeText(text, rate, pitch, this);
                        }
                    }
                    SystemClock.sleep(50L);
                } catch (Exception e) {
                    // 捕获任务循环中的所有异常，确保崩溃绝不会导致池线程中断，影响 APP
                    e.printStackTrace();
                }
            }
        });
    }

    public void init(Context context, String speaker, int rate, int pitch) {
        setRate(rate);
        setPitch(pitch);
        init(context, speaker);
    }

    public void init(Context context, String speaker) {
        this.context = context.getApplicationContext();
        SpeechConfig.putString(this.context, SpeechConfig.KEY_SPEAKER_SETTING, speaker);
        if (ttsService == null) {
            try {
                ttsService = new TtsService();
                ttsService.onCreate(this.context);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void init(Context context) {
        init(context,TTSConstants.TTS_XIAOYAN);
    }

    public void speakText(String text) {
        textQueue.offer(text);
        if (audioTrack != null && audioTrack.getState() != AudioTrack.STATE_UNINITIALIZED) {
            try {
                audioTrack.play();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public void stop() {
        textQueue.clear();
        if (audioTrack != null && audioTrack.getState() != AudioTrack.STATE_UNINITIALIZED) {
            try {
                audioTrack.pause();
                audioTrack.flush();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public void stopAndSpeakText(String text) {
        if(!isFlush){
            isFlush=true;
            executorService.execute(() -> {
                stop();
                SystemClock.sleep(200);
                speakText(text);
                isFlush=false;
            });
        }
    }

    public void release() {
        loop = false;
        if (audioTrack != null)
            audioTrack.release();
        if (executorService != null)
            executorService.shutdownNow();
        if (ttsService != null)
            ttsService.onDestroy();
        audioTrack = null;
        executorService = null;
        ttsService = null;
        singleton = null;
        context=null;
    }

    public boolean isSpeaking() {
        return !(!isSpeaking&&textQueue.size()==0);
    }

    @Override
    public int getMaxBufferSize() {
        return 0;
    }

    @Override
    public int start(int sampleRateInHz, int audioFormat, int channelCount) {
        isSpeaking=true;
        if (ttsCallback!= null)
            ttsCallback.onStart();
        return 0;
    }

    @Override
    public int audioAvailable(byte[] buffer, int offset, int length) {
        if (audioTrack != null && audioTrack.getState() != AudioTrack.STATE_UNINITIALIZED) {
            try {
                audioTrack.write(buffer, offset, length);
            } catch (Exception e) { e.printStackTrace(); }
        }
        return 0;
    }

    @Override
    public int done() {
        isSpeaking=false;
        if (ttsCallback!= null)
            ttsCallback.onFinish();
        return 0;
    }

    @Override
    public void error() {
    }

    @Override
    public void error(int errorCode) {
    }

    @Override
    public boolean hasStarted() {
        return false;
    }

    @Override
    public boolean hasFinished() {
        return false;
    }

    public int getRate() {
        return rate;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }

    public int getPitch() {
        return pitch;
    }

    public void setPitch(int pitch) {
        this.pitch = pitch;
    }
}