package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.extension.shimmer
import com.maxrave.simpmusic.ui.component.expressive.ShapeTables
import com.maxrave.simpmusic.ui.theme.LocalAppColors

@Composable
fun HomeItemShimmer() {
    Column {
        Box(
            Modifier
                .width(150.dp)
                .height(36.dp)
                .padding(vertical = 8.dp)
                .background(
                    color = LocalAppColors.current.shimmerBackground,
                ).clip(RoundedCornerShape(10))
                .shimmer(),
        )
        LazyRow(userScrollEnabled = false) {
            items(10) {
                PlaylistShimmer()
            }
        }
    }
}

@Composable
fun PlaylistShimmer() {
    Column(
        Modifier
            .height(270.dp)
            .padding(10.dp),
    ) {
        Box(
            Modifier
                .size(160.dp)
                .clip(
                    RoundedCornerShape(10),
                ).background(
                    color = LocalAppColors.current.shimmerBackground,
                ).shimmer(),
        )
        Spacer(modifier = Modifier.size(10.dp))
        Box(
            Modifier
                .width(130.dp)
                .height(18.dp)
                .clip(
                    RoundedCornerShape(10),
                ).background(
                    color = LocalAppColors.current.shimmerBackground,
                ).shimmer(),
        )
        Spacer(modifier = Modifier.size(10.dp))
        Box(
            Modifier
                .width(130.dp)
                .height(18.dp)
                .clip(
                    RoundedCornerShape(10),
                ).background(
                    color = LocalAppColors.current.shimmerBackground,
                ).shimmer(),
        )
    }
}

@Composable
fun QuickPicksShimmer() {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 600.dp) 2 else 1
        val tileHeight = 72.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier
                    .width(150.dp)
                    .height(36.dp)
                    .padding(vertical = 8.dp)
                    .background(LocalAppColors.current.shimmerBackground)
                    .clip(RoundedCornerShape(10))
                    .shimmer(),
            )
            repeat(4 / columns) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(columns) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(tileHeight)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LocalAppColors.current.shimmerBackground)
                                .shimmer(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeShimmer() {
    LazyColumn(
        modifier = Modifier.padding(horizontal = 16.dp),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = when {
                    maxWidth >= 1000.dp -> 6
                    maxWidth >= 600.dp -> 3
                    else -> 2
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(6 / columns) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(columns) { HomePlaceholder(Modifier.weight(1f).height(60.dp)) }
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HomePlaceholder(Modifier.width(172.dp).height(28.dp))
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val coverWidth = homeShelfItemWidth(maxWidth + 32.dp) - 16.dp
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        userScrollEnabled = false,
                    ) {
                        items(8) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HomePlaceholder(Modifier.size(coverWidth))
                                HomePlaceholder(Modifier.width(coverWidth * 0.8f).height(16.dp))
                                HomePlaceholder(Modifier.width(coverWidth * 0.6f).height(12.dp))
                            }
                        }
                    }
                }
            }
        }
        item { QuickPicksShimmer() }
    }
}

@Composable
private fun HomePlaceholder(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(18.dp)).background(LocalAppColors.current.shimmerBackground).shimmer())
}

@Composable
fun ShimmerSearchItem(
    index: Int = 0,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shimmerColor = colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)
    val cardBackground = colorScheme.surfaceContainerLow

    // Natural alternating widths so skeleton list looks organic and dynamic
    val titleWidthPercent = when (index % 4) {
        0 -> 0.72f
        1 -> 0.58f
        2 -> 0.85f
        else -> 0.65f
    }
    val subtitleWidthPercent = when (index % 3) {
        0 -> 0.45f
        1 -> 0.55f
        else -> 0.38f
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Thumbnail shimmer (rounded 12dp or circle if artist-like)
        val isCircle = index % 5 == 3
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(if (isCircle) CircleShape else RoundedCornerShape(12.dp))
                .background(shimmerColor)
                .shimmer()
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Text & Badge skeleton content
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            // Title placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth(titleWidthPercent)
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(shimmerColor)
                    .shimmer()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth(subtitleWidthPercent)
                    .height(13.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerColor)
                    .shimmer()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category badge placeholder pill
            Box(
                modifier = Modifier
                    .width(46.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerColor.copy(alpha = 0.5f))
                    .shimmer()
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Trailing placeholder action (Play / More)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(shimmerColor.copy(alpha = 0.35f))
                .shimmer()
        )
    }
}

@Composable
fun MoodCategoryCardShimmer(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val placeholder = colors.surfaceContainerHighest
    Row(
        modifier = modifier.fillMaxWidth()
            .clip(MoodCardShape)
            .background(colors.surfaceContainerLow)
            .shimmer()
            .heightIn(min = 96.dp)
            .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(0.56f).padding(end = 8.dp)) {
            Box(Modifier.fillMaxWidth().height(14.dp).background(placeholder, CircleShape))
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth(0.6f).height(12.dp).background(placeholder, CircleShape))
        }
        Box(
            Modifier.weight(0.44f, fill = false).widthIn(max = 76.dp).aspectRatio(1f)
                .background(placeholder, ShapeTables.CookieShape),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ShimmerSearchItemPreview() {
    ShimmerSearchItem()
}
