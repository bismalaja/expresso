package al.expresso.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import al.expresso.app.ui.ExpressoApp
import al.expresso.app.ui.theme.ExpressoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ExpressoApplication).container
        setContent {
            ExpressoTheme {
                ExpressoApp(container)
            }
        }
    }
}
