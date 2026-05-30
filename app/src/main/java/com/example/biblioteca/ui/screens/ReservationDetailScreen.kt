package com.example.biblioteca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biblioteca.data.BookRepository
import com.example.biblioteca.data.ReservationRepository
import com.example.biblioteca.ui.components.CustomButton

@Composable
fun ArgumentsReceivedBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFE8F5E9)) // Light green background
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color(0xFF2E7D32),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Argumentos recibidos",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationDetailScreen(
    codigoReserva: String,
    nombreLibro: String,
    fechaReserva: String,
    onRenovarClick: (String) -> Unit, // passes reservation code
    onCancelarClick: (String) -> Unit, // passes reservation code to cancel
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Search the matching reservation logic
    val reservation = ReservationRepository.getReservationByCode(codigoReserva)
    val book = reservation?.let { BookRepository.getBookById(it.bookId) }
        ?: BookRepository.books.firstOrNull { it.title.equals(nombreLibro, ignoreCase = true) }
        ?: BookRepository.books.first()

    val bookColor = Color(android.graphics.Color.parseColor(book.colorHex))

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("reservation_detail_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detalle de Reserva",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver atras"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Main fields container
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                ArgumentsReceivedBadge()

                Spacer(modifier = Modifier.height(24.dp))

                // Beautiful styled horizontal/split info card matching slide 2 layout
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Column: Mini book covers with Spine effect
                        Card(
                            modifier = Modifier
                                .width(85.dp)
                                .height(125.dp)
                                .shadow(elevation = 6.dp, shape = RoundedCornerShape(4.dp)),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF263238),
                                                bookColor,
                                                Color(0xFF10171D)
                                            )
                                        )
                                    )
                                    .padding(6.dp)
                            ) {
                                // Mini Spine lines
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .width(4.dp)
                                        .background(Color.Black.copy(alpha = 0.2f))
                                )
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(20.dp))

                        // Right Column: Information details
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            DetailLabelValue(label = "Nombre:", value = book.title)
                            Spacer(modifier = Modifier.height(8.dp))
                            DetailLabelValue(label = "Autor:", value = book.author)
                            Spacer(modifier = Modifier.height(8.dp))
                            DetailLabelValue(label = "Fecha Reserva:", value = reservation?.reservationDate ?: fechaReserva)
                            Spacer(modifier = Modifier.height(8.dp))
                            DetailLabelValue(label = "Código Reserva:", value = reservation?.reservationCode ?: codigoReserva)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Estado: ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val isActive = (reservation?.status ?: "Activa") == "Activa"
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isActive) "Activa" else "Cancelada",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isActive) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Information box at the bottom: "Estor datos fueron enviados..."
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Información",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Estos datos fueron enviados desde la pantalla anterior como parámetros.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }

            // Buttons: "Renovar Reserva" and "Cancelar Reserva" at the very bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, top = 24.dp)
            ) {
                CustomButton(
                    text = "Renovar Reserva",
                    onClick = { onRenovarClick(reservation?.reservationCode ?: codigoReserva) },
                    icon = Icons.Default.Refresh,
                    containerColor = Color(0xFF2E7D32), // Green button matching slide 2 style
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_renovar_reserva"
                )

                Spacer(modifier = Modifier.height(14.dp))

                CustomButton(
                    text = "Cancelar Reserva",
                    onClick = { onCancelarClick(reservation?.reservationCode ?: codigoReserva) },
                    icon = Icons.Default.Close,
                    containerColor = Color(0xFFD32F2F), // Red button matching slide 2 style
                    contentColor = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_cancelar_reserva"
                )
            }
        }
    }
}

@Composable
fun DetailLabelValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        )
    }
}
