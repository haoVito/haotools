package com.mactools

import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.mactools.desktop.configureMacApplication
import com.mactools.ui.YaYaToolsApp

const val APP_NAME = "YaYa Tools"

fun main() = application {
    configureMacApplication()

    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = APP_NAME,
        state = windowState,
        icon = painterResource("icons/app-icon.png"),
    ) {
        YaYaToolsApp()
    }
}
