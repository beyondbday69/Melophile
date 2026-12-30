package com.maxrave.simpmusic.ui.component.expressive

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.Error
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.SimpIcons
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.artist_back
import simpmusic.composeapp.generated.resources.error_occurred
import simpmusic.composeapp.generated.resources.no_results_found
import simpmusic.composeapp.generated.resources.retry

@Composable
internal fun CollectionState(
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    message: String? = null,
    icon: ImageVector = if (onRetry == null) SimpIcons.LibraryMusic else SimpIcons.Error,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        ShapeIconContainer(
            icon = icon,
            shape = if (onRetry == null) ShapeTables.CookieShape else ShapeTables.FlowerShape,
            containerColor = if (onRetry == null) colors.secondaryContainer else colors.errorContainer,
            contentColor = if (onRetry == null) colors.onSecondaryContainer else colors.onErrorContainer,
            size = 64.dp,
            iconSize = 30.dp,
        )
        Text(
            message ?: stringResource(if (onRetry == null) Res.string.no_results_found else Res.string.error_occurred),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        if (onBack != null || onRetry != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onBack != null) TextButton(onClick = onBack) { Text(stringResource(Res.string.artist_back)) }
                if (onRetry != null) Button(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
            }
        }
    }
}
