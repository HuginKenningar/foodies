package foodies.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foodies.app.R
import foodies.app.common.LocalShowsNutrition
import foodies.app.common.Note
import foodies.app.common.amountText
import foodies.app.common.label
import foodies.app.common.shortDateText
import foodies.app.scan.PhotoTaker
import foodies.data.DataContainer
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesCard
import foodies.designsystem.component.FoodiesListItem
import foodies.domain.label.LabelReader
import foodies.domain.label.Photo
import foodies.domain.pantry.PantryItem
import foodies.domain.product.ProductCatalog
import foodies.presentation.home.PantryViewModel
import foodies.presentation.home.ScanStep
import foodies.presentation.home.ScanViewModel
import foodies.presentation.home.TableStep
import foodies.presentation.home.TableViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun PantryRoute(
    container: DataContainer,
    catalog: ProductCatalog = container.productCatalog,
    reader: LabelReader = container.labelReader,
    camera: @Composable (String, (Photo?) -> Unit) -> Unit = { button, onPhoto -> PhotoTaker(button, onPhoto) },
) {
    val viewModel = viewModel { PantryViewModel(container.pantry, container.foods, container.products) }
    val skipsNutrition = !LocalShowsNutrition.current
    val scan = viewModel(key = "scan $skipsNutrition") { ScanViewModel(container.products, catalog, container.foods, skipsNutrition) }
    val step by scan.step.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = SectionPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "scan") {
            FoodiesButton(stringResource(R.string.scan_product), scan::start, Modifier.fillMaxWidth())
        }
        item(key = "add") { SecondaryButton(R.string.add_to_pantry) { viewModel.search("") } }
        if (state.items.isEmpty()) item(key = "empty") { Note(stringResource(R.string.empty_pantry)) }
        items(state.items, key = { it.id }) { item ->
            FoodiesCard { PantryRow(item, state.today) { viewModel.edit(item) } }
        }
    }
    val table = viewModel { TableViewModel(reader) }
    val tableStep by table.step.collectAsStateWithLifecycle()
    if (tableStep == null) PantrySheets(state, viewModel, table::start)
    tableStep?.let { TableSheet(it, table, camera) }
    step?.let { ScanSheets(it, scan, container.foods) }
    LaunchedEffect(step) {
        (step as? ScanStep.Ready)?.let {
            viewModel.open(it.editor)
            scan.close()
        }
    }
    LaunchedEffect(tableStep) {
        (tableStep as? TableStep.Done)?.let { done ->
            viewModel.change { fill(done.nutrients) }
            table.close()
        }
    }
}

@Composable
private fun PantryRow(item: PantryItem, today: LocalDate, onClick: () -> Unit) {
    val expiry = expiryText(item, today)
    val place = stringResource(item.place.label)
    FoodiesListItem(
        title = item.name,
        onClick = onClick,
        detail = listOfNotNull(expiry, place).joinToString(" · "),
        value = if (item.isUsedUp) null else amountText(item.amount, item.food.unit),
    )
}

@Composable
private fun expiryText(item: PantryItem, today: LocalDate): String? {
    if (item.isUsedUp) return stringResource(R.string.used_up)
    val date = item.expiresOn ?: return null
    val days = ChronoUnit.DAYS.between(today, date).toInt()
    return when {
        days < 0 -> stringResource(R.string.expired, shortDateText(date))
        days == 0 -> stringResource(R.string.expires_today)
        item.expiresSoon(today) -> pluralStringResource(R.plurals.expires_in, days, days)
        else -> stringResource(R.string.expires_on, shortDateText(date))
    }
}
