package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.data.PreferencesRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.handleEmailLinkIntentIfPresent
import com.example.ui.KetuaShakillaApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before rendering UI or creating ViewModels
        configureAppCheck(this, intent)
        processIncomingEmailLink(intent)

        enableEdgeToEdge()
        setContent {
            KetuaShakillaApp()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processIncomingEmailLink(intent)
    }

    private fun processIncomingEmailLink(intent: Intent?) {
        val prefsRepo = PreferencesRepository(applicationContext)
        lifecycleScope.launch {
            val resultMsg = handleEmailLinkIntentIfPresent(intent, prefsRepo)
            if (!resultMsg.isNullOrBlank()) {
                Toast.makeText(this@MainActivity, resultMsg, Toast.LENGTH_LONG).show()
            }
        }
    }
}
