package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.theme.typo

@Composable
fun SettingItem(
    title: String = "Title",
    subtitle: String = "Subtitle",
    smallSubtitle: Boolean = false,
    isEnable: Boolean = true,
    onClick: (() -> Unit)? = null,
    switch: Pair<Boolean, ((Boolean) -> Unit)>? = null,
    otherView: @Composable (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val rowToggle = switch != null && onClick == null && otherView == null
    val selected = switch?.first == true && isEnable
    val container by animateColorAsState(
        if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
        label = "Setting selection",
    )
    val foreground = if (selected) colors.onSecondaryContainer else colors.onSurface
    val interaction = when {
        rowToggle && switch != null -> Modifier.toggleable(
            value = switch.first,
            enabled = isEnable,
            role = Role.Switch,
            onValueChange = switch.second,
        )
        onClick != null -> Modifier.clickable(enabled = isEnable, onClick = onClick)
        else -> Modifier
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .then(interaction),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo().titleMedium,
                    color = foreground.copy(alpha = if (isEnable) 1f else 0.38f),
                )
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = if (smallSubtitle) typo().bodySmall else typo().bodyMedium,
                        color = when {
                            !isEnable -> colors.onSurface.copy(alpha = 0.38f)
                            selected -> colors.onSecondaryContainer.copy(alpha = 0.85f)
                            else -> colors.onSurfaceVariant
                        },
                    )
                }
                otherView?.let {
                    Spacer(Modifier.height(16.dp))
                    it()
                }
            }
            if (switch != null) {
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = switch.first,
                    onCheckedChange = if (rowToggle) null else switch.second,
                    enabled = isEnable,
                )
            }
        }
    }
}
