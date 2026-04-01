package com.mactools.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mactools.model.AppPage

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppPager(
    pagerState: PagerState,
    pages: List<AppPage>,
    swipePageEnabled: Boolean,
    onSwipePageEnabledChange: (Boolean) -> Unit,
    restoreLastPageEnabled: Boolean,
    onRestoreLastPageEnabledChange: (Boolean) -> Unit,
    compressionQuality: Int,
    onCompressionQualityChange: (Int) -> Unit,
    compressionMaxSize: Int,
    onCompressionMaxSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cropPageState = remember { CropPageState() }

    HorizontalPager(
        state = pagerState,
        userScrollEnabled = swipePageEnabled,
        modifier = modifier,
    ) { page ->
        val currentPage = pages[page]

        when (currentPage.key) {
            "crop" -> ImageCropperPage(
                state = cropPageState,
                compressionQuality = compressionQuality,
                compressionMaxSize = compressionMaxSize,
                modifier = Modifier.fillMaxSize(),
            )
            "settings" -> SettingsPage(
                swipePageEnabled = swipePageEnabled,
                onSwipePageEnabledChange = onSwipePageEnabledChange,
                restoreLastPageEnabled = restoreLastPageEnabled,
                onRestoreLastPageEnabledChange = onRestoreLastPageEnabledChange,
                compressionQuality = compressionQuality,
                onCompressionQualityChange = onCompressionQualityChange,
                compressionMaxSize = compressionMaxSize,
                onCompressionMaxSizeChange = onCompressionMaxSizeChange,
                modifier = Modifier.fillMaxSize(),
            )
            else -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = currentPage.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = currentPage.description,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "当前是第 ${page + 1} 页，左右滑动内容区域也可以切换。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280),
                        )
                    }
                }
            }
        }
    }
}
