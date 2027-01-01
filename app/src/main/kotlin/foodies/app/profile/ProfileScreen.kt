package foodies.app.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import foodies.app.R
import foodies.app.navigation.Tab
import foodies.app.navigation.TabTitle
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem

@Composable
fun ProfileScreen(onOpenFoods: () -> Unit) {
    Column {
        TabTitle(Tab.PROFILE)
        FoodiesCard(Modifier.padding(horizontal = 16.dp)) {
            FoodiesListItem(
                title = stringResource(R.string.foods_and_prices),
                onClick = onOpenFoods,
                detail = stringResource(R.string.foods_and_prices_detail),
            )
        }
    }
}
