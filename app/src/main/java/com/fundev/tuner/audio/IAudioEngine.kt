package com.fundev.tuner.audio

// Defines interface to process and analyze audio stream.
interface IAudioEngine {
    // Callback is used to deliver analysis results of the audio stream.
    fun interface Callback {
        // Provides the detected fundamental frequency (in Hz). Called on the main thread.
        fun onAnalyze(frequency: Double)
    }

    // If caller code does not set callback, then audio engine is useless.
    var callback: Callback?

    // Start to listen audio stream and provide analysis results in the callback.
    fun start()
    // Stop listening audio stream. No-op if already stopped.
    fun halt()
}
