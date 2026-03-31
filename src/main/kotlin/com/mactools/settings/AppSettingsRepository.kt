package com.mactools.settings

import java.util.prefs.Preferences

class AppSettingsRepository(
    private val preferences: Preferences = Preferences.userRoot().node("com.mactools.settings"),
) {
    fun isSwipePageEnabled(): Boolean {
        return preferences.getBoolean(KEY_SWIPE_PAGE_ENABLED, true)
    }

    fun setSwipePageEnabled(enabled: Boolean) {
        preferences.putBoolean(KEY_SWIPE_PAGE_ENABLED, enabled)
    }

    fun isRestoreLastPageEnabled(): Boolean {
        return preferences.getBoolean(KEY_RESTORE_LAST_PAGE_ENABLED, true)
    }

    fun setRestoreLastPageEnabled(enabled: Boolean) {
        preferences.putBoolean(KEY_RESTORE_LAST_PAGE_ENABLED, enabled)
    }

    fun getLastPage(defaultValue: Int = 0): Int {
        return preferences.getInt(KEY_LAST_PAGE, defaultValue)
    }

    fun setLastPage(page: Int) {
        preferences.putInt(KEY_LAST_PAGE, page)
    }

    private companion object {
        const val KEY_SWIPE_PAGE_ENABLED = "swipe_page_enabled"
        const val KEY_RESTORE_LAST_PAGE_ENABLED = "restore_last_page_enabled"
        const val KEY_LAST_PAGE = "last_page"
    }
}
