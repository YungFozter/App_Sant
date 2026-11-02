package com.example.detalle_sant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.DetailRepository
import com.example.detalle_sant.data.DetailStatus
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String?,
    onLogout: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToCreateDetail: () -> Unit,
    onNavigateToSignatures: () -> Unit,
    onNavigateToCustomers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val detailRepository = remember { DetailRepository.getInstance(context) }
    val allDetails by detailRepository.allDetails.collectAsState(initial = emptyList())
    val recentDetails = allDetails.take(5)

    val totalPending = allDetails.filter { it.status == DetailStatus.PENDING }
        .sumOf { detail -> detail.items.sumOf { it.totalAmount.toDoubleOrNull() ?: 0.0 } }
    val totalFinished = allDetails.filter { it.status == DetailStatus.FINISHED }
        .sumOf { detail -> detail.items.sumOf { it.totalAmount.toDoubleOrNull() ?: 0.0 } }
    val totalAccumulated = totalPending + totalFinished
    
    var expanded by remember { mutableStateOf(false) }

    // Tokens de Diseño Sant Premium
    val primaryBlack = Color(0xFF1A1A1A)
    val accentPink = Color(0xFFFFDADA)
    val softGray = Color(0xFFF1F3F5)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.White, softGray))),
        contentAlignment = Alignment.TopCenter
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Sistema de Detallado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = primaryBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = null, tint = primaryBlack)
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White).border(1.dp, primaryBlack.copy(0.1f), RoundedCornerShape(16.dp))
                        ) {
                            DropdownMenuItem(
                                text = { 
                                    Text(
                                        text = "Mi Cuenta", 
                                        fontWeight = FontWeight.Bold,
                                        color = primaryBlack
                                    ) 
                                },
                                leadingIcon = { Icon(Icons.Outlined.Person, null, tint = primaryBlack) },
                                onClick = { expanded = false; onNavigateToProfile() }
                            )
                            DropdownMenuItem(
                                text = { 
                                    Text(
                                        text = "Cerrar Sesión", 
                                        color = Color.Red, 
                                        fontWeight = FontWeight.Bold
                                    ) 
                                },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.Red) },
                                onClick = { expanded = false; onLogout() }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onNavigateToCreateDetail,
                    containerColor = primaryBlack,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(28.dp))
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))

                    if (!userName.isNullOrBlank()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Hola, $userName",
                                fontSize = 16.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dashboard Card adaptable sin altura rígida
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 200.dp)
                            .border(2.dp, primaryBlack, RoundedCornerShape(32.dp)),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = primaryBlack),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "TOTAL ACUMULADO",
                                color = Color.LightGray.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelLarge,
                                letterSpacing = 2.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Bs ${String.format(Locale.getDefault(), "%.2f", totalAccumulated)}",
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                StatusSummaryItem(label = "Pendientes", amount = totalPending, dotColor = Color.Red)
                                StatusSummaryItem(label = "Finalizados", amount = totalFinished, dotColor = Color(0xFF4CAF50))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Quick Actions con color, bordes negros y altura elástica
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumActionTile(
                            text = "Historial",
                            icon = Icons.Outlined.History,
                            backgroundColor = Color.White,
                            borderColor = primaryBlack,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToHistory
                        )
                        PremiumActionTile(
                            text = "Firmas",
                            icon = Icons.Outlined.Person,
                            backgroundColor = Color.White,
                            borderColor = primaryBlack,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSignatures
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumActionTile(
                            text = "Clientes",
                            icon = Icons.Outlined.Badge,
                            backgroundColor = Color.White,
                            borderColor = primaryBlack,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCustomers
                        )
                        PremiumActionTile(
                            text = "Nuevo",
                            icon = Icons.Outlined.ReceiptLong,
                            backgroundColor = Color.White,
                            borderColor = primaryBlack,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCreateDetail
                        )
                    }

                    Spacer(modifier = Modifier.height(36.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Actividad Reciente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryBlack
                        )
                        TextButton(onClick = onNavigateToHistory) {
                            Text("Ver todo", color = primaryBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                if (recentDetails.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                            Text("No hay movimientos", color = Color.Gray)
                        }
                    }
                } else {
                    items(recentDetails, key = { it.id }) { detail ->
                        PremiumDetailItem(
                            client = detail.client,
                            count = detail.items.size,
                            date = SimpleDateFormat("dd MMM", Locale.getDefault()).format(detail.date),
                            status = detail.status,
                            borderColor = primaryBlack
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun StatusSummaryItem(label: String, amount: Double, dotColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = Color.LightGray.copy(alpha = 0.6f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "Bs ${String.format(Locale.getDefault(), "%.2f", amount)}",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PremiumActionTile(
    text: String, 
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    backgroundColor: Color,
    borderColor: Color,
    modifier: Modifier, 
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 100.dp)
            .border(2.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(0.5f))
                    .border(1.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = borderColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = text, 
                color = borderColor, 
                fontWeight = FontWeight.Black, 
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PremiumDetailItem(client: String, count: Int, date: String, status: DetailStatus, borderColor: Color) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (status == DetailStatus.PENDING) Color(0xFFFFDADA) else Color(0xFFF1F1F1))
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (status == DetailStatus.PENDING) Icons.Default.History else Icons.AutoMirrored.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = borderColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = client,
                    fontWeight = FontWeight.Black,
                    color = borderColor,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count Equipos • $date",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (status == DetailStatus.FINISHED) {
                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = borderColor.copy(0.3f), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Detalle_SantTheme {
        HomeScreen(
            userName = "Usuario", 
            onLogout = {}, 
            onNavigateToProfile = {}, 
            onNavigateToHistory = {},
            onNavigateToCreateDetail = {},
            onNavigateToSignatures = {},
            onNavigateToCustomers = {}
        )
    }
}
