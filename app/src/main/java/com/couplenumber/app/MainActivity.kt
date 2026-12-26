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

/**
 * Invite links:
 *  - https://<inviteHost>/join/ABC123   (clickable everywhere; needs Firebase Hosting, see README)
 *  - couplenumber://join/ABC123         (works only where the chat app makes it tappable)
 */
object DeepLink {
    private const val SCHEME = "couplenumber"

    /** True once `inviteHost` in gradle.properties points to your Hosting domain. */
    private fun httpsReady(): Boolean = !BuildConfig.INVITE_HOST.endsWith(".invalid")

    fun build(code: String): String =
        if (httpsReady()) "https://${BuildConfig.INVITE_HOST}/join/$code" else "$SCHEME://join/$code"

    fun parseCode(uri: Uri): String? {
        val accepted = uri.scheme == SCHEME ||
            (uri.scheme == "https" && uri.host.equals(BuildConfig.INVITE_HOST, ignoreCase = true))
        if (!accepted) return null
        val segment = uri.lastPathSegment ?: return null
        return RoomCodes.normalize(segment).takeIf { it.length == RoomCodes.LENGTH }
    }
}
