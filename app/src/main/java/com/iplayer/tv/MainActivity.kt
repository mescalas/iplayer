package com.iplayer.tv

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.iplayer.tv.data.idleTimeRemaining
import com.iplayer.tv.ui.AppRoot
import com.iplayer.tv.ui.theme.IPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val container get() = (application as App).container

    private var lastInteraction = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { IPlayerTheme { AppRoot() } }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                container.repository.activeId.collectLatest { id ->
                    if (id < 0) return@collectLatest
                    lastInteraction = SystemClock.elapsedRealtime()
                    while (true) {
                        val remaining = idleTimeRemaining(SystemClock.elapsedRealtime(), lastInteraction)
                        if (remaining == 0L) break
                        delay(remaining)
                    }
                    container.repository.refreshIfStale()
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        lastInteraction = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        container.player.onForeground()
        container.updater.checkIfDue()
    }

    override fun onStop() {
        super.onStop()
        container.player.onBackground()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            container.player.stop()
            container.player.release()
        }
    }
}
