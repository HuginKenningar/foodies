package foodies.app.home

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import com.google.zxing.BarcodeFormat
import foodies.app.R
import foodies.app.common.Note
import foodies.app.scan.CameraReader
import foodies.app.scan.CameraTexts
import foodies.designsystem.component.FoodiesButton
import foodies.designsystem.component.FoodiesListItem
import foodies.designsystem.component.FoodiesSheet
import foodies.designsystem.component.FoodiesTextField
import foodies.designsystem.theme.FoodiesTheme
import foodies.domain.food.FoodRepository
import foodies.domain.product.ProductLookup
import foodies.presentation.home.ScanStep
import foodies.presentation.home.ScanViewModel

private const val MAX_RESULTS = 20
private val productFormats =
    listOf(BarcodeFormat.EAN_13, BarcodeFormat.EAN_8, BarcodeFormat.UPC_A, BarcodeFormat.ITF)

@Composable
fun ScanSheets(step: ScanStep, viewModel: ScanViewModel, foods: FoodRepository) {
    if (step is ScanStep.Ready) return
    FoodiesSheet(stringResource(R.string.scan_product), stringResource(R.string.close), viewModel::close, scrolls = true) {
        when (step) {
            is ScanStep.Reading -> Reading(step, viewModel)
            is ScanStep.Choosing -> Choosing(step, viewModel, foods)
            else -> Note(stringResource(R.string.searching_product))
        }
    }
}

@Composable
private fun ColumnScope.Reading(step: ScanStep.Reading, viewModel: ScanViewModel) {
    Note(stringResource(R.string.scan_privacy))
    CameraReader(
        formats = productFormats,
        texts = CameraTexts(stringResource(R.string.use_camera), stringResource(R.string.camera_denied_product)),
        onCode = viewModel::read,
    )
    Note(stringResource(R.string.scan_hint))
    FoodiesTextField(
        value = step.text,
        onValueChange = viewModel::changeText,
        label = stringResource(R.string.barcode),
        isNumeric = true,
        error = if (step.isWrong) stringResource(R.string.wrong_barcode) else null,
    )
    FoodiesButton(stringResource(R.string.search_product), viewModel::submit, Modifier.fillMaxWidth())
}

@Composable
private fun ColumnScope.Choosing(step: ScanStep.Choosing, viewModel: ScanViewModel, foods: FoodRepository) {
    Text(titleOf(step.lookup), style = MaterialTheme.typography.titleMedium)
    if (step.isCreating) {
        ProductFoodForm(step, foods, viewModel::choose)
    } else {
        FoodiesTextField(step.query, viewModel::search, stringResource(R.string.search_food))
        step.foods.take(MAX_RESULTS).forEach { food -> FoodiesListItem(food.name, { viewModel.choose(food) }) }
        SecondaryButton(R.string.create_from_product, viewModel::create)
    }
    if (step.label != null) ProductSource()
}

@Composable
private fun titleOf(lookup: ProductLookup): String = when (lookup) {
    is ProductLookup.Found -> stringResource(R.string.product_found, lookup.label.name)
    ProductLookup.Missing -> stringResource(R.string.product_missing)
    else -> stringResource(R.string.product_unavailable)
}

@Composable
private fun ProductSource() {
    val name = stringResource(R.string.open_food_facts)
    val text = stringResource(R.string.product_source, name)
    val style = SpanStyle(color = FoodiesTheme.colors.accent, textDecoration = TextDecoration.Underline)
    val link = LinkAnnotation.Url(stringResource(R.string.open_food_facts_url), TextLinkStyles(style))
    val linked = buildAnnotatedString {
        append(text)
        addLink(link, text.indexOf(name), text.indexOf(name) + name.length)
    }
    Text(linked, style = MaterialTheme.typography.bodyMedium, color = FoodiesTheme.colors.textSecondary)
}
