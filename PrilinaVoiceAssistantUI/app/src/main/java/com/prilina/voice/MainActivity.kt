package com.prilina.voice

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.app.AlertDialog
import android.graphics.Color
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var stateLabel: TextView
    private lateinit var subtitle: TextView
    private lateinit var hint: TextView
    private lateinit var transcript: TextView
    private lateinit var mic: TextView
    private lateinit var waveform: WaveformView
    private var listening = false
    private var muted = false
    private var recognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        stateLabel = findViewById(R.id.stateLabel)
        subtitle = findViewById(R.id.subtitle)
        hint = findViewById(R.id.hintText)
        transcript = findViewById(R.id.transcriptText)
        mic = findViewById(R.id.micButton)
        waveform = findViewById(R.id.waveform)
        mic.setOnClickListener { if (listening) stopListening() else startListening() }
        findViewById<TextView>(R.id.keyboardButton).setOnClickListener { showTextInput() }
        findViewById<TextView>(R.id.muteButton).setOnClickListener {
            muted = !muted; (it as TextView).text = if (muted) "◉  Unmute" else "◉  Mute"
            Toast.makeText(this, if (muted) "Voice output muted (UI state)" else "Voice output unmuted", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.endButton).setOnClickListener {
            stopListening()
            transcript.text = "Conversation ended. Start a new session whenever you're ready."
            setState("IDLE", "Your offline-first AI companion is ready.")
        }
        setState("IDLE", "Your offline-first AI companion is ready.")
    }
    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition service is not available.", Toast.LENGTH_LONG).show(); return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 41); return
        }
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { sr ->
                sr.setRecognitionListener(object : android.speech.RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) { setState("LISTENING", "I'm listening. Speak naturally.") }
                    override fun onBeginningOfSpeech() { waveform.setMode(WaveformView.Mode.LISTENING) }
                    override fun onRmsChanged(rmsdB: Float) { waveform.setLevel(rmsdB) }
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() { setState("THINKING", "Processing your voice…") }
                    override fun onError(error: Int) { listening = false; setState("IDLE", "Couldn't hear that clearly. Tap to try again.") }
                    override fun onResults(results: Bundle?) {
                        listening = false
                        results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let { transcript.text = it }
                        setState("IDLE", "Voice captured. Connect the Prilina AI engine to reply.")
                    }
                    override fun onPartialResults(partialResults: Bundle?) {
                        partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let { transcript.text = it }
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            listening = true; recognizer?.startListening(intent)
            setState("LISTENING", "Connecting to the device speech service…")
        } catch (e: Exception) { listening = false; setState("IDLE", "Speech service couldn't start: ${e.localizedMessage}") }
    }
    private fun stopListening() {
        listening = false
        try { recognizer?.stopListening() } catch (_: Exception) {}
        waveform.setMode(WaveformView.Mode.IDLE); setState("IDLE", "Listening stopped.")
    }
    private fun showTextInput() {
        val input = EditText(this).apply { hint = "Message Prilina…"; setTextColor(Color.WHITE); setHintTextColor(0xFF8CA8CC.toInt()) }
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(40, 12, 40, 0)
            addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        AlertDialog.Builder(this).setTitle("Message Prilina").setView(wrap)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Send") { _, _ ->
                val message = input.text.toString().trim()
                if (message.isNotEmpty()) { transcript.text = message; setState("THINKING", "Message ready for the Prilina AI engine.") }
            }.show()
    }
    private fun setState(state: String, message: String) {
        stateLabel.text = "PRILINA IS $state"; subtitle.text = message
        hint.text = when (state) {
            "LISTENING" -> "I'm listening…"; "THINKING" -> "Neural processing…"
            "SPEAKING" -> "Prilina is speaking…"; else -> "Tap the microphone and start speaking"
        }
        waveform.setMode(when (state) {
            "LISTENING" -> WaveformView.Mode.LISTENING; "THINKING" -> WaveformView.Mode.THINKING
            "SPEAKING" -> WaveformView.Mode.SPEAKING; else -> WaveformView.Mode.IDLE
        })
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startListening()
        else if (requestCode == 41) Toast.makeText(this, "Microphone permission is required.", Toast.LENGTH_LONG).show()
    }
    override fun onDestroy() { recognizer?.destroy(); super.onDestroy() }
}
