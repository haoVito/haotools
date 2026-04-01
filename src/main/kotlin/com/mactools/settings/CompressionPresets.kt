package com.mactools.settings

import kotlin.math.abs

val compressionSizePresets = listOf(512, 720, 1080, 1440, 1920, 2560)

fun nearestCompressionSizePreset(size: Int): Int {
    return compressionSizePresets.minByOrNull { preset -> abs(preset - size) } ?: 1440
}
