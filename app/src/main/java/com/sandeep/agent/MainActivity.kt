package com.sandeep.agent

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.core.app.ActivityCompat
import com.sandeep.agent.ai.GeminiService
import com.sandeep.agent.logic.VoiceManager
import com.sandeep.agent.ui.screens.HomeScreen
import com.sandeep.agent.ui.theme.AgentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Permissions Check
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }

        val apiKey = BuildConfig.GEMINI_API_KEY
        val geminiService = GeminiService(apiKey)

        setContent {
            AgentTheme {
                val voiceManager = remember { VoiceManager(this) }
                
                HomeScreen(
                    geminiService = geminiService,
                    voiceManager = voiceManager
                )
            }
        }
    }
}