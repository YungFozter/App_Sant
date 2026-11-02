package com.example.detalle_sant.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PictureAsPdf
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
import com.example.detalle_sant.data.Detail
import com.example.detalle_sant.data.DetailRepository
import com.example.detalle_sant.data.DetailStatus
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import com.example.detalle_sant.util.PdfGenerator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateUp: () -> Unit,
    onEditDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val detailRepository = remember { DetailRepository.getInstance(context) }
    val details by detailRepository.allDetails.collectAsState(initial = emptyList())
    val pdfGenerator = remember { PdfGenerator(context) }

    val pendingDetails by remember {
        derivedStateOf { details.filter { it.status == DetailStatus.PENDING } }
    }
    val finishedDetails by remember {
        derivedStateOf { details.filter { it.status == DetailStatus.FINISHED } }
    }

    var selectedDetailForView by remember { mutableStateOf<Detail?>(null) }
    var selectedDetailForDelete by remember { mutableStateOf<Detail?>(null) }

    // Tokens de Diseño Sant Premium
    val primaryBlack = Color(0xFF1A1A1A)
    val accentPink = Color(0xFFFFDADA)

    // Diálogo para VER detalles
    if (selectedDetailForView != null) {
        DetailDisplayDialog(
            detail = selectedDetailForView!!,
            primaryBlack = primaryBlack,
            onDismiss = { selectedDetailForView = null },
            onEdit = { 
                selectedDetailForView?.id?.let { id -> onEditDetail(id) }
                selectedDetailForView = null
            },
            onGeneratePdf = { title, fileName ->
                pdfGenerator.generatePdf(selectedDetailForView!!, title, fileName)
            }
        )
    }

    // Diálogo para CONFIRMAR BORRADO
    if (selectedDetailForDelete != null) {
        AlertDialog(
            onDismissRequest = { selectedDetailForDelete = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(32.dp),
            title = {
                Text(
                    text = "Confirmar Borrado",
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    color = primaryBlack
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar este detalle? Esta acción no se puede deshacer.",
                    color = primaryBlack,
                    fontWeight = FontWeight.Medium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            detailRepository.deleteDetail(selectedDetailForDelete!!)
                            selectedDetailForDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDetailForDelete = null }) {
                    Text("Cancelar", color = primaryBlack, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val backgroundBrush = remember {
        Brush.verticalGradient(listOf(Color.White, Color(0xFFF8F9FA)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        // Fondo Orgánico (Token 3)
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-150).dp, y = (-100).dp)
                .clip(CircleShape)
                .background(accentPink.copy(alpha = 0.2f))
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Historial",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = primaryBlack
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateUp,
                            modifier = Modifier.padding(8.dp).clip(CircleShape).background(Color.White.copy(0.9f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás", tint = primaryBlack)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Text(
                        text = "Todos tus\nMovimientos",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryBlack,
                        lineHeight = 38.sp,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                // Sección Pendientes
                item { PremiumHistorySectionHeader("PENDIENTES", pendingDetails.size, primaryBlack) }
                if (pendingDetails.isEmpty()) {
                    item { PremiumEmptyState("No hay pendientes") }
                } else {
                    items(pendingDetails, key = { it.id }) { detail ->
                        PremiumHistoryCard(
                            detail = detail,
                            primaryBlack = primaryBlack,
                            onClick = { selectedDetailForView = detail },
                            onDelete = { selectedDetailForDelete = detail }
                        )
                    }
                }

                // Sección Finalizados
                item { PremiumHistorySectionHeader("FINALIZADOS", finishedDetails.size, primaryBlack) }
                if (finishedDetails.isEmpty()) {
                    item { PremiumEmptyState("No hay finalizados") }
                } else {
                    items(finishedDetails, key = { it.id }) { detail ->
                        PremiumHistoryCard(
                            detail = detail,
                            primaryBlack = primaryBlack,
                            onClick = { selectedDetailForView = detail },
                            onDelete = { selectedDetailForDelete = detail }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumHistorySectionHeader(title: String, count: Int, primaryBlack: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp,
            color = primaryBlack.copy(alpha = 0.6f),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Surface(
            color = primaryBlack.copy(0.05f),
            shape = CircleShape
        ) {
            Text(
                text = "$count",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = primaryBlack
            )
        }
    }
}

@Composable
fun PremiumHistoryCard(detail: Detail, primaryBlack: Color, onClick: () -> Unit, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.5.dp, primaryBlack, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 0.dp
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (detail.status == DetailStatus.PENDING) Color(0xFFFFDADA) else Color(0xFFF1F1F1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (detail.status == DetailStatus.PENDING) Icons.Outlined.History else Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                    tint = primaryBlack,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = detail.client, 
                    fontWeight = FontWeight.Black, 
                    color = primaryBlack, 
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${detail.items.size} Equipos • ${sdf.format(detail.date)}", 
                    style = MaterialTheme.typography.bodySmall, 
                    color = primaryBlack.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color.Red.copy(0.7f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun DetailDisplayDialog(detail: Detail, primaryBlack: Color, onDismiss: () -> Unit, onEdit: () -> Unit, onGeneratePdf: (String, String) -> Unit) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    var customTitle by remember { mutableStateOf("Título") }
    var customFileName by remember { mutableStateOf("Servicio_${detail.client.replace(" ", "_")}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(32.dp),
        title = { 
            Text(
                text = "Detalle del Servicio",
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                color = primaryBlack
            ) 
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Campos de configuración del PDF
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "CONFIGURACIÓN DEL PDF", 
                        fontWeight = FontWeight.Black, 
                        color = primaryBlack.copy(alpha = 0.6f), 
                        fontSize = 10.sp, 
                        letterSpacing = 1.sp
                    )
                    
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Título dentro del PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = primaryBlack, fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = primaryBlack,
                            unfocusedTextColor = primaryBlack,
                            focusedLabelColor = primaryBlack,
                            unfocusedLabelColor = primaryBlack.copy(alpha = 0.5f),
                            focusedBorderColor = primaryBlack,
                            unfocusedBorderColor = primaryBlack.copy(alpha = 0.15f)
                        )
                    )

                    OutlinedTextField(
                        value = customFileName,
                        onValueChange = { customFileName = it },
                        label = { Text("Nombre del archivo", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = primaryBlack, fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = primaryBlack,
                            unfocusedTextColor = primaryBlack,
                            focusedLabelColor = primaryBlack,
                            unfocusedLabelColor = primaryBlack.copy(alpha = 0.5f),
                            focusedBorderColor = primaryBlack,
                            unfocusedBorderColor = primaryBlack.copy(alpha = 0.15f)
                        )
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp, color = primaryBlack.copy(0.1f))

                Column {
                    Text("CLIENTE", fontWeight = FontWeight.Black, color = primaryBlack.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(
                        text = detail.client, 
                        fontWeight = FontWeight.Black, 
                        fontSize = 18.sp, 
                        color = primaryBlack,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NIT", fontWeight = FontWeight.Black, color = primaryBlack.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp)
                        Text(
                            text = detail.clientNit, 
                            fontWeight = FontWeight.Bold, 
                            color = primaryBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("FECHA", fontWeight = FontWeight.Black, color = primaryBlack.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp)
                        Text(
                            text = sdf.format(detail.date), 
                            fontWeight = FontWeight.Bold, 
                            color = primaryBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = primaryBlack.copy(0.1f))
                
                Text("EQUIPOS", fontWeight = FontWeight.Black, color = primaryBlack.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    detail.items.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFF1F1F1),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, primaryBlack.copy(alpha = 0.05f))
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    text = item.equipment, 
                                    fontWeight = FontWeight.Black, 
                                    color = primaryBlack,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.brand} • ${item.model}", 
                                    style = MaterialTheme.typography.bodySmall, 
                                    color = primaryBlack.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.totalAmount.isNotEmpty()) {
                                    Text(
                                        text = "Bs ${item.totalAmount}", 
                                        fontWeight = FontWeight.Black, 
                                        color = primaryBlack, 
                                        modifier = Modifier.padding(top = 4.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { onGeneratePdf(customTitle, customFileName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .border(1.5.dp, primaryBlack, RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlack, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generar PDF", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.LightGray.copy(0.5f))
                ) {
                    Text("Editar Información", color = primaryBlack, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar Ventana", color = primaryBlack, fontWeight = FontWeight.Black)
                }
            }
        },
        dismissButton = null
    )
}

@Composable
fun PremiumEmptyState(message: String) {
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text = message, color = Color.LightGray, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    Detalle_SantTheme {
        HistoryScreen(onNavigateUp = {}, onEditDetail = {})
    }
}
