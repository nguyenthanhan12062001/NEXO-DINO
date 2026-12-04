package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalNexoPalette

@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalNexoPalette.current.panel,
    borderColor: Color = LocalNexoPalette.current.border,
    shadowColor: Color = LocalNexoPalette.current.dark,
    cornerRadius: Dp = 10.dp,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .drawBehind {
                val off = shadowOffset.toPx()
                val r = cornerRadius.toPx()
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(off, off),
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    containerColor: Color = LocalNexoPalette.current.primary,
    contentColor: Color = LocalNexoPalette.current.onPrimary,
    borderColor: Color = LocalNexoPalette.current.primaryBright,
    shadowColor: Color = LocalNexoPalette.current.primaryDark,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    fontSizeSp: Int = 15
) {
    val palette = LocalNexoPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "btn_scale"
    )
    val effectiveContainer = when {
        !enabled -> palette.disabledContainer
        isPressed -> containerColor.copy(alpha = 0.86f)
        else -> containerColor
    }
    val effectiveContent = if (!enabled) palette.textMuted else contentColor
    val effectiveBorder = if (!enabled) palette.border else borderColor
    val effectiveShadow = if (!enabled) palette.dark else shadowColor
    val shape = RoundedCornerShape(8.dp)

    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier
    Box(
        modifier = modifier
            .then(tagMod)
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val off = if (isPressed && enabled) 2.dp.toPx() else 4.dp.toPx()
                val r = 8.dp.toPx()
                drawRoundRect(
                    color = effectiveShadow,
                    topLeft = Offset(0f, off),
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .offset(y = if (isPressed && enabled) 2.dp else 0.dp)
            .clip(shape)
            .background(effectiveContainer)
            .border(2.dp, effectiveBorder, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveContent,
                    modifier = Modifier.size((fontSizeSp + 4).dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = effectiveContent,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PixelIconSquareButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    containerColor: Color = LocalNexoPalette.current.panel,
    iconTint: Color = LocalNexoPalette.current.primary,
    borderColor: Color = LocalNexoPalette.current.border
) {
    val palette = LocalNexoPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "sq_scale"
    )
    val shape = RoundedCornerShape(10.dp)
    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .then(tagMod)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .drawBehind {
                    val off = if (isPressed) 1.dp.toPx() else 3.dp.toPx()
                    val r = 10.dp.toPx()
                    drawRoundRect(
                        color = palette.dark,
                        topLeft = Offset(0f, off),
                        size = size,
                        cornerRadius = CornerRadius(r, r)
                    )
                }
                .clip(shape)
                .background(if (isPressed) containerColor.copy(alpha = 0.85f) else containerColor)
                .border(2.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PixelSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val palette = LocalNexoPalette.current
    val thumbOffset by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(stiffness = 600f),
        label = "switch_thumb"
    )
    val trackColor = if (checked) palette.success else palette.dark
    val borderColor = if (checked) palette.primaryBright else palette.border
    val thumbColor = if (checked) palette.onSuccess else palette.textMuted
    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier

    Box(
        modifier = modifier
            .then(tagMod)
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(trackColor)
                .border(2.dp, borderColor, RoundedCornerShape(6.dp))
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = (28 * thumbOffset).dp)
                    .size(width = 20.dp, height = 18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(thumbColor)
            )
        }
    }
}

@Composable
fun PixelSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier
) {
    val palette = LocalNexoPalette.current
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier.fillMaxWidth(),
        colors = SliderDefaults.colors(
            thumbColor = palette.primary,
            activeTrackColor = palette.primary,
            inactiveTrackColor = palette.dark
        )
    )
}
