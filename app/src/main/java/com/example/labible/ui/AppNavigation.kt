package com.example.labible.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.labible.ui.screens.BooksScreen
import com.example.labible.ui.screens.ChaptersScreen
import com.example.labible.ui.screens.FavoritesScreen
import com.example.labible.ui.screens.HomeScreen
import com.example.labible.ui.screens.ReaderScreen
import com.example.labible.ui.screens.SearchScreen
import com.example.labible.ui.screens.SettingsScreen
import com.example.labible.viewmodel.BibleViewModel

@Composable
fun AppNavigation(vm: BibleViewModel) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") { HomeScreen(vm, nav) }
        composable(
            "books/{testament}",
            arguments = listOf(navArgument("testament") { type = NavType.StringType })
        ) { entry ->
            BooksScreen(vm, nav, entry.arguments?.getString("testament") ?: "OT")
        }
        composable(
            "chapters/{bookCode}",
            arguments = listOf(navArgument("bookCode") { type = NavType.StringType })
        ) { entry ->
            ChaptersScreen(vm, nav, entry.arguments?.getString("bookCode") ?: "GEN")
        }
        composable(
            "reader/{bookCode}/{chapter}",
            arguments = listOf(
                navArgument("bookCode") { type = NavType.StringType },
                navArgument("chapter") { type = NavType.IntType }
            )
        ) { entry ->
            ReaderScreen(
                vm,
                nav,
                entry.arguments?.getString("bookCode") ?: "GEN",
                entry.arguments?.getInt("chapter") ?: 1
            )
        }
        composable("search") { SearchScreen(vm, nav) }
        composable("favorites") { FavoritesScreen(vm, nav) }
        composable("settings") { SettingsScreen(vm, nav) }
    }
}
