package com.mactools.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.mactools.settings.compressionSizePresets
import com.mactools.settings.nearestCompressionSizePreset

private val SliderThumbSize = 22.dp
private val SliderValueLabelWidth = 72.dp
private val SliderTrackGap = 12.dp

@Composable
fun SettingsPage(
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
    val selectedSizeIndex = compressionSizePresets.indexOf(nearestCompressionSizePreset(compressionMaxSize))

    Card(
        modifier = modifier.padding(horizontal = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "这里可以控制应用行为，修改后会自动保存，下次启动会继续生效。",
                style = MaterialTheme.typography.bodyLarge,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "滑动切换页面",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "关闭后仍然可以点击顶部 Tab 切换页面。",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Switch(
                    checked = swipePageEnabled,
                    onCheckedChange = onSwipePageEnabledChange,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "启动时恢复上次页面",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "开启后，下次打开应用会回到上一次停留的标签页。",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Switch(
                    checked = restoreLastPageEnabled,
                    onCheckedChange = onRestoreLastPageEnabledChange,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "压缩质量",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (compressionQuality >= 100) {
                        "当前为 100%，保存时不压缩。"
                    } else {
                        "当前为 $compressionQuality%，保存时会输出压缩版 JPG。"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                MobileStyleSlider(
                    value = compressionQuality.toFloat(),
                    onValueChange = { onCompressionQualityChange(it.roundToInt()) },
                    valueRange = 40f..100f,
                    valueLabel = "$compressionQuality%",
                    labelWidth = SliderValueLabelWidth,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "压缩尺寸",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "当前最长边限制为 ${compressionMaxSize}px，压缩保存时会按比例缩小到这个范围内。",
                    style = MaterialTheme.typography.bodyMedium,
                )
                MobileStyleSlider(
                    value = selectedSizeIndex.toFloat(),
                    onValueChange = { sliderValue ->
                        val index = sliderValue.roundToInt().coerceIn(0, compressionSizePresets.lastIndex)
                        onCompressionMaxSizeChange(compressionSizePresets[index])
                    },
                    valueRange = 0f..compressionSizePresets.lastIndex.toFloat(),
                    steps = (compressionSizePresets.size - 2).coerceAtLeast(0),
                    valueLabel = "${compressionMaxSize}px",
                    labelWidth = SliderValueLabelWidth,
                    showTicksOnTrack = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = SliderThumbSize / 2,
                            end = SliderValueLabelWidth + SliderTrackGap + SliderThumbSize / 2,
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                }
            }
        }
    }
}
