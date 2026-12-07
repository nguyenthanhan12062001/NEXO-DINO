package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.shadow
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

/**
 * Clean Minimal Editorial 2D surface panel with hairline borders and soft diffused depth.
 */
@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalNexoPalette.current.panel,
    borderColor: Color = LocalNexoPalette.current.border,
    shadowColor: Color = LocalNexoPalette.current.dark,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp,
    shadowOffset: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val palette = LocalNexoPalette.current
    Box(
        modifier = modifier
            .shadow(
                elevation = if (palette.isLight) shadowOffset else 8.dp,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = 0.16f),
                spotColor = shadowColor.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Crisp 2D editorial pill/rounded button with spring press scale and clean contrast.
 */
@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    containerColor: Color = LocalNexoPalette.current.primary,
    contentColor: Color = LocalNexoPalette.current.onPrimary,
    borderColor: Color = LocalNexoPalette.current.primary,
    shadowColor: Color = LocalNexoPalette.current.primaryDark,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    fontSizeSp: Int = 14,
    cornerRadius: Dp = 12.dp
) {
    val palette = LocalNexoPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.965f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "btn_scale"
    )
    val effectiveContainer by animateColorAsState(
        targetValue = when {
            !enabled -> palette.disabledContainer
            isPressed -> containerColor.copy(alpha = 0.88f)
            else -> containerColor
        },
        label = "btn_bg"
    )
    val effectiveContent = if (!enabled) palette.textMuted else contentColor
    val effectiveBorder = if (!enabled) palette.border else borderColor.copy(alpha = 0.72f)
    val shape = RoundedCornerShape(cornerRadius)
    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier

    Box(
        modifier = modifier
            .then(tagMod)
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled && !isPressed) 3.dp else 0.dp,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = 0.25f),
                spotColor = shadowColor.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(effectiveContainer)
            .border(1.dp, effectiveBorder, shape)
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
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Editorial floating icon rail item with crisp 48dp hit area and subtle hairline outline.
 */
@Composable
fun PixelIconSquareButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    containerColor: Color = LocalNexoPalette.current.panel.copy(alpha = 0.9f),
    iconTint: Color = LocalNexoPalette.current.textPrimary,
    borderColor: Color = LocalNexoPalette.current.border
) {
    val palette = LocalNexoPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "sq_scale"
    )
    val shape = RoundedCornerShape(12.dp)
    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .then(tagMod)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (isPressed) containerColor.copy(alpha = 0.72f) else containerColor)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EditorialIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    containerColor: Color = LocalNexoPalette.current.panel.copy(alpha = 0.9f),
    iconTint: Color = LocalNexoPalette.current.textPrimary,
    borderColor: Color = LocalNexoPalette.current.border,
    shapeRadius: Dp = 12.dp
) {
    val shape = RoundedCornerShape(shapeRadius)
    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier
    Box(
        modifier = modifier
            .then(tagMod)
            .size(48.dp)
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun EditorialPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalNexoPalette.current.primary.copy(alpha = 0.14f),
    borderColor: Color = LocalNexoPalette.current.primary.copy(alpha = 0.45f),
    textColor: Color = LocalNexoPalette.current.primary,
    icon: ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
        animationSpec = spring(stiffness = 650f),
        label = "switch_thumb"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.primary else palette.disabledContainer,
        label = "switch_track"
    )
    val thumbColor = if (checked) palette.onPrimary else palette.textMuted
    val borderColor = if (checked) palette.primary else palette.border
    val tagMod = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier

    Box(
        modifier = modifier
            .then(tagMod)
            .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(1.dp, borderColor, CircleShape)
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = (24 * thumbOffset).dp)
                    .size(20.dp)
                    .clip(CircleShape)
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
            inactiveTrackColor = palette.disabledContainer
        )
    )
}
