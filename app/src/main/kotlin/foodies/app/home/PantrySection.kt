package foodies.app.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import foodies.app.R
import foodies.data.DataContainer

private enum class PantryShelf(val label: Int) { FOODS(R.string.pantry_foods), SUPPLIES(R.string.supplies) }

@Composable
fun PantrySection(container: DataContainer) {
    var shelf by rememberSaveable { mutableStateOf(PantryShelf.FOODS) }
    Column(Modifier.fillMaxSize()) {
        SectionChips(PantryShelf.entries, shelf, PantryShelf::label) { shelf = it }
        if (shelf == PantryShelf.FOODS) PantryRoute(container) else SuppliesRoute(container)
    }
}
