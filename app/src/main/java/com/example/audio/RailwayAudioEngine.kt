package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import com.example.localization.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RailwayAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val scope = CoroutineScope(Dispatchers.Default)
    var soundEnabled: Boolean = true

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = (status == TextToSpeech.SUCCESS)
            }
        }
    }

    private fun playTone(tone: Int, durationMs: Int, volume: Int = 55) {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_MUSIC, volume)
                generator.startTone(tone, durationMs)
                delay(durationMs.toLong() + 40L)
                generator.release()
            }
        }
    }

    fun playPanelClick() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 45, 38)
    }

    fun playPointLeverClack() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
                generator.startTone(ToneGenerator.TONE_DTMF_1, 60)
                delay(75)
                generator.startTone(ToneGenerator.TONE_DTMF_D, 80)
                delay(110)
                generator.release()
            }
        }
    }

    fun playSignalClearChime() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
                generator.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                delay(140)
                generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                delay(200)
                generator.release()
            }
        }
    }

    fun playSafetyErrorBuzz() {
        playTone(ToneGenerator.TONE_SUP_ERROR, 260, 65)
    }

    fun playPhoneRing() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_RING, 60)
                generator.startTone(ToneGenerator.TONE_SUP_RINGTONE, 360)
                delay(420)
                generator.release()
            }
        }
    }

    fun playEmergencyAlert() {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_ALARM, 70)
                generator.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 450)
                delay(520)
                generator.release()
            }
        }
    }

    fun announce(text: String, language: AppLanguage) {
        if (!soundEnabled) return
        scope.launch {
            // Classic Indian Railways 3-note ascending chime
            runCatching {
                val gen = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
                gen.startTone(ToneGenerator.TONE_DTMF_5, 160)
                delay(190)
                gen.startTone(ToneGenerator.TONE_DTMF_8, 160)
                delay(190)
                gen.startTone(ToneGenerator.TONE_DTMF_9, 260)
                delay(320)
                gen.release()
            }
            if (ttsReady) {
                runCatching {
                    val engine = tts ?: return@runCatching
                    val result = engine.setLanguage(language.locale)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(AppLanguage.ENGLISH.locale)
                    }
                    engine.setSpeechRate(0.92f)
                    engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ir_pa_${System.currentTimeMillis()}")
                }
            }
        }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
