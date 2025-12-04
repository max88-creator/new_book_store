package com.example.newestbookstore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.newestbookstore.ui.theme.NewestBookStoreTheme
import com.example.newestbookstore.ui.theme.add_book_screen.AddBookScreen
import com.example.newestbookstore.ui.theme.data.AddScreenObject
import com.example.newestbookstore.ui.theme.login.LoginScreen
import com.example.newestbookstore.ui.theme.login.data.LoginScreenObject
import com.example.newestbookstore.ui.theme.login.data.MainScreenDataObject
import com.example.newestbookstore.ui.theme.main_screen.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NewestBookStoreTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = LoginScreenObject
                ) {
                    composable<LoginScreenObject> {
                        LoginScreen { navData ->
                            navController.navigate(navData)
                        }
                    }

                    composable<MainScreenDataObject> { navEntry ->
                        val navData = navEntry.toRoute<MainScreenDataObject>()
                        MainScreen(
                            navData,
                            onBookEditClick = { book ->
                                navController.navigate(
                                    AddScreenObject(
                                        key = book.key,
                                        title = book.title,
                                        description = book.description,
                                        price = book.price,
                                        category = book.category,
                                        imageUrl = book.imageUrl
                                    )
                                )
                            }) {
                            navController.navigate(AddScreenObject())
                        }
                    }

                    composable<AddScreenObject> { navEntry ->
                     val navData = navEntry.toRoute<AddScreenObject>()
                        AddBookScreen(navData)
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NewestBookStoreTheme {
        Greeting("Android")
    }
}