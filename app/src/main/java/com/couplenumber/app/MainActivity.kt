package com.couplenumber.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import com.couplenumber.app.model.RoomCodes
import com.couplenumber.app.ui.AppRoot
import com.couplenumber.app.ui.CoupleNumberTheme
import com.couplenumber.app.ui.FirebaseSetupScreen
import com.couplenumber.app.ui.GameViewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // google-services.json missing -> Firebase never started. Show instructions instead of crashing.
        if (FirebaseApp.getApps(this).isEmpty()) {
            setContent {
                CoupleNumberTheme {
                    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
                        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
                            FirebaseSetupScreen()
                        }
                    }
                }
            }
            return
        }

        if (savedInstanceState == null) handleInviteIntent(intent)

        setContent {
            AppRoot(viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (FirebaseApp.getApps(this).isNotEmpty()) handleInviteIntent(intent)
    }

    private fun handleInviteIntent(intent: Intent?) {
        val code = intent?.data?.let(DeepLink::parseCode) ?: return
        viewModel.onInviteLink(code)
    }
}

/** Invite links look like: couplenumber://join/ABC123 */
object DeepLink {
    private const val SCHEME = "couplenumber"

    fun build(code: String): String = "$SCHEME://join/$code"

    fun parseCode(uri: Uri): String? {
        if (uri.scheme != SCHEME) return null
        val segment = uri.lastPathSegment ?: return null
        return RoomCodes.normalize(segment).takeIf { it.length == RoomCodes.LENGTH }
    }
}
