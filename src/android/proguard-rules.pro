# 保持科大讯飞相关的类和 JNI 方法不被混淆
-keep class com.iflytek.** { *; }
-keep class com.iflytek.aisound.** { *; }
-keep class com.iflytek.aitalk.** { *; }
-keep class com.iflytek.speechcloud.** { *; }
-keep class com.iflytek.business.** { *; }
-keep class com.iflytek.speech.** { *; }

# 保持插件本身的对外接口不被混淆
-keep class com.cczhr.TTS { *; }
-keep class com.cczhr.TTSCallback { *; }
