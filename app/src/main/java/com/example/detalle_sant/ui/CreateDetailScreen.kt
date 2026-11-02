package com.example.detalle_sant.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.Customer
import com.example.detalle_sant.data.CustomerRepository
import com.example.detalle_sant.data.Detail
import com.example.detalle_sant.data.DetailDraft
import com.example.detalle_sant.data.DetailDraftStore
import com.example.detalle_sant.data.DetailRepository
import com.example.detalle_sant.data.DetailStatus
import com.example.detalle_sant.data.InvoiceItem
import com.example.detalle_sant.data.SignatureRepository
import com.example.detalle_sant.data.SignatureRole
import com.example.detalle_sant.data.UserManager
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDetailScreen(
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    onCreateSignature: (SignatureRole) -> Unit = {},
    detailId: Long? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val detailRepository = remember { DetailRepository.getInstance(context) }
    val signatureRepository = remember { SignatureRepository.getInstance(context) }
    val customerRepository = remember { CustomerRepository.getInstance(context) }
    val userManager = remember { UserManager(context) }

    // Propietario / Dueño actual para aislamiento estricto de información y borradores
    val currentUserEmail by userManager.userEmailFlow.collectAsState(initial = "")

    val allSignatures by signatureRepository.allSignatures.collectAsState(initial = emptyList())
    val allCustomers by customerRepository.allCustomers.collectAsState(initial = emptyList())

    // Aislamiento de borradores por dueño y por detalle
    val draftKey = remember(currentUserEmail, detailId) {
        val userPrefix = if (currentUserEmail.isNullOrBlank()) "default" else currentUserEmail?.trim()?.lowercase()
        if (detailId != null) "user_${userPrefix}_edit_$detailId" else "user_${userPrefix}_new_detail"
    }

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

    // Filtrado memoizado de firmas de alta eficiencia sin sobrecosto de derivedStateOf
    val senderSignatures = remember(allSignatures) {
        allSignatures.filter { it.role == SignatureRole.REMITENTE }
    }
    val customerSignatures = remember(allSignatures) {
        allSignatures.filter { it.role == SignatureRole.CLIENTE_DESTINATARIO }
    }

    LaunchedEffect(detailId, draftKey) {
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
        selectedSenderSignatureId, selectedCustomerSignatureId, itemBeingEdited, draftKey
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
    val softGray = Color(0xFFF8F9FA)

    val backgroundBrush = remember(softGray) {
        Brush.verticalGradient(listOf(Color.White, softGray))
    }

    val mainCardShape = remember { RoundedCornerShape(32.dp) }
    val inputFieldShape = remember { RoundedCornerShape(20.dp) }
    val buttonShape = remember { RoundedCornerShape(20.dp) }

    // Colores memoizados reutilizables para todos los campos de texto
    val textFieldColors = OutlinedTextFieldDefaults.colors(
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
        CreateDetailSaveDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { status ->
                pendingDetailStatus = status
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
        CreateDetailCustomerActionDialog(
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
        CreateDetailCustomerPickerDialog(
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

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.TopCenter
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
                            modifier = Modifier
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.9f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = primaryBlack)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (itemsList.isNotEmpty()) {
                                    showSaveDialog = true
                                } else {
                                    Toast.makeText(context, "Añada al menos un item", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(primaryBlack)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Guardar", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            // Columna con scroll continuo y ancho responsivo adaptativo (móvil, tablet, escritorio)
            // Esto elimina completamente la destrucción y recreación de text fields durante el scroll.
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título principal
                Text(
                    text = "Configuración del\nServicio",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = primaryBlack,
                    lineHeight = 38.sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )

                // Sección 1: Información General / Contacto y Fechas
                CreateDetailMainCard(
                    primaryBlack = primaryBlack,
                    shape = mainCardShape
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            text = "INFORMACIÓN GENERAL",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        CreateDetailInputField(
                            value = client,
                            onValueChange = { client = it },
                            placeholder = "Cliente",
                            icon = Icons.Outlined.Person,
                            shape = inputFieldShape,
                            colors = textFieldColors,
                            trailingIcon = {
                                IconButton(onClick = { showCustomerPicker = true }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Contacts,
                                        contentDescription = "Elegir cliente",
                                        tint = primaryBlack
                                    )
                                }
                            }
                        )

                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CreateDetailInputField(
                                value = clientNit,
                                onValueChange = { clientNit = it },
                                placeholder = "NIT",
                                icon = Icons.Outlined.Badge,
                                modifier = Modifier.weight(1f),
                                shape = inputFieldShape,
                                colors = textFieldColors
                            )
                            CreateDetailInputField(
                                value = clientPhone,
                                onValueChange = { clientPhone = it },
                                placeholder = "Teléfono",
                                icon = Icons.Outlined.Phone,
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Phone,
                                shape = inputFieldShape,
                                colors = textFieldColors
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CreateDetailInputField(
                                value = receptionDate,
                                onValueChange = { receptionDate = it },
                                placeholder = "Recibido",
                                icon = Icons.Outlined.CalendarToday,
                                modifier = Modifier.weight(1f),
                                shape = inputFieldShape,
                                colors = textFieldColors
                            )
                            CreateDetailInputField(
                                value = deliveryDate,
                                onValueChange = { deliveryDate = it },
                                placeholder = "Entrega",
                                icon = Icons.Outlined.EventAvailable,
                                modifier = Modifier.weight(1f),
                                shape = inputFieldShape,
                                colors = textFieldColors
                            )
                        }
                    }
                }

                // Sección 2: Detalle Técnico (Agregar o Editar Item)
                CreateDetailMainCard(
                    primaryBlack = primaryBlack,
                    shape = mainCardShape
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            text = "DETALLE TÉCNICO",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        CreateDetailInputField(
                            value = equipment,
                            onValueChange = { equipment = it },
                            placeholder = "Equipo Electrónico",
                            icon = Icons.Outlined.Devices,
                            shape = inputFieldShape,
                            colors = textFieldColors
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CreateDetailInputField(
                                value = brand,
                                onValueChange = { brand = it },
                                placeholder = "Marca",
                                icon = Icons.Outlined.Label,
                                modifier = Modifier.weight(1f),
                                shape = inputFieldShape,
                                colors = textFieldColors
                            )
                            CreateDetailInputField(
                                value = model,
                                onValueChange = { model = it },
                                placeholder = "Modelo",
                                icon = Icons.Outlined.SettingsSuggest,
                                modifier = Modifier.weight(1f),
                                shape = inputFieldShape,
                                colors = textFieldColors
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        CreateDetailInputField(
                            value = fault,
                            onValueChange = { fault = it },
                            placeholder = "Falla detectada",
                            icon = Icons.Outlined.ReportProblem,
                            minLines = 2,
                            shape = inputFieldShape,
                            colors = textFieldColors
                        )
                        Spacer(Modifier.height(12.dp))
                        CreateDetailInputField(
                            value = repair,
                            onValueChange = { repair = it },
                            placeholder = "Reparación realizada",
                            icon = Icons.Outlined.Build,
                            minLines = 2,
                            shape = inputFieldShape,
                            colors = textFieldColors
                        )
                        Spacer(Modifier.height(12.dp))
                        CreateDetailInputField(
                            value = itemTotal,
                            onValueChange = { itemTotal = it },
                            placeholder = "Costo (Bs)",
                            icon = Icons.Outlined.Payments,
                            keyboardType = KeyboardType.Number,
                            shape = inputFieldShape,
                            colors = textFieldColors
                        )

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (equipment.isNotBlank()) {
                                    val newItem = InvoiceItem(
                                        id = itemBeingEdited?.id ?: System.currentTimeMillis(),
                                        equipment = equipment,
                                        brand = brand,
                                        model = model,
                                        fault = fault,
                                        repair = repair,
                                        totalAmount = itemTotal
                                    )
                                    itemsList = if (itemBeingEdited != null) {
                                        itemsList.map { if (it.id == newItem.id) newItem else it }
                                    } else {
                                        itemsList + newItem
                                    }
                                    equipment = ""
                                    brand = ""
                                    model = ""
                                    fault = ""
                                    repair = ""
                                    itemTotal = ""
                                    itemBeingEdited = null
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .border(2.dp, primaryBlack, buttonShape),
                            shape = buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryBlack,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (itemBeingEdited != null) Icons.Default.Save else Icons.Default.Add,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (itemBeingEdited != null) "Guardar Cambios" else "Añadir a la lista",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        if (itemBeingEdited != null) {
                            TextButton(
                                onClick = {
                                    equipment = ""
                                    brand = ""
                                    model = ""
                                    fault = ""
                                    repair = ""
                                    itemTotal = ""
                                    itemBeingEdited = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancelar Edición", color = Color.Red)
                            }
                        }
                    }
                }

                // Sección 3: Lista de Items Añadidos
                if (itemsList.isNotEmpty()) {
                    Text(
                        text = "Lista de Equipos",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = primaryBlack,
                        modifier = Modifier.fillMaxWidth()
                    )

                    itemsList.forEach { item ->
                        key(item.id) {
                            CreateDetailItemRow(
                                item = item,
                                primaryBlack = primaryBlack,
                                onDelete = { itemsList = itemsList.filter { it.id != item.id } },
                                onClick = {
                                    itemBeingEdited = item
                                    equipment = item.equipment
                                    brand = item.brand
                                    model = item.model
                                    fault = item.fault
                                    repair = item.repair
                                    itemTotal = item.totalAmount
                                }
                            )
                        }
                    }
                }

                // Sección 4: Nota / Comentario Adicional
                CreateDetailMainCard(
                    primaryBlack = primaryBlack,
                    shape = mainCardShape
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CreateDetailSectionHeader(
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
                            colors = textFieldColors
                        )
                    }
                }

                // Sección 5: Firmas Digitales
                CreateDetailMainCard(
                    primaryBlack = primaryBlack,
                    shape = mainCardShape
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CreateDetailSectionHeader(
                            title = "FIRMAS DEL DOCUMENTO",
                            isEnabled = signaturesEnabled,
                            onToggle = { signaturesEnabled = !signaturesEnabled }
                        )

                        CreateDetailSignatureCard(
                            title = SignatureRole.REMITENTE.displayName,
                            selectedSignatureId = selectedSenderSignatureId,
                            signatures = senderSignatures,
                            enabled = signaturesEnabled,
                            primaryBlack = primaryBlack,
                            onSignatureSelected = { selectedSenderSignatureId = it },
                            onCreateSignature = { onCreateSignature(SignatureRole.REMITENTE) }
                        )

                        CreateDetailSignatureCard(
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

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateDetailScreenPreview() {
    Detalle_SantTheme {
        CreateDetailScreen(onNavigateUp = {})
    }
}
