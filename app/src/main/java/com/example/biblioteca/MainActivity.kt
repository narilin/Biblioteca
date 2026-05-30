package com.example.biblioteca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.biblioteca.ui.screens.BookDetailScreen
import com.example.biblioteca.ui.screens.BookListScreen
import com.example.biblioteca.ui.screens.ConfirmationScreen
import com.example.biblioteca.ui.screens.HomeScreen
import com.example.biblioteca.ui.screens.MyReservationsScreen
import com.example.biblioteca.ui.screens.ReservationDetailScreen
import com.example.biblioteca.ui.screens.RenewReservationScreen
import com.example.biblioteca.ui.screens.RenewalSuccessScreen
import com.example.biblioteca.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                LibraryAppNavigation()
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object BookList : Screen("book_list")
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: String) = "book_detail/$bookId"
    }
    object Confirmation : Screen("confirmation/{bookId}") {
        fun createRoute(bookId: String) = "confirmation/$bookId"
    }
    object MyReservations : Screen("my_reservations")
    object ReservationDetail : Screen("reservation_detail/{codigoReserva}?nombreLibro={nombreLibro}&fechaReserva={fechaReserva}") {
        fun createRoute(codigoReserva: String, nombreLibro: String, fechaReserva: String): String {
            val encodedName = java.net.URLEncoder.encode(nombreLibro, "UTF-8")
            val encodedDate = java.net.URLEncoder.encode(fechaReserva, "UTF-8")
            return "reservation_detail/$codigoReserva?nombreLibro=$encodedName&fechaReserva=$encodedDate"
        }
    }
    object RenewReservation : Screen("renew_reservation/{codigoReserva}") {
        fun createRoute(codigoReserva: String) = "renew_reservation/$codigoReserva"
    }
    object RenewalSuccess : Screen("renewal_success/{codigoReserva}?nuevaFecha={nuevaFecha}") {
        fun createRoute(codigoReserva: String, nuevaFecha: String): String {
            val encodedDate = java.net.URLEncoder.encode(nuevaFecha, "UTF-8")
            return "renewal_success/$codigoReserva?nuevaFecha=$encodedDate"
        }
    }
}

@Composable
fun LibraryAppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onViewBooksClick = {
                    navController.navigate(Screen.BookList.route)
                }
            )
        }

        composable(Screen.BookList.route) {
            BookListScreen(
                onBookClick = { bookId ->
                    navController.navigate(Screen.BookDetail.createRoute(bookId))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.BookDetail.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            BookDetailScreen(
                bookId = bookId,
                onReserveClick = { id ->
                    // Guardamos la reserva en memoria antes de navegar a la confirmación
                    val book = com.example.biblioteca.data.BookRepository.getBookById(id)
                    if (book != null) {
                        com.example.biblioteca.data.ReservationRepository.addReservation(book.id, book.title)
                    }
                    navController.navigate(Screen.Confirmation.createRoute(id))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Confirmation.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            ConfirmationScreen(
                bookId = bookId,
                onBackToHomeClick = {
                    navController.navigate(Screen.MyReservations.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        composable(Screen.MyReservations.route) {
            MyReservationsScreen(
                onViewReservationClick = { codigo ->
                    val reservation = com.example.biblioteca.data.ReservationRepository.getReservationByCode(codigo)
                    val nombreLibro = reservation?.bookTitle ?: ""
                    val fechaReserva = reservation?.reservationDate ?: ""
                    navController.navigate(
                        Screen.ReservationDetail.createRoute(codigo, nombreLibro, fechaReserva)
                    )
                }
            )
        }

        composable(
            route = Screen.ReservationDetail.route,
            arguments = listOf(
                navArgument("codigoReserva") { type = NavType.StringType },
                navArgument("nombreLibro") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("fechaReserva") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val codigoReserva = backStackEntry.arguments?.getString("codigoReserva") ?: ""
            val rawNombreLibro = backStackEntry.arguments?.getString("nombreLibro") ?: ""
            val rawFechaReserva = backStackEntry.arguments?.getString("fechaReserva") ?: ""

            val nombreLibro = try {
                java.net.URLDecoder.decode(rawNombreLibro, "UTF-8")
            } catch (e: Exception) {
                rawNombreLibro
            }

            val fechaReserva = try {
                java.net.URLDecoder.decode(rawFechaReserva, "UTF-8")
            } catch (e: Exception) {
                rawFechaReserva
            }

            ReservationDetailScreen(
                codigoReserva = codigoReserva,
                nombreLibro = nombreLibro,
                fechaReserva = fechaReserva,
                onRenovarClick = { codigo ->
                    navController.navigate(Screen.RenewReservation.createRoute(codigo))
                },
                onCancelarClick = { codigo ->
                    com.example.biblioteca.data.ReservationRepository.cancelReservation(codigo)
                    navController.popBackStack() // Volver a mis reservas
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.RenewReservation.route,
            arguments = listOf(
                navArgument("codigoReserva") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val codigoReserva = backStackEntry.arguments?.getString("codigoReserva") ?: ""

            RenewReservationScreen(
                codigoReserva = codigoReserva,
                onConfirmClick = { codigo, nuevaFecha ->
                    navController.navigate(Screen.RenewalSuccess.createRoute(codigo, nuevaFecha)) {
                        popUpTo(Screen.MyReservations.route) // Remove intermediate screens from backstack
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.RenewalSuccess.route,
            arguments = listOf(
                navArgument("codigoReserva") { type = NavType.StringType },
                navArgument("nuevaFecha") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val codigoReserva = backStackEntry.arguments?.getString("codigoReserva") ?: ""
            val rawNuevaFecha = backStackEntry.arguments?.getString("nuevaFecha") ?: ""

            val nuevaFecha = try {
                java.net.URLDecoder.decode(rawNuevaFecha, "UTF-8")
            } catch (e: Exception) {
                rawNuevaFecha
            }

            RenewalSuccessScreen(
                codigoReserva = codigoReserva,
                nuevaFecha = nuevaFecha,
                onBackToReservationsClick = {
                    navController.navigate(Screen.MyReservations.route) {
                        popUpTo(Screen.MyReservations.route) { inclusive = true }
                    }
                }
            )
        }
    }
}