package com.couplenumber.app

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

/**
 * Owns the game's ViewModel for the whole life of the process (not just the activity), so the
 * room listener keeps running - and alerts keep coming - after the screen is closed or the
 * app is swiped away, as long as [com.couplenumber.app.ui.KeepAliveService] keeps the process alive.
 */
class CoupleApp : Application(), ViewModelStoreOwner {
    private val store = ViewModelStore()
    override val viewModelStore: ViewModelStore get() = store
}
