package foodies.app.common

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

class Permission(val isGranted: Boolean, val isDenied: Boolean, val request: () -> Unit)

@Composable
fun rememberPermission(name: String): Permission {
    val context = LocalContext.current
    var isGranted by remember { mutableStateOf(context.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED) }
    var wasAsked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        isGranted = granted
        wasAsked = true
    }
    return Permission(isGranted, isDenied = wasAsked && !isGranted) { launcher.launch(name) }
}
