package com.example.detalle_sant.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.Detail
import com.example.detalle_sant.data.DetailDraft
import com.example.detalle_sant.data.DetailDraftStore
import com.example.detalle_sant.data.Customer
import com.example.detalle_sant.data.CustomerRepository
import com.example.detalle_sant.data.DetailRepository
import com.example.detalle_sant.data.DetailStatus
import com.example.detalle_sant.data.InvoiceItem
import com.example.detalle_sant.data.SavedSignature
import com.example.detalle_sant.data.SignatureRepository
import com.example.detalle_sant.data.SignatureRole
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDetailScreen(
    onNavigateUp: () -> Unit,
    onCreateSignature: (SignatureRole) -> Unit = {},
    detailId: Long? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val detailRepository = remember { DetailRepository.getInstance(context) }
    val signatureRepository = remember { SignatureRepository.getInstance(context) }
    val customerRepository = remember { CustomerRepository.getInstance(context) }
    
    val allSignatures by signatureRepository.allSignatures.collectAsState(initial = emptyList())
    val allCustomers by customerRepository.allCustomers.collectAsState(initial = emptyList())
    
    val draftKey = remember(detailId) { if (detailId != null) "edit_$detailId" else "new_detail" }

    var existingDetail by remember { mutableStateOf<Detail?>(null) }
    var client by remember { mutableStateOf("") }
    var clientNit by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var receptionDate by remember { mutableStateOf("") }
    var deliveryDate by remember { mutableStateOf("") }
    var noteComment by remember { mutableStateOf("") }
    var noteEnabled by remember { mutableStateOf(true) }
    var signaturesEnabled by remember { mutableStateOf(true) }

    var equipment by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var fault by remember { mutableStateOf("") }
    var repair by remember { mutableStateOf("") }
    var itemTotal by remember { mutableStateOf("") }
    var selectedSenderSignatureId by remember { mutableStateOf<Long?>(null) }
    var selectedCustomerSignatureId by remember { mutableStateOf<Long?>(null) }

    var itemsList by remember { mutableStateOf(listOf<InvoiceItem>()) }
    var itemBeingEdited by remember { mutableStateOf<InvoiceItem?>(null) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    
    // Estados para la validación inteligente de clientes
    var showCustomerActionDialog by remember { mutableStateOf(false) }
    var matchingCustomer by remember { mutableStateOf<Customer?>(null) }
    var pendingDetailStatus by remember { mutableStateOf<DetailStatus?>(null) }

    // Filtrado de firmas optimizado
    val senderSignatures by remember {
        derivedStateOf { allSignatures.filter { it.role == SignatureRole.REMITENTE } }
    }
    val customerSignatures by remember {
        derivedStateOf { allSignatures.filter { it.role == SignatureRole.CLIENTE_DESTINATARIO } }
    }

    LaunchedEffect(detailId) {
        val draft = DetailDraftStore.get(draftKey)
        if (draft != null) {
            client = draft.client
            clientNit = draft.clientNit
            clientPhone = draft.clientPhone
            receptionDate = draft.receptionDate
            deliveryDate = draft.deliveryDate
            noteComment = draft.noteComment
            noteEnabled = draft.noteEnabled
            signaturesEnabled = draft.signaturesEnabled
            equipment = draft.equipment
            brand = draft.brand
            model = draft.model
            fault = draft.fault
            repair = draft.repair
            itemTotal = draft.itemTotal
            itemsList = draft.items
            selectedSenderSignatureId = draft.senderSignatureId
            selectedCustomerSignatureId = draft.customerSignatureId
            itemBeingEdited = draft.itemBeingEditedId?.let { id -> draft.items.find { it.id == id } }
            if (detailId != null) {
                existingDetail = detailRepository.getDetailById(detailId)
            }
        } else if (detailId != null) {
            val detail = detailRepository.getDetailById(detailId)
            if (detail != null) {
                existingDetail = detail
                client = detail.client
                clientNit = detail.clientNit
                clientPhone = detail.clientPhone
                itemsList = detail.items
                receptionDate = detail.receptionDate
                deliveryDate = detail.deliveryDate
                noteComment = detail.noteComment
                noteEnabled = detail.noteEnabled
                signaturesEnabled = detail.signaturesEnabled
                selectedSenderSignatureId = detail.senderSignatureId
                selectedCustomerSignatureId = detail.customerSignatureId
            }
        }
    }

    LaunchedEffect(
        client, clientNit, clientPhone, receptionDate, deliveryDate, noteComment, noteEnabled,
        signaturesEnabled, equipment, brand, model, fault, repair, itemTotal, itemsList,
        selectedSenderSignatureId, selectedCustomerSignatureId, itemBeingEdited
    ) {
        // Debounce para evitar guardados excesivos durante la escritura
        delay(500)
        DetailDraftStore.save(
            draftKey,
            DetailDraft(
                client = client,
                clientNit = clientNit,
                clientPhone = clientPhone,
                receptionDate = receptionDate,
                deliveryDate = deliveryDate,
                noteComment = noteComment,
                noteEnabled = noteEnabled,
                signaturesEnabled = signaturesEnabled,
                equipment = equipment,
                brand = brand,
                model = model,
                fault = fault,
                repair = repair,
                itemTotal = itemTotal,
                items = itemsList,
                itemBeingEditedId = itemBeingEdited?.id,
                senderSignatureId = selectedSenderSignatureId,
                customerSignatureId = selectedCustomerSignatureId
            )
        )
    }

    var showSaveDialog by remember { mutableStateOf(false) }

    // Tokens de Diseño Sant Premium
    val primaryBlack = Color(0xFF1A1A1A)
    val accentPink = Color(0xFFFFDADA)
    val softGray = Color(0xFFF8F9FA)
    
    val backgroundBrush = remember(softGray) {
        Brush.verticalGradient(listOf(Color.White, softGray))
    }
    
    val mainCardShape = remember { RoundedCornerShape(32.dp) }
    val inputFieldShape = remember { RoundedCornerShape(20.dp) }
    val buttonShape = remember { RoundedCornerShape(20.dp) }

    // Función de guardado final
    val performFinalSave: (DetailStatus) -> Unit = { status ->
        val detailToSave = Detail(
            id = existingDetail?.id ?: System.currentTimeMillis(),
            client = client,
            clientNit = clientNit,
            clientPhone = clientPhone,
            items = itemsList,
            status = status,
            date = existingDetail?.date ?: System.currentTimeMillis(),
            receptionDate = receptionDate,
            deliveryDate = deliveryDate,
            noteComment = noteComment,
            noteEnabled = noteEnabled,
            signaturesEnabled = signaturesEnabled,
            senderSignatureId = selectedSenderSignatureId,
            customerSignatureId = selectedCustomerSignatureId
        )
        scope.launch {
            detailRepository.insertDetail(detailToSave)
            DetailDraftStore.clear(draftKey)
            showSaveDialog = false
            showCustomerActionDialog = false
            Toast.makeText(context, "Detalle guardado", Toast.LENGTH_SHORT).show()
            onNavigateUp()
        }
    }

    if (showSaveDialog) {
        PremiumSaveDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { status ->
                pendingDetailStatus = status
                // Lógica de detección de clientes
                val match = allCustomers.find { 
                    (it.name.isNotBlank() && it.name.trim().equals(client.trim(), ignoreCase = true)) || 
                    (it.nit.isNotBlank() && it.nit.trim() == clientNit.trim()) || 
                    (it.phone.isNotBlank() && it.phone.trim() == clientPhone.trim())
                }
                
                matchingCustomer = match
                showSaveDialog = false
                showCustomerActionDialog = true
            }
        )
    }

    if (showCustomerActionDialog) {
        CustomerActionDialog(
            existingCustomer = matchingCustomer,
            currentName = client,
            currentNit = clientNit,
            currentPhone = clientPhone,
            onAction = { action ->
                scope.launch {
                    when (action) {
                        CustomerSaveAction.UPDATE -> {
                            matchingCustomer?.let {
                                customerRepository.insertCustomer(it.copy(name = client, nit = clientNit, phone = clientPhone))
                            }
                        }
                        CustomerSaveAction.NEW -> {
                            customerRepository.insertCustomer(Customer(name = client, nit = clientNit, phone = clientPhone))
                        }
                        CustomerSaveAction.SKIP -> { /* No hacer nada con el cliente */ }
                    }
                    pendingDetailStatus?.let { performFinalSave(it) }
                }
            },
            onDismiss = { showCustomerActionDialog = false }
        )
    }

    if (showCustomerPicker) {
        CustomerPickerDialog(
            customers = allCustomers,
            onDismiss = { showCustomerPicker = false },
            onCustomerSelected = { customer ->
                client = customer.name
                clientNit = customer.nit
                clientPhone = customer.phone
                showCustomerPicker = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (detailId == null) "Nuevo Detalle" else "Editar Detalle",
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
                            onClick = { if (itemsList.isNotEmpty()) showSaveDialog = true else Toast.makeText(context, "Añada al menos un item", Toast.LENGTH_SHORT).show() },
                            modifier = Modifier.padding(8.dp).clip(CircleShape).background(primaryBlack)
                        ) {
                            Icon(Icons.Default.Save, "Guardar", tint = Color.White)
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
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Text(
                        text = "Configuración del\nServicio",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryBlack,
                        lineHeight = 38.sp,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                // Sección 1: Contacto y Fechas
                item {
                    PremiumMainCard(primaryBlack, mainCardShape) {
                        Column(Modifier.padding(24.dp)) {
                            Text("INFORMACIÓN GENERAL", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color.Gray, fontSize = 12.sp)
                            Spacer(Modifier.height(16.dp))
                            
                            PremiumInputField(
                                value = client, 
                                onValueChange = { client = it }, 
                                placeholder = "Cliente", 
                                icon = Icons.Outlined.Person, 
                                shape = inputFieldShape,
                                trailingIcon = {
                                    IconButton(onClick = { showCustomerPicker = true }) {
                                        Icon(Icons.Outlined.Contacts, "Elegir cliente", tint = primaryBlack)
                                    }
                                }
                            )
                            
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PremiumInputField(clientNit, { clientNit = it }, "NIT", Icons.Outlined.Badge, Modifier.weight(1f), shape = inputFieldShape)
                                PremiumInputField(clientPhone, { clientPhone = it }, "Teléfono", Icons.Outlined.Phone, Modifier.weight(1f), keyboardType = KeyboardType.Phone, shape = inputFieldShape)
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PremiumInputField(receptionDate, { receptionDate = it }, "Recibido", Icons.Outlined.CalendarToday, Modifier.weight(1f), shape = inputFieldShape)
                                PremiumInputField(deliveryDate, { deliveryDate = it }, "Entrega", Icons.Outlined.EventAvailable, Modifier.weight(1f), shape = inputFieldShape)
                            }
                        }
                    }
                }

                // Sección 2: Agregar Item
                item {
                    PremiumMainCard(primaryBlack, mainCardShape) {
                        Column(Modifier.padding(24.dp)) {
                            Text("DETALLE TÉCNICO", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color.Gray, fontSize = 12.sp)
                            Spacer(Modifier.height(16.dp))
                            PremiumInputField(equipment, { equipment = it }, "Equipo Electrónico", Icons.Outlined.Devices, shape = inputFieldShape)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PremiumInputField(brand, { brand = it }, "Marca", Icons.Outlined.Label, Modifier.weight(1f), shape = inputFieldShape)
                                PremiumInputField(model, { model = it }, "Modelo", Icons.Outlined.SettingsSuggest, Modifier.weight(1f), shape = inputFieldShape)
                            }
                            Spacer(Modifier.height(12.dp))
                            PremiumInputField(fault, { fault = it }, "Falla detectada", Icons.Outlined.ReportProblem, minLines = 2, shape = inputFieldShape)
                            Spacer(Modifier.height(12.dp))
                            PremiumInputField(repair, { repair = it }, "Reparación realizada", Icons.Outlined.Build, minLines = 2, shape = inputFieldShape)
                            Spacer(Modifier.height(12.dp))
                            PremiumInputField(itemTotal, { itemTotal = it }, "Costo (Bs)", Icons.Outlined.Payments, keyboardType = KeyboardType.Number, shape = inputFieldShape)
                            
                            Spacer(Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (equipment.isNotBlank()) {
                                        val newItem = InvoiceItem(
                                            id = itemBeingEdited?.id ?: System.currentTimeMillis(),
                                            equipment = equipment, brand = brand, model = model,
                                            fault = fault, repair = repair, totalAmount = itemTotal
                                        )
                                        itemsList = if (itemBeingEdited != null) itemsList.map { if (it.id == newItem.id) newItem else it } else itemsList + newItem
                                        equipment = ""; brand = ""; model = ""; fault = ""; repair = ""; itemTotal = ""; itemBeingEdited = null
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .border(2.dp, primaryBlack, buttonShape),
                                shape = buttonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = primaryBlack, contentColor = Color.White),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Icon(if (itemBeingEdited != null) Icons.Default.Save else Icons.Default.Add, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (itemBeingEdited != null) "Guardar Cambios" else "Añadir a la lista", fontWeight = FontWeight.Bold)
                            }
                            
                            if (itemBeingEdited != null) {
                                TextButton(
                                    onClick = { equipment = ""; brand = ""; model = ""; fault = ""; repair = ""; itemTotal = ""; itemBeingEdited = null },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cancelar Edición", color = Color.Red)
                                }
                            }
                        }
                    }
                }

                // Sección 3: Lista de Items
                if (itemsList.isNotEmpty()) {
                    item {
                        Text("Lista de Equipos", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = primaryBlack)
                    }
                    items(itemsList, key = { it.id }) { item ->
                        PremiumItemRow(
                            item = item,
                            primaryBlack = primaryBlack,
                            onDelete = { itemsList = itemsList.filter { it.id != item.id } },
                            onClick = {
                                itemBeingEdited = item
                                equipment = item.equipment; brand = item.brand; model = item.model
                                fault = item.fault; repair = item.repair; itemTotal = item.totalAmount
                            }
                        )
                    }
                }

                item {
                    PremiumMainCard(primaryBlack, mainCardShape) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SectionHeader(
                                title = "NOTA / COMENTARIO",
                                isEnabled = noteEnabled,
                                onToggle = { noteEnabled = !noteEnabled }
                            )
                            
                            OutlinedTextField(
                                value = noteComment,
                                onValueChange = { noteComment = it },
                                enabled = noteEnabled,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (noteEnabled) 1f else 0.6f),
                                placeholder = { Text("Escribe una nota opcional...", color = Color.Gray.copy(alpha = 0.5f)) },
                                minLines = 3,
                                shape = RoundedCornerShape(20.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = primaryBlack,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color(0xFFF1F1F1),
                                    unfocusedContainerColor = Color(0xFFF1F1F1),
                                    disabledContainerColor = Color(0xFFF1F1F1).copy(alpha = 0.5f),
                                    focusedTextColor = primaryBlack,
                                    unfocusedTextColor = primaryBlack,
                                    disabledTextColor = primaryBlack.copy(alpha = 0.4f),
                                    cursorColor = primaryBlack
                                )
                            )
                        }
                    }
                }

                item {
                    PremiumMainCard(primaryBlack, mainCardShape) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SectionHeader(
                                title = "FIRMAS DEL DOCUMENTO",
                                isEnabled = signaturesEnabled,
                                onToggle = { signaturesEnabled = !signaturesEnabled }
                            )
                            
                            SignatureDocumentCard(
                                title = SignatureRole.REMITENTE.displayName,
                                selectedSignatureId = selectedSenderSignatureId,
                                signatures = senderSignatures,
                                enabled = signaturesEnabled,
                                primaryBlack = primaryBlack,
                                onSignatureSelected = { selectedSenderSignatureId = it },
                                onCreateSignature = { onCreateSignature(SignatureRole.REMITENTE) }
                            )
                            
                            SignatureDocumentCard(
                                title = SignatureRole.CLIENTE_DESTINATARIO.displayName,
                                selectedSignatureId = selectedCustomerSignatureId,
                                signatures = customerSignatures,
                                enabled = signaturesEnabled,
                                primaryBlack = primaryBlack,
                                onSignatureSelected = { selectedCustomerSignatureId = it },
                                onCreateSignature = { onCreateSignature(SignatureRole.CLIENTE_DESTINATARIO) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumMainCard(primaryBlack: Color, shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(32.dp), content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().border(2.dp, primaryBlack, shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
fun PremiumInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val keyboardOptions = remember(keyboardType, minLines) {
        KeyboardOptions(keyboardType = keyboardType, imeAction = if (minLines > 1) ImeAction.Default else ImeAction.Next)
    }
    
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
        modifier = modifier.fillMaxWidth(),
        leadingIcon = { Icon(icon, null, tint = Color.Black.copy(0.7f), modifier = Modifier.size(18.dp)) },
        trailingIcon = trailingIcon,
        singleLine = minLines == 1,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Black,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color(0xFFF1F1F1),
            unfocusedContainerColor = Color(0xFFF1F1F1),
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        )
    )
}

@Composable
fun PremiumItemRow(item: InvoiceItem, primaryBlack: Color, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).border(1.dp, Color.LightGray.copy(0.3f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF1F1F1)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Devices, null, tint = primaryBlack, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(item.equipment, fontWeight = FontWeight.Black, fontSize = 16.sp, color = primaryBlack)
                Text("${item.brand} • ${item.model}", fontSize = 13.sp, color = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color.Red.copy(0.7f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun SignatureDocumentCard(
    title: String,
    selectedSignatureId: Long?,
    signatures: List<SavedSignature>,
    primaryBlack: Color,
    enabled: Boolean = true,
    onSignatureSelected: (Long?) -> Unit,
    onCreateSignature: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSignature = signatures.find { it.id == selectedSignatureId }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.6f),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF1F1F1),
        border = if (selectedSignature != null) BorderStroke(1.dp, primaryBlack.copy(0.2f)) else null
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = title, 
                fontWeight = FontWeight.Black, 
                color = primaryBlack.copy(0.6f), 
                fontSize = 10.sp, 
                letterSpacing = 0.5.sp
            )

            Box {
                Surface(
                    onClick = { if (enabled) expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, primaryBlack)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedSignature?.name ?: "Seleccionar firma",
                                color = primaryBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                            Text(
                                text = if (selectedSignature == null) "Elige una guardada" else "Firma lista",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                        Icon(Icons.Outlined.ArrowDropDown, null, tint = primaryBlack)
                    }
                }

                DropdownMenu(
                    expanded = expanded && enabled,
                    onDismissRequest = { expanded = false },
                    containerColor = Color.White,
                    modifier = Modifier.border(1.dp, primaryBlack.copy(0.1f), RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text("NINGUNA", color = primaryBlack, fontWeight = FontWeight.Black, fontSize = 12.sp) },
                        onClick = {
                            onSignatureSelected(null)
                            expanded = false
                        }
                    )
                    signatures.forEach { signature ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    signature.name,
                                    color = primaryBlack,
                                    fontWeight = if (signature.id == selectedSignatureId) FontWeight.Black else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            },
                            onClick = {
                                onSignatureSelected(signature.id)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = { if (enabled) onCreateSignature() },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlack,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Outlined.Draw, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Dibujar Nueva", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, isEnabled: Boolean, onToggle: () -> Unit) {
    val primaryBlack = Color(0xFF1A1A1A)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = primaryBlack.copy(0.6f),
            fontSize = 12.sp
        )
        Surface(
            onClick = onToggle,
            shape = RoundedCornerShape(12.dp),
            color = if (isEnabled) primaryBlack else Color.Transparent,
            border = if (!isEnabled) BorderStroke(1.5.dp, primaryBlack) else null
        ) {
            Text(
                text = if (isEnabled) "HABILITADO" else "DESACTIVADO",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = if (isEnabled) Color.White else primaryBlack
            )
        }
    }
}

@Composable
fun PremiumSaveDialog(onDismiss: () -> Unit, onSave: (DetailStatus) -> Unit) {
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
                    .height(60.dp)
                    .border(2.dp, primaryBlack, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlack,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) { 
                Text("Marcar como Finalizado", fontWeight = FontWeight.Bold, fontSize = 16.sp) 
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onSave(DetailStatus.PENDING) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { 
                Text("Guardar como Pendiente", color = primaryBlack, fontWeight = FontWeight.Black) 
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun CreateDetailScreenPreview() {
    Detalle_SantTheme {
        CreateDetailScreen(onNavigateUp = {})
    }
}
enum class CustomerSaveAction {
    UPDATE, NEW, SKIP
}

@Composable
fun CustomerActionDialog(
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = if (existingCustomer != null) 
                        "Hemos detectado datos similares. Compara y decide qué hacer:" 
                        else "¿Deseas guardar los datos de este cliente en tu base de datos?",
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
                        ComparisonRow("NOMBRE", existingCustomer.name, currentName, primaryBlack)
                        ComparisonRow("NIT", existingCustomer.nit, currentNit, primaryBlack)
                        ComparisonRow("TELÉFONO", existingCustomer.phone, currentPhone, primaryBlack)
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
                            .height(50.dp)
                            .border(2.dp, primaryBlack, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlack, contentColor = Color.White)
                    ) {
                        Text("Actualizar Existente", fontWeight = FontWeight.Bold)
                    }
                }
                
                Button(
                    onClick = { onAction(CustomerSaveAction.NEW) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.5.dp, primaryBlack, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (existingCustomer == null) primaryBlack else Color.White,
                        contentColor = if (existingCustomer == null) Color.White else primaryBlack
                    )
                ) {
                    Text(if (existingCustomer == null) "Guardar Cliente" else "Guardar como Nuevo", fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = { onAction(CustomerSaveAction.SKIP) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Solo guardar detalle (Omitir)", color = Color.Gray, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        },
        dismissButton = null
    )
}

@Composable
fun ComparisonRow(label: String, old: String, new: String, primaryBlack: Color) {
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
                maxLines = 1
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(14.dp).padding(horizontal = 4.dp),
                tint = highlightColor
            )
            Text(
                text = if (new.isBlank()) "(Vacío)" else new,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = if (isDifferent) highlightColor else primaryBlack,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
        if (isDifferent) {
            HorizontalDivider(modifier = Modifier.padding(top = 2.dp), thickness = 1.dp, color = highlightColor.copy(alpha = 0.2f))
        }
    }
}

@Composable
fun CustomerPickerDialog(
    customers: List<Customer>,
    onDismiss: () -> Unit,
    onCustomerSelected: (Customer) -> Unit
) {
    val primaryBlack = Color(0xFF1A1A1A)
    val pageSize = 6
    var currentPage by remember { mutableStateOf(0) }
    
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
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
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
                        items(currentCustomers, key = { it.id }) { customer ->
                            Surface(
                                onClick = { onCustomerSelected(customer) },
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF1F1F1),
                                border = BorderStroke(1.dp, primaryBlack.copy(alpha = 0.1f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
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
                                                    Text(customer.nit, fontSize = 11.sp, color = primaryBlack, fontWeight = FontWeight.Black)
                                                }
                                            }
                                            if (customer.phone.isNotEmpty()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("TEL: ", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                    Text(customer.phone, fontSize = 11.sp, color = primaryBlack, fontWeight = FontWeight.Black)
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
