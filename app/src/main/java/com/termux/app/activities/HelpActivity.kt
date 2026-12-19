package com.termux.app.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import com.termux.R
import com.termux.app.tv.TermuxTvTheme
import com.termux.app.tv.TvPreferencesStore
import com.termux.app.tv.TvWebViewerContent
import com.termux.shared.termux.TermuxConstants

/**
 * Jetpack Compose for TV Help viewer displaying upstream Termux documentation.
 */
class HelpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val helpTitle = getString(R.string.tv_settings_about_docs_title)

        setContent {
            TermuxTvTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    colors = SurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                ) {
                    TvWebViewerContent(
                        initialTitle = helpTitle,
                        initialUrl = TermuxConstants.TERMUX_DOCS_URL,
                        onClose = { finish() },
                        onOpenInBrowser = { targetUrl ->
                            TvPreferencesStore.openExternalUrl(this@HelpActivity, targetUrl)
                        },
                    )
                }
            }
        }
    }
}
