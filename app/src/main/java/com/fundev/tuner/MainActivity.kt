package com.fundev.tuner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.fundev.tuner.audio.DefaultAudioEngine
import com.fundev.tuner.controller.Controller
import com.fundev.tuner.controller.State
import com.fundev.tuner.controller.StateManager
import com.fundev.tuner.music.InString
import com.fundev.tuner.music.Tuning
import com.fundev.tuner.settings.SettingsActivity
import com.fundev.tuner.ui.AnalogIndicator
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    // This controller drives everything audio related.
    private val controller = Controller(DefaultAudioEngine(), StateManager())

    private lateinit var textView: TextView
    private lateinit var noteButtonContainer: LinearLayout
    private lateinit var indicator: AnalogIndicator
    private var defaultTextColor = 0

    private var shownTuning: Tuning? = null

    private val listener = StateManager.Listener { state -> render(state) }

    private val permissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) restartController()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        supportActionBar?.hide()

        textView = findViewById(R.id.textView)
        noteButtonContainer = findViewById(R.id.noteButtonContainer)
        findViewById<FloatingActionButton>(R.id.settingsButton).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<FloatingActionButton>(R.id.resetButton).setOnClickListener {
            controller.reset()
        }
        defaultTextColor = textView.currentTextColor
        indicator = AnalogIndicator(textView.currentTextColor)
        findViewById<ConstraintLayout>(R.id.mainView).background = indicator

        if (!hasAudioPermission()) {
            permissionRequest.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    override fun onResume() {
        super.onResume()
        controller.start(listener, applicationContext, hasAudioPermission())
    }

    override fun onPause() {
        super.onPause()
        controller.stop()
    }

    private fun restartController() {
        controller.stop()
        controller.start(listener, applicationContext, true)
    }

    private fun hasAudioPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    private fun render(state: State) {
        textView.text = state.currentString.noteName
        textView.setTextColor(
            if (state.currentString.state == InString.State.IN_TUNE) getColor(R.color.green_main)
            else defaultTextColor)

        // Needle covers +-50 cents around the selected string's note.
        val cents = state.frequency?.let { state.currentString.note.centsFrom(it) } ?: 0.0
        indicator.indicatorPosition = (0.5 + cents / 100.0).toFloat()

        if (shownTuning != state.tuning || noteButtonContainer.childCount != state.strings.size) {
            noteButtonContainer.removeAllViews()
            for (string in state.strings) {
                noteButtonContainer.addView(Button(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    text = string.noteName
                    setOnClickListener { controller.selectString(string.position) }
                })
            }
            shownTuning = state.tuning
        }
        for (i in 0 until noteButtonContainer.childCount) {
            val button = noteButtonContainer.getChildAt(i) as Button
            val selected = i == state.currentString.position
            button.setTextColor(if (selected) getColor(R.color.green_dark) else Color.BLACK)
            button.setTypeface(null, if (selected) Typeface.BOLD else Typeface.NORMAL)
        }
    }
}
