package foodies.app.navigation

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import foodies.designsystem.theme.FoodiesTheme

private val LabelSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 12.sp, stepSize = 0.5.sp)

@Composable
fun FoodiesNavigationBar(tabs: List<Tab>, current: Tab, onSelect: (Tab) -> Unit) {
    val colors = FoodiesTheme.colors
    NavigationBar(containerColor = colors.card) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = tab == current,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon.drawable), contentDescription = null) },
                label = { Text(stringResource(tab.title), autoSize = LabelSize, softWrap = false, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimary,
                    indicatorColor = colors.primary,
                    selectedTextColor = colors.primary,
                    unselectedIconColor = colors.textSecondary,
                    unselectedTextColor = colors.textSecondary,
                ),
            )
        }
    }
}
