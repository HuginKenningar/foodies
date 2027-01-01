package foodies.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import foodies.app.navigation.FoodiesApp
import foodies.designsystem.theme.FoodiesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as FoodiesApplication).container
        setContent { FoodiesTheme { FoodiesApp(container) } }
    }
}
