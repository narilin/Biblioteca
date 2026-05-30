package com.example.biblioteca.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Reservation(
    val reservationCode: String,
    val bookId: String,
    val bookTitle: String,
    val reservationDate: String,
    val status: String = "Activa" // "Activa" or "Cancelada"
)

object ReservationRepository {
    private val _reservations = MutableStateFlow<List<Reservation>>(
        listOf(
            Reservation(
                reservationCode = "RES-2026-001",
                bookId = "clean-code",
                bookTitle = "Clean Code",
                reservationDate = "15/06/2026",
                status = "Activa"
            )
        )
    )
    val reservations: StateFlow<List<Reservation>> = _reservations.asStateFlow()

    private var codeCounter = 2

    fun addReservation(bookId: String, bookTitle: String, reservationDate: String = "15/06/2026"): Reservation {
        // Check if there is already an active reservation for this book
        val existing = _reservations.value.find { it.bookId == bookId && it.status == "Activa" }
        if (existing != null) {
            return existing
        }

        val codeStr = "RES-2026-00" + codeCounter
        codeCounter++
        val newRes = Reservation(
            reservationCode = codeStr,
            bookId = bookId,
            bookTitle = bookTitle,
            reservationDate = reservationDate,
            status = "Activa"
        )
        _reservations.value = _reservations.value + newRes
        return newRes
    }

    fun getReservationByCode(code: String): Reservation? {
        return _reservations.value.find { it.reservationCode == code }
    }

    fun renewReservation(code: String, newDate: String) {
        _reservations.value = _reservations.value.map {
            if (it.reservationCode == code) {
                it.copy(reservationDate = newDate)
            } else {
                it
            }
        }
    }

    fun cancelReservation(code: String) {
        // The PDF says "Reserva Cancelada" arrow returning to "Mis Reservas"
        // Let's change the status to "Cancelada" or we can filter it out of active list if we prefer,
        // but keeping status = "Cancelada" is great for realism and displays inactive state.
        _reservations.value = _reservations.value.map {
            if (it.reservationCode == code) {
                it.copy(status = "Cancelada")
            } else {
                it
            }
        }
    }
}
