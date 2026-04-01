package com.mactools.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mactools.ui.theme.primaryButtonColors

@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = primaryButtonColors(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ImageAssetButton(
    resourcePath: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = 60.dp,
    cornerRadius: Dp = 6.dp,
) {
    val painter = painterResource(resourcePath)
    val tintColor = if (enabled) {
        MaterialTheme.colorScheme.onBackground
    } else {
        androidx.compose.ui.graphics.Color(0xFF9CA3AF)
    }
    val intrinsicSize = painter.intrinsicSize
    val aspectRatio = if (
        intrinsicSize != Size.Unspecified &&
        intrinsicSize.height > 0f
    ) {
        intrinsicSize.width / intrinsicSize.height
    } else {
        2.8f
    }

    Image(
        painter = painter,
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(tintColor),
        modifier = modifier
            .width(width)
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(cornerRadius))
            .then(
                if (enabled) Modifier.clickable(onClick = onClick) else Modifier
            ),
    )
}

@Composable
fun SaveImageButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = 60.dp,
    cornerRadius: Dp = 6.dp,
) {
    ImageAssetButton(
        resourcePath = "buttons/save-button.svg",
        contentDescription = "保存裁剪图",
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        width = width,
        cornerRadius = cornerRadius,
    )
}

@Composable
fun SelectImageButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = 60.dp,
    cornerRadius: Dp = 6.dp,
) {
    ImageAssetButton(
        resourcePath = "buttons/select-image-button.svg",
        contentDescription = "选择图片",
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        width = width,
        cornerRadius = cornerRadius,
    )
}

@Composable
fun ResetImageButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = 60.dp,
    cornerRadius: Dp = 6.dp,
) {
    ImageAssetButton(
        resourcePath = "buttons/reset-button.svg",
        contentDescription = "重置",
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        width = width,
        cornerRadius = cornerRadius,
    )
}
