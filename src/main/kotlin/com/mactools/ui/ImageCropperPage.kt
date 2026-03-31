package com.mactools.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.awt.FileDialog
import java.awt.Frame
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import com.mactools.ui.component.AppPrimaryButton
import com.mactools.ui.component.AppSecondaryButton
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val PreviewCornerRadius = 10.dp

@Composable
fun ImageCropperPage(
    modifier: Modifier = Modifier,
) {
    var sourceImage by remember { mutableStateOf<BufferedImage?>(null) }
    var previewImage by remember { mutableStateOf<ImageBitmap?>(null) }
    var croppedImage by remember { mutableStateOf<BufferedImage?>(null) }
    var cropPreview by remember { mutableStateOf<ImageBitmap?>(null) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var statusText by remember { mutableStateOf("先选择一张图片，然后拖动预览区域并调整缩放。") }

    fun resetTransform(image: BufferedImage) {
        zoom = 1f
        offset = Offset.Zero
        sourceImage = image
        previewImage = image.toImageBitmap()
        croppedImage = null
        cropPreview = null
    }

    Card(modifier = modifier.padding(horizontal = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                modifier = Modifier.weight(0.3f),
            ) {
                sourceImage?.let { image ->
                    val preview = previewImage ?: image.toImageBitmap()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(PreviewCornerRadius))
                            .background(Color(0xFF111827))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(PreviewCornerRadius))
                            .onSizeChanged { viewportSize = it }
                            .pointerInput(image, zoom, viewportSize) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val next = offset + Offset(dragAmount.x, dragAmount.y)
                                    offset = clampOffset(next, image, viewportSize, zoom)
                                }
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val scale = baseScale(
                                imageWidth = image.width,
                                imageHeight = image.height,
                                viewportSize = viewportSize,
                            ) * zoom
                            val scaledWidth = image.width * scale
                            val scaledHeight = image.height * scale
                            val left = (size.width - scaledWidth) / 2f + offset.x
                            val top = (size.height - scaledHeight) / 2f + offset.y
                            val cropSize = size.width
                            val cropLeft = 0f
                            val cropTop = (size.height - cropSize) / 2f
                            val cropBottom = cropTop + cropSize

                            clipRect {
                                drawImage(
                                    image = preview,
                                    dstOffset = androidx.compose.ui.unit.IntOffset(
                                        x = left.roundToInt(),
                                        y = top.roundToInt(),
                                    ),
                                    dstSize = IntSize(
                                        width = scaledWidth.roundToInt(),
                                        height = scaledHeight.roundToInt(),
                                    ),
                                )
                            }

                            drawRect(
                                color = Color(0x88000000),
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, cropTop),
                            )
                            drawRect(
                                color = Color(0x88000000),
                                topLeft = Offset(0f, cropBottom),
                                size = Size(size.width, size.height - cropBottom),
                            )

                            drawRect(
                                color = Color.White,
                                topLeft = Offset(cropLeft, cropTop),
                                size = Size(cropSize, cropSize),
                                style = Stroke(width = 4f),
                            )

                            val guideLength = cropSize * 0.12f
                            val guideStroke = Stroke(width = 7f)
                            drawLine(
                                Color.White,
                                Offset(cropLeft, cropTop),
                                Offset(cropLeft + guideLength, cropTop),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft, cropTop),
                                Offset(cropLeft, cropTop + guideLength),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft + cropSize, cropTop),
                                Offset(cropLeft + cropSize - guideLength, cropTop),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft + cropSize, cropTop),
                                Offset(cropLeft + cropSize, cropTop + guideLength),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft, cropTop + cropSize),
                                Offset(cropLeft + guideLength, cropTop + cropSize),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft, cropTop + cropSize),
                                Offset(cropLeft, cropTop + cropSize - guideLength),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft + cropSize, cropTop + cropSize),
                                Offset(cropLeft + cropSize - guideLength, cropTop + cropSize),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropLeft + cropSize, cropTop + cropSize),
                                Offset(cropLeft + cropSize, cropTop + cropSize - guideLength),
                                strokeWidth = guideStroke.width,
                            )
                        }
                    }
                } ?: run {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(PreviewCornerRadius))
                            .background(Color(0xFFF3F4F6))
                            .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(PreviewCornerRadius)),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.7f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = "图片裁剪",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "选择一张图片后，在正方形区域里拖动图片位置，并用滑块放大缩小，最后裁剪并保存。",
                    style = MaterialTheme.typography.bodyLarge,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppPrimaryButton(
                        text = "选择图片",
                        onClick = {
                            chooseImageFile()?.let { file ->
                                runCatching {
                                    ImageIO.read(file)
                                }.getOrNull()?.let { image ->
                                    resetTransform(image)
                                    statusText = "已加载图片：${file.name}"
                                }
                            }
                        },
                    )

                    AppSecondaryButton(
                        text = "重置",
                        onClick = {
                            val image = sourceImage ?: return@AppSecondaryButton
                            offset = Offset.Zero
                            zoom = 1f
                            croppedImage = null
                            cropPreview = null
                            statusText = "已重置选区"
                            previewImage = image.toImageBitmap()
                        },
                        enabled = sourceImage != null,
                    )

                    AppSecondaryButton(
                        text = "保存裁剪图",
                        onClick = {
                            val image = croppedImage ?: return@AppSecondaryButton
                            saveImageFile()?.let { output ->
                                ImageIO.write(image, "png", output)
                                statusText = "已保存到：${output.absolutePath}"
                            }
                        },
                        enabled = croppedImage != null,
                    )
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5E6470),
                )

                sourceImage?.let { image ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Text(
                            text = "缩放",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Slider(
                            value = zoom,
                            onValueChange = {
                                zoom = it
                                sourceImage?.let { currentImage ->
                                    offset = clampOffset(offset, currentImage, viewportSize, zoom)
                                }
                            },
                            valueRange = 1f..4f,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        AppPrimaryButton(
                            text = "裁剪成正方形",
                            onClick = {
                                val result = cropSquareImage(
                                    image = image,
                                    viewportSize = viewportSize,
                                    zoom = zoom,
                                    offset = offset,
                                ) ?: return@AppPrimaryButton

                                croppedImage = result
                                cropPreview = result.toImageBitmap()
                                statusText = "裁剪完成，当前结果为 ${result.width}x${result.height}"
                            },
                            enabled = viewportSize.width > 0 && viewportSize.height > 0,
                        )
                    }
                }

                cropPreview?.let { image ->
                    Text(
                        text = "裁剪结果预览",
                        style = MaterialTheme.typography.titleMedium,
                    )
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .background(Color.White, RoundedCornerShape(20.dp))
                                .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(20.dp))
                                .padding(12.dp),
                        ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawImage(
                                image = image,
                                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun chooseImageFile(): File? {
    val dialog = FileDialog(null as Frame?, "选择图片", FileDialog.LOAD)
    dialog.isVisible = true
    val directory = dialog.directory ?: return null
    val file = dialog.file ?: return null
    return File(directory, file)
}

private fun saveImageFile(): File? {
    val dialog = FileDialog(null as Frame?, "保存裁剪图", FileDialog.SAVE)
    dialog.file = "cropped-square.png"
    dialog.isVisible = true
    val directory = dialog.directory ?: return null
    val file = dialog.file ?: return null
    return File(directory, if (file.endsWith(".png")) file else "$file.png")
}

private fun baseScale(
    imageWidth: Int,
    imageHeight: Int,
    viewportSize: IntSize,
): Float {
    if (viewportSize.width == 0 || viewportSize.height == 0) return 1f
    val cropSize = cropFrameSize(viewportSize)
    return max(
        cropSize / imageWidth.toFloat(),
        cropSize / imageHeight.toFloat(),
    )
}

private fun clampOffset(
    candidate: Offset,
    image: BufferedImage,
    viewportSize: IntSize,
    zoom: Float,
): Offset {
    if (viewportSize.width == 0 || viewportSize.height == 0) return Offset.Zero

    val scale = baseScale(image.width, image.height, viewportSize) * zoom
    val scaledWidth = image.width * scale
    val scaledHeight = image.height * scale
    val cropSize = cropFrameSize(viewportSize)
    val maxX = max(0f, (scaledWidth - cropSize) / 2f)
    val maxY = max(0f, (scaledHeight - cropSize) / 2f)

    return Offset(
        x = candidate.x.coerceIn(-maxX, maxX),
        y = candidate.y.coerceIn(-maxY, maxY),
    )
}

private fun cropSquareImage(
    image: BufferedImage,
    viewportSize: IntSize,
    zoom: Float,
    offset: Offset,
): BufferedImage? {
    if (viewportSize.width == 0 || viewportSize.height == 0) return null

    val scale = baseScale(image.width, image.height, viewportSize) * zoom
    val scaledWidth = image.width * scale
    val scaledHeight = image.height * scale
    val left = (viewportSize.width - scaledWidth) / 2f + offset.x
    val top = (viewportSize.height - scaledHeight) / 2f + offset.y
    val frameSize = cropFrameSize(viewportSize)
    val cropLeft = (viewportSize.width - frameSize) / 2f
    val cropTop = (viewportSize.height - frameSize) / 2f

    val cropX = ((cropLeft - left) / scale).roundToInt().coerceIn(0, image.width - 1)
    val cropY = ((cropTop - top) / scale).roundToInt().coerceIn(0, image.height - 1)
    val cropWidth = min((frameSize / scale).roundToInt(), image.width - cropX)
    val cropHeight = min((frameSize / scale).roundToInt(), image.height - cropY)
    val cropSize = min(cropWidth, cropHeight).coerceAtLeast(1)

    return image.getSubimage(cropX, cropY, cropSize, cropSize)
}

private fun cropFrameSize(viewportSize: IntSize): Float {
    return min(viewportSize.width.toFloat(), viewportSize.height.toFloat())
}

private fun BufferedImage.toImageBitmap(): ImageBitmap {
    return toComposeImageBitmap()
}
