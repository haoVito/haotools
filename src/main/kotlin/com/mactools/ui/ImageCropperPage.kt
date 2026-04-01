package com.mactools.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import javax.imageio.stream.FileImageOutputStream
import com.mactools.ui.component.ResetImageButton
import com.mactools.ui.component.SaveImageButton
import com.mactools.ui.component.SelectImageButton
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val PreviewCornerRadius = 10.dp

enum class CropPreset(val label: String, val ratio: Float) {
    Original("原图", -1f),
    Avatar("头像", 1f),
    Comic("漫画", 1f / 1.333f),
    Photo("图集", 2f / 3f),
    Banner("横幅", 2f / 1f),
}

private fun CropPreset.resolveRatio(image: BufferedImage?): Float {
    return if (this == CropPreset.Original) {
        image?.let {
            (it.width.toFloat() / it.height.toFloat()).takeIf { ratio -> ratio > 0f }
        } ?: 1f
    } else {
        ratio
    }
}

@Stable
class CropPageState {
    var sourceImage by mutableStateOf<BufferedImage?>(null)
    var previewImage by mutableStateOf<ImageBitmap?>(null)
    var croppedImage by mutableStateOf<BufferedImage?>(null)
    var cropPreview by mutableStateOf<ImageBitmap?>(null)
    var zoom by mutableFloatStateOf(1f)
    var offset by mutableStateOf(Offset.Zero)
    var viewportSize by mutableStateOf(IntSize.Zero)
    var selectedPreset by mutableStateOf(CropPreset.Avatar)
    var sourceFileName by mutableStateOf<String?>(null)
    var sourceFilePath by mutableStateOf<String?>(null)
    var statusText by mutableStateOf("先选择一张图片，然后拖动预览区域并调整缩放。")
}

@Composable
fun rememberCropPageState(): CropPageState = remember { CropPageState() }

