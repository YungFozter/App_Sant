package com.example.detalle_sant.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.Customer
import com.example.detalle_sant.data.DetailStatus

enum class CustomerSaveAction {
    UPDATE, NEW, SKIP
}

/**
 * Diálogo para seleccionar el estado final del detalle al guardar.
 */
@Composable
fun CreateDetailSaveDialog(
    onDismiss: () -> Unit,
    onSave: (DetailStatus) -> Unit
) {
    val primaryBlack = Color(0xFF1A1A1A)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(32.dp),
        title = {
            Text(
                text = "Finalizar Detalle",
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                color = primaryBlack
            )
        },
        text = {
            Text(
                text = "Selecciona el estado actual de este trabajo para guardarlo.",
                textAlign = TextAlign.Center,
                color = primaryBlack,
                fontWeight = FontWeight.Medium
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(DetailStatus.FINISHED) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .border(2.dp, primaryBlack, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlack,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = "Marcar como Finalizado", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onSave(DetailStatus.PENDING) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Text(
                    text = "Guardar como Pendiente", 
                    color = primaryBlack, 
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}

/** Alias para compatibilidad con código existente */
@Composable
fun PremiumSaveDialog(onDismiss: () -> Unit, onSave: (DetailStatus) -> Unit) =
    CreateDetailSaveDialog(onDismiss = onDismiss, onSave = onSave)

/**
 * Diálogo de acción al detectar clientes existentes o nuevos.
 */
@Composable
fun CreateDetailCustomerActionDialog(
    existingCustomer: Customer?,
    currentName: String,
    currentNit: String,
    currentPhone: String,
    onAction: (CustomerSaveAction) -> Unit,
    onDismiss: () -> Unit
) {
    val primaryBlack = Color(0xFF1A1A1A)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(32.dp),
        title = {
            Text(
                text = if (existingCustomer != null) "Cliente Encontrado" else "Nuevo Cliente",
                fontWeight = FontWeight.Black,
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (existingCustomer != null)
                        "Hemos detectado datos similares. Compara y decide qué hacer:"
                    else
                        "¿Deseas guardar los datos de este cliente en tu base de datos?",
                    textAlign = TextAlign.Center,
                    color = primaryBlack,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth()
                )

                if (existingCustomer != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F1F1), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CreateDetailComparisonRow("NOMBRE", existingCustomer.name, currentName, primaryBlack)
                        CreateDetailComparisonRow("NIT", existingCustomer.nit, currentNit, primaryBlack)
                        CreateDetailComparisonRow("TELÉFONO", existingCustomer.phone, currentPhone, primaryBlack)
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
                if (existingCustomer != null) {
                    Button(
                        onClick = { onAction(CustomerSaveAction.UPDATE) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .border(2.dp, primaryBlack, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlack, contentColor = Color.White)
                    ) {
                        Text("Actualizar Existente", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Button(
                    onClick = { onAction(CustomerSaveAction.NEW) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .border(1.5.dp, primaryBlack, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (existingCustomer == null) primaryBlack else Color.White,
                        contentColor = if (existingCustomer == null) Color.White else primaryBlack
                    )
                ) {
                    Text(
                        text = if (existingCustomer == null) "Guardar Cliente" else "Guardar como Nuevo", 
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = { onAction(CustomerSaveAction.SKIP) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Solo guardar detalle (Omitir)", 
                        color = Color.Gray, 
                        fontWeight = FontWeight.Black, 
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        dismissButton = null
    )
}

/** Alias para compatibilidad con código existente */
@Composable
fun CustomerActionDialog(
    existingCustomer: Customer?,
    currentName: String,
    currentNit: String,
    currentPhone: String,
    onAction: (CustomerSaveAction) -> Unit,
    onDismiss: () -> Unit
) = CreateDetailCustomerActionDialog(
    existingCustomer = existingCustomer,
    currentName = currentName,
    currentNit = currentNit,
    currentPhone = currentPhone,
    onAction = onAction,
    onDismiss = onDismiss
)

/**
 * Fila de comparación individual para datos de cliente.
 */
@Composable
fun CreateDetailComparisonRow(label: String, old: String, new: String, primaryBlack: Color) {
    val isDifferent = old.trim() != new.trim()
    val highlightColor = if (isDifferent) Color(0xFFE91E63) else primaryBlack.copy(alpha = 0.6f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 1.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (old.isBlank()) "(Vacío)" else old,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = primaryBlack.copy(alpha = 0.4f),
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                softWrap = true
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier
                    .size(14.dp)
                    .padding(horizontal = 4.dp),
                tint = highlightColor
            )
            Text(
                text = if (new.isBlank()) "(Vacío)" else new,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = if (isDifferent) highlightColor else primaryBlack,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                softWrap = true
            )
        }
        if (isDifferent) {
            HorizontalDivider(
                modifier = Modifier.padding(top = 2.dp),
                thickness = 1.dp,
                color = highlightColor.copy(alpha = 0.2f)
            )
        }
    }
}

/** Alias para compatibilidad con código existente */
@Composable
fun ComparisonRow(label: String, old: String, new: String, primaryBlack: Color) =
    CreateDetailComparisonRow(label = label, old = old, new = new, primaryBlack = primaryBlack)

/**
 * Diálogo de selección de cliente con paginación y optimización de LazyColumn.
 */
@Composable
fun CreateDetailCustomerPickerDialog(
    customers: List<Customer>,
    onDismiss: () -> Unit,
    onCustomerSelected: (Customer) -> Unit
) {
    val primaryBlack = Color(0xFF1A1A1A)
    val pageSize = 6
    var currentPage by remember { mutableIntStateOf(0) }

    val totalPages = remember(customers) {
        if (customers.isEmpty()) 1 else kotlin.math.ceil(customers.size.toDouble() / pageSize).toInt()
    }

    val currentCustomers = remember(customers, currentPage) {
        val start = currentPage * pageSize
        val end = minOf(start + pageSize, customers.size)
        if (start < customers.size) customers.subList(start, end) else emptyList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(32.dp),
        title = {
            Text(
                text = "Seleccionar Cliente",
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                color = primaryBlack
            )
        },
        text = {
            if (customers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay clientes guardados", color = Color.Gray)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = currentCustomers,
                            key = { it.id },
                            contentType = { "customer_picker_item" }
                        ) { customer ->
                            Surface(
                                onClick = { onCustomerSelected(customer) },
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF1F1F1),
                                border = BorderStroke(1.dp, primaryBlack.copy(alpha = 0.1f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 72.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = primaryBlack,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = customer.name,
                                            fontWeight = FontWeight.Black,
                                            color = primaryBlack,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 15.sp
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (customer.nit.isNotEmpty()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("NIT: ", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = customer.nit, 
                                                        fontSize = 11.sp, 
                                                        color = primaryBlack, 
                                                        fontWeight = FontWeight.Black,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            if (customer.phone.isNotEmpty()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("TEL: ", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = customer.phone, 
                                                        fontSize = 11.sp, 
                                                        color = primaryBlack, 
                                                        fontWeight = FontWeight.Black,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            if (customer.nit.isEmpty() && customer.phone.isEmpty()) {
                                                Text("S/N DATOS", fontSize = 10.sp, color = Color.Gray.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (totalPages > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (currentPage > 0) currentPage-- },
                                enabled = currentPage > 0
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Anterior",
                                    tint = if (currentPage > 0) primaryBlack else Color.LightGray
                                )
                            }

                            Text(
                                text = "Página ${currentPage + 1} de $totalPages",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryBlack.copy(alpha = 0.6f)
                            )

                            IconButton(
                                onClick = { if (currentPage < totalPages - 1) currentPage++ },
                                enabled = currentPage < totalPages - 1
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Siguiente",
                                    tint = if (currentPage < totalPages - 1) primaryBlack else Color.LightGray
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar", color = primaryBlack, fontWeight = FontWeight.Black)
            }
        }
    )
}

/** Alias para compatibilidad con código existente */
@Composable
fun CustomerPickerDialog(
    customers: List<Customer>,
    onDismiss: () -> Unit,
    onCustomerSelected: (Customer) -> Unit
) = CreateDetailCustomerPickerDialog(
    customers = customers,
    onDismiss = onDismiss,
    onCustomerSelected = onCustomerSelected
)
