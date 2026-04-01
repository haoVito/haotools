package com.mactools.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.mactools.desktop.ConfigureMacDockIcon
import com.mactools.model.defaultPages
import com.mactools.settings.AppSettingsRepository
import com.mactools.ui.theme.YaYaToolsTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun YaYaToolsApp() {
    ConfigureMacDockIcon()

    val pages = defaultPages
    val settingsRepository = remember { AppSettingsRepository() }
    var swipePageEnabled by remember { mutableStateOf(settingsRepository.isSwipePageEnabled()) }
    var restoreLastPageEnabled by remember {
        mutableStateOf(settingsRepository.isRestoreLastPageEnabled())
    }
    var compressionQuality by remember {
        mutableStateOf(settingsRepository.getCompressionQuality())
    }
    var compressionMaxSize by remember {
        mutableStateOf(settingsRepository.getCompressionMaxSize())
    }
    val initialPage = remember(restoreLastPageEnabled) {
        if (restoreLastPageEnabled) {
            settingsRepository.getLastPage().coerceIn(0, pages.lastIndex)
        } else {
            0
        }
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pages.size },
    )
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState, restoreLastPageEnabled) {
        snapshotFlow { pagerState.currentPage }.collect { currentPage ->
            if (restoreLastPageEnabled) {
                settingsRepository.setLastPage(currentPage)
            }
        }
    }

    YaYaToolsTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ),
                )
                .padding(24.dp),
        ) {
            //            Text(
            //                text = APP_NAME,
            //                style = MaterialTheme.typography.headlineMedium,
            //                fontWeight = FontWeight.Bold,
            //            )
            //            Text(
            //                text = "支持点击 Tab 和横向滑动切换页面",
            //                style = MaterialTheme.typography.bodyMedium,
            //                color = Color(0xFF5E6470),
            //                modifier = Modifier.padding(top = 6.dp, bottom = 20.dp),
            //            )

            TabRow(
                selectedTabIndex = pagerState.currentPage,
                modifier = Modifier.fillMaxWidth(),
            ) {
                pages.forEachIndexed { index, page ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = {
                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            AppPager(
                pagerState = pagerState,
                pages = pages,
                swipePageEnabled = swipePageEnabled,
                onSwipePageEnabledChange = { enabled ->
                    swipePageEnabled = enabled
                    settingsRepository.setSwipePageEnabled(enabled)
                },
                restoreLastPageEnabled = restoreLastPageEnabled,
                onRestoreLastPageEnabledChange = { enabled ->
                    restoreLastPageEnabled = enabled
                    settingsRepository.setRestoreLastPageEnabled(enabled)
                    if (enabled) {
                        settingsRepository.setLastPage(pagerState.currentPage)
                    }
                },
                compressionQuality = compressionQuality,
                onCompressionQualityChange = { quality ->
                    compressionQuality = quality
                    settingsRepository.setCompressionQuality(quality)
                },
                compressionMaxSize = compressionMaxSize,
                onCompressionMaxSizeChange = { size ->
                    compressionMaxSize = size
                    settingsRepository.setCompressionMaxSize(size)
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
