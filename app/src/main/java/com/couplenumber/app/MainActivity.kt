package com.couplenumber.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.couplenumber.app.model.RoomCodes
import com.couplenumber.app.ui.AppRoot
import com.couplenumber.app.ui.CoupleNumberTheme
import com.couplenumber.app.ui.FirebaseSetupScreen
import com.couplenumber.app.ui.GameViewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    // Owned by the Application so it survives closing the screen (see CoupleApp).
    private val viewModel: GameViewModel by lazy {
        ViewModelProvider(
            application as CoupleApp,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application),
        )[GameViewModel::class.java]
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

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

        // Android 13+: ask once so alerts can show while the app is in the background.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            AppRoot(viewModel)
        }
    }

    override fun onStart() {
        super.onStart()
        if (FirebaseApp.getApps(this).isNotEmpty()) viewModel.setForeground(true)
    }

    override fun onStop() {
        super.onStop()
        if (FirebaseApp.getApps(this).isNotEmpty()) viewModel.setForeground(false)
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
- Invite links:
-  - https://<inviteHost>/join/ABC123   (clickable everywhere; needs Firebase Hosting, see README)
-  - couplenumber://join/ABC123         (works only where the chat app makes it tappable)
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