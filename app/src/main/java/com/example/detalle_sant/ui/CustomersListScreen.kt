package com.example.detalle_sant.ui

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.Customer
import com.example.detalle_sant.data.CustomerRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersListScreen(
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val customerRepository = remember { CustomerRepository.getInstance(context) }
    val allCustomers by customerRepository.allCustomers.collectAsState(initial = emptyList())

    var customerToEdit by remember { mutableStateOf<Customer?>(null) }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val primaryBlack = Color(0xFF1A1A1A)
    val softGray = Color(0xFFF8F9FA)

    if (showAddDialog || customerToEdit != null) {
        CustomerDialog(
            customer = customerToEdit,
            onDismiss = { 
                showAddDialog = false
                customerToEdit = null 
            },
            onSave = { name, nit, phone ->
                scope.launch {
                    val newCustomer = Customer(
                        id = customerToEdit?.id ?: System.currentTimeMillis(),
                        name = name,
                        nit = nit,
                        phone = phone
                    )
                    customerRepository.insertCustomer(newCustomer)
                    showAddDialog = false
                    customerToEdit = null
                    Toast.makeText(context, "Cliente guardado", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (customerToDelete != null) {
        AlertDialog(
            onDismissRequest = { customerToDelete = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(32.dp),
            title = { Text("Eliminar Cliente", fontWeight = FontWeight.Black, color = primaryBlack) },
            text = { Text("¿Estás seguro de que deseas eliminar a ${customerToDelete?.name}?", color = primaryBlack) },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            customerRepository.deleteCustomer(customerToDelete!!)
                            customerToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { customerToDelete = null }) {
                    Text("Cancelar", color = primaryBlack, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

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
                            text = "Mis Clientes",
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
                    actions = {
                        IconButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.padding(8.dp).clip(CircleShape).background(primaryBlack)
                        ) {
                            Icon(Icons.Default.Add, "Nuevo Cliente", tint = Color.White)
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Text(
                        text = "Gestiona tu\nBase de Clientes",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryBlack,
                        lineHeight = 38.sp,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                if (allCustomers.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Text("No tienes clientes registrados", color = Color.Gray)
                        }
                    }
                } else {
                    items(allCustomers, key = { it.id }) { customer ->
                        CustomerCard(
                            customer = customer,
                            primaryBlack = primaryBlack,
                            onEdit = { customerToEdit = customer },
                            onDelete = { customerToDelete = customer }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerCard(
    customer: Customer,
    primaryBlack: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, primaryBlack, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF1F1F1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Person, null, tint = primaryBlack)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.name, 
                    fontWeight = FontWeight.Black, 
                    color = primaryBlack, 
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (customer.nit.isNotEmpty()) {
                    Text(
                        text = "NIT: ${customer.nit}", 
                        fontSize = 12.sp, 
                        color = Color.Gray, 
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (customer.phone.isNotEmpty()) {
                    Text(
                        text = "Tel: ${customer.phone}", 
                        fontSize = 12.sp, 
                        color = Color.Gray, 
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, null, tint = primaryBlack)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color.Red.copy(0.7f))
            }
        }
    }
}

@Composable
fun CustomerDialog(
    customer: Customer?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(customer?.name ?: "") }
    var nit by remember { mutableStateOf(customer?.nit ?: "") }
    var phone by remember { mutableStateOf(customer?.phone ?: "") }

    val primaryBlack = Color(0xFF1A1A1A)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(32.dp),
        title = {
            Text(
                text = if (customer == null) "Nuevo Cliente" else "Editar Cliente",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PremiumInputField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Nombre del Cliente",
                    icon = Icons.Outlined.Person
                )
                PremiumInputField(
                    value = nit,
                    onValueChange = { nit = it },
                    placeholder = "NIT",
                    icon = Icons.Outlined.Badge
                )
                PremiumInputField(
                    value = phone,
                    onValueChange = { phone = it },
                    placeholder = "Teléfono",
                    icon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, nit, phone) },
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
                    text = "Guardar Cliente", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text("Cancelar", color = primaryBlack, fontWeight = FontWeight.Black)
            }
        }
    )
}
