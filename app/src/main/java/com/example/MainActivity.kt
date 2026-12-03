package com.example

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.ui.AudioExtractorScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.AdManager
import com.example.viewmodel.AudioExtractorViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AdManager.initialize(this)

        val viewModel = ViewModelProvider(this)[AudioExtractorViewModel::class.java]

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.extractionCompletedEvent.collect {
                    AdManager.showInterstitial(this@MainActivity)
                }
            }
        }

        try {
            handleShareIntent(intent, viewModel)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error in onCreate handleShareIntent", e)
        }

        setContent {
            MyApplicationTheme {
                AudioExtractorScreen(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val viewModel = ViewModelProvider(this)[AudioExtractorViewModel::class.java]
        try {
            handleShareIntent(intent, viewModel)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error in onNewIntent handleShareIntent", e)
        }
    }

    private fun handleShareIntent(intent: Intent?, viewModel: AudioExtractorViewModel) {
        if (intent == null) return
        try {
            val action = intent.action
            val type = intent.type

            if (type != null && type.startsWith("video/")) {
                if (Intent.ACTION_SEND == action) {
                    val videoUri = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MainActivity", "Failed to parse EXTRA_STREAM", e)
                        null
                    }
                    if (videoUri != null) {
                        viewModel.addVideo(videoUri)
                    }
                } else if (Intent.ACTION_SEND_MULTIPLE == action) {
                    val videoUris = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MainActivity", "Failed to parse EXTRA_STREAM list", e)
                        null
                    }
                    if (videoUris != null) {
                        for (uri in videoUris) {
                            if (uri != null) {
                                viewModel.addVideo(uri)
                            }
                        }
                    }
                }
                // Clear intent action to prevent reloading on orientation changes
                try {
                    intent.action = null
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Failed to clear intent action", e)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Security or parsing exception in handleShareIntent", e)
        }
    }
}
