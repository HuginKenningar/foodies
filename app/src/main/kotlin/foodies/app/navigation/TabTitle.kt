package foodies.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun TabTitle(tab: Tab, modifier: Modifier = Modifier.padding(horizontal = 16.dp)) {
    Text(
        text = stringResource(tab.title),
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.padding(vertical = 16.dp).semantics { heading() },
    )
}
