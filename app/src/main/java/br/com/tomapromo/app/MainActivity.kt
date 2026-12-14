package br.com.tomapromo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.tomapromo.app.ui.home.HomeScreen
import br.com.tomapromo.app.ui.theme.TomapromoAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TomapromoAppTheme {
                AppLayout()
            }
        }
    }
}

@Composable
fun AppLayout() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen()
        }
//        composable("details/{itemId}") { backStackEntry ->
//            val itemId = backStackEntry.arguments?.getString("itemId")
//            DetailScreen(itemId = itemId)
//        }
    }

}

@Preview(showBackground = true)
@Composable
fun AppLayoutPreview() {
    AppLayout()
}