@Composable
fun ImageCropperPage(
    state: CropPageState = rememberCropPageState(),
    compressionQuality: Int = 100,
    compressionMaxSize: Int = 1440,
    modifier: Modifier = Modifier,
) {
    var sourceImage by state::sourceImage
    var previewImage by state::previewImage
    var croppedImage by state::croppedImage
    var cropPreview by state::cropPreview
    var zoom by state::zoom
    var offset by state::offset
    var viewportSize by state::viewportSize
    var selectedPreset by state::selectedPreset
    var sourceFileName by state::sourceFileName
    var sourceFilePath by state::sourceFilePath
    var statusText by state::statusText
    val liveCroppedImage = remember(sourceImage, viewportSize, zoom, offset, selectedPreset) {
        sourceImage?.let { image ->
            cropImage(
                image = image,
                viewportSize = viewportSize,
                zoom = zoom,
                offset = offset,
                preset = selectedPreset,
            )
        }
    }
    val liveCropPreview = remember(liveCroppedImage) {
        liveCroppedImage?.toImageBitmap()
    }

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
            Column(
                modifier = Modifier.weight(0.3f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                    offset = clampOffset(next, image, viewportSize, zoom, selectedPreset)
                                }
                            },
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cropRect = cropRectFor(viewportSize, selectedPreset, image)
                            val scale = baseScale(
                                imageWidth = image.width,
                                imageHeight = image.height,
                                cropRect = cropRect,
                            ) * zoom
                            val scaledWidth = image.width * scale
                            val scaledHeight = image.height * scale
                            val left = (size.width - scaledWidth) / 2f + offset.x
                            val top = (size.height - scaledHeight) / 2f + offset.y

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
                                size = Size(size.width, cropRect.top),
                            )
                            drawRect(
                                color = Color(0x88000000),
                                topLeft = Offset(0f, cropRect.bottom),
                                size = Size(size.width, size.height - cropRect.bottom),
                            )

                            drawRect(
                                color = Color.White,
                                topLeft = cropRect.topLeft,
                                size = cropRect.size,
                                style = Stroke(width = 4f),
                            )

                            val guideLength = min(cropRect.width, cropRect.height) * 0.12f
                            val guideStroke = Stroke(width = 7f)
                            drawLine(
                                Color.White,
                                cropRect.topLeft,
                                Offset(cropRect.left + guideLength, cropRect.top),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                cropRect.topLeft,
                                Offset(cropRect.left, cropRect.top + guideLength),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropRect.right, cropRect.top),
                                Offset(cropRect.right - guideLength, cropRect.top),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropRect.right, cropRect.top),
                                Offset(cropRect.right, cropRect.top + guideLength),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropRect.left, cropRect.bottom),
                                Offset(cropRect.left + guideLength, cropRect.bottom),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropRect.left, cropRect.bottom),
                                Offset(cropRect.left, cropRect.bottom - guideLength),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropRect.right, cropRect.bottom),
                                Offset(cropRect.right - guideLength, cropRect.bottom),
                                strokeWidth = guideStroke.width,
                            )
                            drawLine(
                                Color.White,
                                Offset(cropRect.right, cropRect.bottom),
                                Offset(cropRect.right, cropRect.bottom - guideLength),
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

                CropPresetBar(
                    selectedPreset = selectedPreset,
                    onPresetSelected = { preset ->
                        selectedPreset = preset
                        sourceImage?.let { image ->
                            offset = clampOffset(Offset.Zero, image, viewportSize, zoom, preset)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.3f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "预览",
                    style = MaterialTheme.typography.titleMedium,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(selectedPreset.resolveRatio(sourceImage))
                        .clip(RoundedCornerShape(PreviewCornerRadius))
                        .background(Color(0xFFF3F4F6))
                        .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(PreviewCornerRadius)),
                ) {
                    liveCropPreview?.let { image ->
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawImage(
                                image = image,
                                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            )
                        }
                    } ?: run {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center,
                        ) {
                            Text(
                                text = "裁剪结果",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF8B8190),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SelectImageButton(
                        onClick = {
                            chooseImageFile()?.let { file ->
                                runCatching {
                                    ImageIO.read(file)
                                }.getOrNull()?.let { image ->
                                    resetTransform(image)
                                    sourceFileName = file.name
                                    sourceFilePath = file.absolutePath
                                    statusText = "已加载图片：${file.name}"
                                }
                            }
                        },
                        modifier = Modifier.padding(end = 12.dp),
                    )

                    ResetImageButton(
                        onClick = {
                            val image = sourceImage ?: return@ResetImageButton
                            offset = Offset.Zero
                            zoom = 1f
                            croppedImage = null
                            cropPreview = null
                            statusText = "已重置选区"
                            previewImage = image.toImageBitmap()
                        },
                        enabled = sourceImage != null,
                        modifier = Modifier.padding(end = 12.dp),
                    )

                    SaveImageButton(
                        onClick = {
                            val image = liveCroppedImage ?: return@SaveImageButton
                            val isCompressed = compressionQuality < 100
                            val output = buildOutputFile(
                                sourceFilePath = sourceFilePath,
                                sourceFileName = sourceFileName,
                                preset = selectedPreset,
                                compressionQuality = compressionQuality,
                            )
                            saveCroppedImage(
                                image = image,
                                output = output,
                                compressionQuality = compressionQuality,
                                compressionMaxSize = compressionMaxSize,
                            )
                            statusText = if (isCompressed) {
                                "已按 $compressionQuality% 质量、${compressionMaxSize}px 尺寸压缩并保存到：${output.absolutePath}"
                            } else {
                                "已保存到：${output.absolutePath}"
                            }
                        },
                        enabled = liveCroppedImage != null,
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
                        MobileStyleSlider(
                            value = zoom,
                            onValueChange = {
                                zoom = it
                                sourceImage?.let { currentImage ->
                                    offset = clampOffset(offset, currentImage, viewportSize, zoom, selectedPreset)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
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

private fun baseScale(
    imageWidth: Int,
    imageHeight: Int,
    cropRect: Rect,
): Float {
    if (cropRect.width <= 0f || cropRect.height <= 0f) return 1f
    return max(
        cropRect.width / imageWidth.toFloat(),
        cropRect.height / imageHeight.toFloat(),
    )
}

private fun clampOffset(
    candidate: Offset,
    image: BufferedImage,
    viewportSize: IntSize,
    zoom: Float,
    preset: CropPreset,
): Offset {
    if (viewportSize.width == 0 || viewportSize.height == 0) return Offset.Zero
    val cropRect = cropRectFor(viewportSize, preset, image)

    val scale = baseScale(image.width, image.height, cropRect) * zoom
    val scaledWidth = image.width * scale
    val scaledHeight = image.height * scale
    val maxX = max(0f, (scaledWidth - cropRect.width) / 2f)
    val maxY = max(0f, (scaledHeight - cropRect.height) / 2f)

    return Offset(
        x = candidate.x.coerceIn(-maxX, maxX),
        y = candidate.y.coerceIn(-maxY, maxY),
    )
}

private fun cropImage(
    image: BufferedImage,
    viewportSize: IntSize,
    zoom: Float,
    offset: Offset,
    preset: CropPreset,
): BufferedImage? {
    if (viewportSize.width == 0 || viewportSize.height == 0) return null
    val cropRect = cropRectFor(viewportSize, preset, image)

    val scale = baseScale(image.width, image.height, cropRect) * zoom
    val scaledWidth = image.width * scale
    val scaledHeight = image.height * scale
    val left = (viewportSize.width - scaledWidth) / 2f + offset.x
    val top = (viewportSize.height - scaledHeight) / 2f + offset.y

    val cropX = ((cropRect.left - left) / scale).roundToInt().coerceIn(0, image.width - 1)
    val cropY = ((cropRect.top - top) / scale).roundToInt().coerceIn(0, image.height - 1)
    val cropWidth = min((cropRect.width / scale).roundToInt(), image.width - cropX).coerceAtLeast(1)
    val cropHeight = min((cropRect.height / scale).roundToInt(), image.height - cropY).coerceAtLeast(1)

    return image.getSubimage(cropX, cropY, cropWidth, cropHeight)
}

private fun cropRectFor(
    viewportSize: IntSize,
    preset: CropPreset,
    image: BufferedImage?,
): Rect {
    val horizontalPadding = 0f
    val verticalPadding = viewportSize.height * 0.04f
    val availableWidth = (viewportSize.width - horizontalPadding * 2f).coerceAtLeast(1f)
    val availableHeight = (viewportSize.height - verticalPadding * 2f).coerceAtLeast(1f)
    val ratio = preset.resolveRatio(image)
    var cropWidth = availableWidth
    var cropHeight = cropWidth / ratio
    if (cropHeight > availableHeight) {
        cropHeight = availableHeight
        cropWidth = cropHeight * ratio
    }
    val left = (viewportSize.width - cropWidth) / 2f
    val top = (viewportSize.height - cropHeight) / 2f
    return Rect(left, top, left + cropWidth, top + cropHeight)
}

private fun BufferedImage.toImageBitmap(): ImageBitmap {
    return toComposeImageBitmap()
}

private fun buildOutputFileName(sourceFileName: String?, preset: CropPreset): String {
    return buildOutputFileName(sourceFileName, preset, compressionQuality = 100)
}

private fun buildOutputFileName(
    sourceFileName: String?,
    preset: CropPreset,
    compressionQuality: Int,
): String {
    val baseName = sourceFileName?.substringBeforeLast('.')?.ifBlank { "cropped-image" } ?: "cropped-image"
    val suffix = when (preset) {
        CropPreset.Original -> "original"
        CropPreset.Avatar -> "avatar"
        CropPreset.Comic -> "comic"
        CropPreset.Photo -> "photo"
        CropPreset.Banner -> "banner"
    }
    val isCompressed = compressionQuality < 100
    val compressionSuffix = if (isCompressed) "_compressed" else ""
    val extension = if (isCompressed) "jpg" else "png"
    return "${baseName}_${suffix}${compressionSuffix}.$extension"
}

private fun buildOutputFile(
    sourceFilePath: String?,
    sourceFileName: String?,
    preset: CropPreset,
    compressionQuality: Int,
): File {
    val sourceFile = sourceFilePath?.let(::File)
    val parentDir = sourceFile?.parentFile ?: File(System.getProperty("user.home"))
    return File(parentDir, buildOutputFileName(sourceFileName, preset, compressionQuality))
}

private fun saveCroppedImage(
    image: BufferedImage,
    output: File,
    compressionQuality: Int,
    compressionMaxSize: Int,
) {
    if (compressionQuality >= 100) {
        ImageIO.write(image, "png", output)
        return
    }

    val resizedImage = resizeForCompression(image, compressionMaxSize)

    val writer = ImageIO.getImageWritersByFormatName("jpeg").asSequence().firstOrNull()
    if (writer == null) {
        ImageIO.write(toJpegCompatibleImage(resizedImage), "jpg", output)
        return
    }

    try {
        FileImageOutputStream(output).use { stream ->
            writer.output = stream
            val writeParam = writer.defaultWriteParam.apply {
                compressionMode = ImageWriteParam.MODE_EXPLICIT
                this.compressionQuality = (compressionQuality / 100f).coerceIn(0.4f, 0.99f)
            }
            writer.write(null, IIOImage(toJpegCompatibleImage(resizedImage), null, null), writeParam)
        }
    } catch (_: Exception) {
        ImageIO.write(image, "png", output)
    } finally {
        writer.dispose()
    }
}

private fun resizeForCompression(
    image: BufferedImage,
    maxSize: Int,
): BufferedImage {
    val currentMaxEdge = max(image.width, image.height)
    if (currentMaxEdge <= maxSize) {
        return image
    }

    val scale = maxSize / currentMaxEdge.toFloat()
    val targetWidth = (image.width * scale).roundToInt().coerceAtLeast(1)
    val targetHeight = (image.height * scale).roundToInt().coerceAtLeast(1)
    val resized = BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB)
    val graphics = resized.createGraphics()
    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
    graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
    graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    graphics.drawImage(image, 0, 0, targetWidth, targetHeight, null)
    graphics.dispose()
    return resized
}

private fun toJpegCompatibleImage(image: BufferedImage): BufferedImage {
    if (image.type == BufferedImage.TYPE_INT_RGB) {
        return image
    }

    val converted = BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_RGB)
    val graphics: Graphics2D = converted.createGraphics()
    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
    graphics.color = java.awt.Color.WHITE
    graphics.fillRect(0, 0, image.width, image.height)
    graphics.drawImage(image, 0, 0, null)
    graphics.dispose()
    return converted
}

@Composable
private fun CropPresetBar(
    selectedPreset: CropPreset,
    onPresetSelected: (CropPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CropPreset.entries.forEach { preset ->
            val selected = preset == selectedPreset
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surface,
                    )
                    .border(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(12.dp),
                    )
                    .clickable { onPresetSelected(preset) }
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileStyleSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 1f..4f,
    valueLabel: String = "${"%.1f".format(value)}x",
    steps: Int = 0,
    labelWidth: Dp = 56.dp,
    showTicksOnTrack: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {

            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                modifier = Modifier.weight(1f),
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color.White, RoundedCornerShape(999.dp))
                            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(999.dp)),
                    )
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(8.dp),
                        drawStopIndicator = null,
                        thumbTrackGapSize = 0.dp,
                        colors = SliderDefaults.colors(
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            activeTickColor = if (showTicksOnTrack) {
                                Color.White
                            } else {
                                Color.Transparent
                            },
                            inactiveTickColor = if (showTicksOnTrack) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
                            } else {
                                Color.Transparent
                            },
                        ),
                    )
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                ),
            )

            Text(
                text = valueLabel,
                modifier = Modifier.width(labelWidth),
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
            )
        }
    }
}
