package com.emotionalleaves.chao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.emotionalleaves.chao.ui.App
import com.emotionalleaves.chao.ui.AppState
import com.emotionalleaves.chao.ui.ChaoTheme

class MainActivity : ComponentActivity() {
    private val app by lazy { AppState.get(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ChaoTheme { App(app) } }
    }

    override fun onResume() {
        super.onResume()
        // Coming back from installing the Vietnamese voice: look again.
        app.speaker.recheck()
    }

    override fun onStop() {
        super.onStop()
        app.speaker.stop()
    }
}
