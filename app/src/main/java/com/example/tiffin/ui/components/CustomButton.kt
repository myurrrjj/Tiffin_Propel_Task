package com.example.tiffin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class ButtonStyle { Primary, Tonal, Outline, Quiet }

@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    heft: Heft = Heft.Medium,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val scheme = MaterialTheme.colorScheme
    val background = when (style) {
        ButtonStyle.Primary -> scheme.primary
        ButtonStyle.Tonal -> scheme.secondaryContainer
        ButtonStyle.Outline -> Color.Transparent
        ButtonStyle.Quiet -> Color.Transparent
    }
    val content = when (style) {
        ButtonStyle.Primary -> scheme.onPrimary
        ButtonStyle.Tonal -> scheme.onSecondaryContainer
        ButtonStyle.Outline -> scheme.onSurface
        ButtonStyle.Quiet -> scheme.primary
    }
    val shape = RoundedCornerShape(50)
    Surface(
        modifier = modifier.clip(shape).tactile(heft = heft, enabled = enabled, onClick = onClick),
        shape = shape,
        color = if (enabled) background else scheme.surfaceContainerHighest,
        contentColor = if (enabled) content else scheme.onSurfaceVariant,
        border = if (style == ButtonStyle.Outline) {
            BorderStroke(1.5.dp, if (enabled) scheme.outline else scheme.outlineVariant)
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = 28.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}