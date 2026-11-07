package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.AccessAlarm
import com.maxrave.simpmusic.ui.icon.AutoGraph
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.Insights
import com.maxrave.simpmusic.ui.icon.QueueMusic
import com.maxrave.simpmusic.ui.icon.Sensors
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Speed
import com.maxrave.simpmusic.ui.icon.ThumbDown
import com.maxrave.simpmusic.ui.icon.ThumbUp
import com.maxrave.simpmusic.ui.icon.TrendingUp
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_COMMUTE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_ENERGIZE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_FEEL_GOOD
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_FOCUS
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_PARTY
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_RELAX
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_ROMANCE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_SAD
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_SLEEP
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_WORKOUT
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.all
import simpmusic.composeapp.generated.resources.commute
import simpmusic.composeapp.generated.resources.energize
import simpmusic.composeapp.generated.resources.feel_good
import simpmusic.composeapp.generated.resources.focus
import simpmusic.composeapp.generated.resources.party
import simpmusic.composeapp.generated.resources.relax
import simpmusic.composeapp.generated.resources.romance
import simpmusic.composeapp.generated.resources.sad
import simpmusic.composeapp.generated.resources.sleep
import simpmusic.composeapp.generated.resources.workout

/**
 * Mood / Moment category configuration for Material 3 Expressive Home Button Group.
 */
data class HomeMoodCategory(
    val id: String,
    val stringRes: StringResource,
    val param: String?,
    val icon: ImageVector,
)

val HomeMoodCategories: List<HomeMoodCategory> = listOf(
    HomeMoodCategory("all", Res.string.all, null, SimpIcons.AutoGraph),
    HomeMoodCategory("relax", Res.string.relax, HOME_PARAMS_RELAX, SimpIcons.GraphicEq),
    HomeMoodCategory("sleep", Res.string.sleep, HOME_PARAMS_SLEEP, SimpIcons.AccessAlarm),
    HomeMoodCategory("energize", Res.string.energize, HOME_PARAMS_ENERGIZE, SimpIcons.Speed),
    HomeMoodCategory("sad", Res.string.sad, HOME_PARAMS_SAD, SimpIcons.ThumbDown),
    HomeMoodCategory("romance", Res.string.romance, HOME_PARAMS_ROMANCE, SimpIcons.Favorite),
    HomeMoodCategory("feel_good", Res.string.feel_good, HOME_PARAMS_FEEL_GOOD, SimpIcons.ThumbUp),
    HomeMoodCategory("workout", Res.string.workout, HOME_PARAMS_WORKOUT, SimpIcons.TrendingUp),
    HomeMoodCategory("party", Res.string.party, HOME_PARAMS_PARTY, SimpIcons.QueueMusic),
    HomeMoodCategory("commute", Res.string.commute, HOME_PARAMS_COMMUTE, SimpIcons.Sensors),
    HomeMoodCategory("focus", Res.string.focus, HOME_PARAMS_FOCUS, SimpIcons.Insights),
)

/**
 * Home discovery filters. Native Material chips own selection, focus and press feedback.
 */
@Composable
fun ExpressiveHomeButtonGroup(
    selectedParam: String?,
    isLoading: Boolean,
    onSelectParam: (String?) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeMoodCategories.forEach { category ->
            val isSelected = category.param == selectedParam
            FilterChip(
                selected = isSelected,
                onClick = {
                    val newParam = if (isSelected && category.param != null) null else category.param
                    onSelectParam(newParam)
                },
                label = { Text(stringResource(category.stringRes), style = typo().labelMedium) },
                leadingIcon = {
                    if (isSelected && isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = if (isSelected) SimpIcons.Check else category.icon,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
}
