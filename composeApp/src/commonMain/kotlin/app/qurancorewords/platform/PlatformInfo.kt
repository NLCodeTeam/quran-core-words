package app.qurancorewords.platform

/** true только на Android TV (UiModeManager), не по модели устройства. */
expect val isTelevision: Boolean

/** true на JVM desktop-таргете (Windows/Linux/macOS). */
expect val isDesktop: Boolean
