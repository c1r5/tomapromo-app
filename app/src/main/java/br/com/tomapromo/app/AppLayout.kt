package br.com.tomapromo.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.tomapromo.app.ui.home.HomeScreen
import br.com.tomapromo.app.ui.home.HomeScreenViewModel
import br.com.tomapromo.app.ui.search.SearchScreen
import br.com.tomapromo.app.ui.search.SearchScreenViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppLayout() {
    val navController = rememberNavController()
    val homeViewModel: HomeScreenViewModel = koinViewModel()
    val searchViewModel: SearchScreenViewModel = koinViewModel()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onSearchClick = { navController.navigate("search") },
                vm = homeViewModel
            )
        }
        composable("search") {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onProductSelected = { navController.popBackStack() },
                vm = searchViewModel
            )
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
