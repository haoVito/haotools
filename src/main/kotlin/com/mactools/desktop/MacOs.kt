package com.mactools.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import java.awt.Taskbar
import java.awt.Toolkit
import java.net.URL

fun configureMacApplication() {
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "MacTools")
}

@Composable
fun ConfigureMacDockIcon() {
    LaunchedEffect(Unit) {
        runCatching {
            if (!Taskbar.isTaskbarSupported()) return@runCatching
            val taskbar = Taskbar.getTaskbar()
            if (!taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) return@runCatching

            val iconUrl: URL = checkNotNull(
                Thread.currentThread().contextClassLoader.getResource("icons/app-icon.png"),
            )
            taskbar.iconImage = Toolkit.getDefaultToolkit().getImage(iconUrl)
        }
    }
}
