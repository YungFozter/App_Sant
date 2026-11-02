package com.example.detalle_sant.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.UserManager
import com.example.detalle_sant.data.DataTransferManager
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(modifier: Modifier = Modifier, onNavigateUp: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userManager = remember { UserManager(context) }
    val dataTransferManager = remember { DataTransferManager(context) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    dataTransferManager.exportTo(context, uri)
                }.onSuccess {
                    Toast.makeText(context, "Copia exportada correctamente", Toast.LENGTH_LONG).show()
                }.onFailure {
                    Toast.makeText(context, "No se pudo exportar: ${it.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                runCatching {
                    dataTransferManager.importFrom(context, uri)
                }.onSuccess {
                    Toast.makeText(context, "Datos importados correctamente", Toast.LENGTH_LONG).show()
                }.onFailure {
                    Toast.makeText(context, "No se pudo importar: ${it.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val name by userManager.userNameFlow.collectAsState(initial = "")
    val email by userManager.userEmailFlow.collectAsState(initial = "")
    val password by userManager.userPasswordFlow.collectAsState(initial = "")
    val phone by userManager.userPhoneFlow.collectAsState(initial = "")
    val nit by userManager.userNitFlow.collectAsState(initial = "")

    var editableName by remember { mutableStateOf("") }
    var editableEmail by remember { mutableStateOf("") }
    var editablePassword by remember { mutableStateOf("") }
    var editablePhone by remember { mutableStateOf("") }
    var editableNit by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(name, email, password, phone, nit) {
        editableName = name ?: ""
        editableEmail = email ?: ""
        editablePassword = password ?: ""
        editablePhone = phone ?: ""
        editableNit = nit ?: ""
    }

    // Tokens de Diseño Sant Premium
    val primaryBlack = Color(0xFF1A1A1A)
    val accentPink = Color(0xFFFFDADA)
    val softGray = Color(0xFFF8F9FA)
    
    val backgroundBrush = remember(softGray) {
        Brush.verticalGradient(listOf(Color.White, softGray))
    }
    
    val mainCardShape = remember { RoundedCornerShape(32.dp) }
    val inputFieldShape = remember { RoundedCornerShape(20.dp) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        // Fondo Orgánico
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (150).dp, y = (-100).dp)
                .clip(CircleShape)
                .background(accentPink.copy(alpha = 0.2f))
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Mi Cuenta",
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
                            onClick = {
                                scope.launch {
                                    userManager.storeUser(
                                        name = editableName,
                                        email = editableEmail,
                                        password = editablePassword,
                                        phone = editablePhone,
                                        nit = editableNit
                                    )
                                    Toast.makeText(context, "Datos actualizados", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.padding(8.dp).clip(CircleShape).background(primaryBlack)
                        ) {
                            Icon(Icons.Default.Save, "Guardar", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                
                // Avatar de usuario Premium
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .border(3.dp, primaryBlack, CircleShape)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        modifier = Modifier.size(72.dp),
                        tint = primaryBlack
                    )
                }
                
                Text(
                    text = "Configuración de Perfil",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = primaryBlack,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center
                )

                // Tarjeta de Información Personal
                PremiumMainCard(primaryBlack, mainCardShape) {
                    Column(Modifier.padding(24.dp)) {
                        Text("INFORMACIÓN DE ACCESO", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color.Gray, fontSize = 12.sp)
                        Spacer(Modifier.height(16.dp))
                        
                        PremiumInputField(
                            value = editableName, 
                            onValueChange = { editableName = it }, 
                            placeholder = "Nombre completo",
                            icon = Icons.Outlined.Person,
                            shape = inputFieldShape
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        PremiumInputField(
                            value = editableEmail, 
                            onValueChange = { editableEmail = it }, 
                            placeholder = "Correo electrónico",
                            icon = Icons.Outlined.Email,
                            shape = inputFieldShape,
                            keyboardType = KeyboardType.Email
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = editablePassword, 
                            onValueChange = { editablePassword = it }, 
                            placeholder = { Text("Contraseña") }, 
                            modifier = Modifier.fillMaxWidth(), 
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = primaryBlack.copy(0.7f), modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color.Gray
                                    )
                                }
                            },
                            singleLine = true,
                            shape = inputFieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryBlack,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color(0xFFF1F1F1),
                                unfocusedContainerColor = Color(0xFFF1F1F1),
                                focusedTextColor = primaryBlack,
                                unfocusedTextColor = primaryBlack
                            )
                        )
                    }
                }

                // Tarjeta de Datos de Facturación
                PremiumMainCard(primaryBlack, mainCardShape) {
                    Column(Modifier.padding(24.dp)) {
                        Text("DATOS DE FACTURACIÓN", fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color.Gray, fontSize = 12.sp)
                        Spacer(Modifier.height(16.dp))

                        PremiumInputField(
                            value = editablePhone, 
                            onValueChange = { editablePhone = it }, 
                            placeholder = "Teléfono de contacto",
                            icon = Icons.Outlined.Phone,
                            shape = inputFieldShape,
                            keyboardType = KeyboardType.Phone
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        PremiumInputField(
                            value = editableNit, 
                            onValueChange = { editableNit = it }, 
                            placeholder = "NIT / Identificación",
                            icon = Icons.Outlined.Badge,
                            shape = inputFieldShape
                        )
                    }
                }
                
                Button(
                    onClick = {
                        scope.launch {
                            userManager.storeUser(
                                name = editableName,
                                email = editableEmail,
                                password = editablePassword,
                                phone = editablePhone,
                                nit = editableNit
                            )
                            Toast.makeText(context, "Cambios guardados con éxito", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .border(2.dp, primaryBlack, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryBlack,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar Perfil", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                PremiumMainCard(primaryBlack, mainCardShape) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            "RESPALDO DE DATOS",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Exporta o restaura clientes, historial y firmas. La importación reemplaza esos datos en este teléfono.",
                            color = primaryBlack.copy(alpha = 0.75f),
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = {
                                exportLauncher.launch("detalle_sant_backup.santbackup")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Exportar clientes, historial y firmas")
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                importLauncher.launch(arrayOf("application/octet-stream", "application/zip", "*/*"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Importar copia de datos")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    Detalle_SantTheme {
        ProfileScreen(onNavigateUp = {})
    }
}
