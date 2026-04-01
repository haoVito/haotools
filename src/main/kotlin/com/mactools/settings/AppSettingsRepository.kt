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

    fun getCompressionQuality(): Int {
        val storedValue = preferences.get(KEY_COMPRESSION_QUALITY, null)?.toIntOrNull()
        if (storedValue != null) {
            return storedValue.coerceIn(40, 100)
        }

        val legacyCompressEnabled = preferences.getBoolean(KEY_COMPRESS_IMAGE_ENABLED, false)
        return if (legacyCompressEnabled) 82 else 100
    }

    fun setCompressionQuality(quality: Int) {
        preferences.putInt(KEY_COMPRESSION_QUALITY, quality.coerceIn(40, 100))
    }

    fun getCompressionMaxSize(): Int {
        return nearestCompressionSizePreset(preferences.getInt(KEY_COMPRESSION_MAX_SIZE, 1440))
    }

    fun setCompressionMaxSize(size: Int) {
        preferences.putInt(KEY_COMPRESSION_MAX_SIZE, nearestCompressionSizePreset(size))
    }

    private companion object {
        const val KEY_SWIPE_PAGE_ENABLED = "swipe_page_enabled"
        const val KEY_RESTORE_LAST_PAGE_ENABLED = "restore_last_page_enabled"
        const val KEY_LAST_PAGE = "last_page"
        const val KEY_COMPRESSION_QUALITY = "compression_quality"
        const val KEY_COMPRESSION_MAX_SIZE = "compression_max_size"
        const val KEY_COMPRESS_IMAGE_ENABLED = "compress_image_enabled"
    }
}
