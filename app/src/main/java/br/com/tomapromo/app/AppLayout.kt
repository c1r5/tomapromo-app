package br.com.tomapromo.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.tomapromo.app.ui.home.HomeScreen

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
