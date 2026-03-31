package com.mactools.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsPage(
    swipePageEnabled: Boolean,
    onSwipePageEnabledChange: (Boolean) -> Unit,
    restoreLastPageEnabled: Boolean,
    onRestoreLastPageEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.padding(horizontal = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
        }
    }
}
