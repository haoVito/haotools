package com.mactools.model

data class AppPage(
    val key: String,
    val title: String,
    val description: String,
)

val defaultPages = listOf(
    AppPage("home", "首页", "首页内容，适合放总览和快捷入口。"),
    AppPage("crop", "裁剪", "选择图片并裁剪出正方形结果。"),
    AppPage("tools", "工具", "工具页内容，适合按分类展示功能。"),
    AppPage("settings", "设置", "应用设置与行为开关。"),
)
