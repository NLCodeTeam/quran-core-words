package app.qurancorewords.platform

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import app.qurancorewords.AndroidContextHolder

actual val isTelevision: Boolean
    get() {
        val uiModeManager = AndroidContextHolder.appContext
            .getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        return uiModeManager.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    }

actual val isDesktop: Boolean
    get() = false
