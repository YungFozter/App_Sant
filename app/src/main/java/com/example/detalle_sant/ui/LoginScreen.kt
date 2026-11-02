package com.example.detalle_sant.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.UserManager
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(modifier: Modifier = Modifier, onNavigateToHome: () -> Unit, onNavigateToRegister: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userManager = remember { UserManager(context) }

    val storedUserName by userManager.userNameFlow.collectAsState(initial = "")
    val storedUserEmail by userManager.userEmailFlow.collectAsState(initial = "")
    val storedUserPassword by userManager.userPasswordFlow.collectAsState(initial = "")

    var showResetDialog by remember { mutableStateOf(false) }
    var recoveryStep by remember { mutableStateOf(0) }
    var recoveryUserIdentify by remember { mutableStateOf("") }
    var randomText by remember { mutableStateOf("") }
    var userInputText by remember { mutableStateOf("") }
    var generatedCode by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    // Tokens de Diseño Sant Premium
    val primaryBlack = Color(0xFF1A1A1A)
    val accentPink = Color(0xFFFFDADA)
    val softGray = Color(0xFFF8F9FA)

    fun generateRandomString(length: Int = 6): String {
        val chars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        return (1..length).map { chars.random() }.joinToString("")
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { 
                showResetDialog = false 
                recoveryStep = 0
                recoveryUserIdentify = ""
                userInputText = ""
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(32.dp),
            title = { 
                Text(
                    "Recuperar Acceso", 
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    color = primaryBlack,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                ) 
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (recoveryStep) {
                        0 -> {
                            Text(
                                text = "Introduce tu nombre de Usuario o correo:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryBlack,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            CustomInputField(
                                value = recoveryUserIdentify,
                                onValueChange = { recoveryUserIdentify = it },
                                placeholder = "Nombre o Correo",
                                icon = Icons.Outlined.Person
                            )
                        }
                        1 -> {
                            Text(
                                text = "Escribe el siguiente código:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryBlack,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Surface(
                                color = softGray,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = randomText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 4.sp,
                                    color = primaryBlack,
                                    modifier = Modifier.padding(20.dp).align(Alignment.CenterHorizontally)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            CustomInputField(
                                value = userInputText,
                                onValueChange = { userInputText = it },
                                placeholder = "Introduce el código",
                                icon = Icons.Outlined.Lock
                            )
                        }
                        2 -> {
                            Text(
                                text = "Código de acceso temporal:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryBlack,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Surface(
                                color = accentPink.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clickable {
                                        clipboardManager.setText(AnnotatedString(generatedCode))
                                        Toast.makeText(context, "Código copiado", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = generatedCode,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp,
                                        color = primaryBlack
                                    )
                                    Text(
                                        text = "Toca para copiar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = primaryBlack,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (recoveryStep) {
                            0 -> {
                                if (recoveryUserIdentify.isNotEmpty() && (recoveryUserIdentify == storedUserName || recoveryUserIdentify == storedUserEmail)) {
                                    randomText = generateRandomString((5..8).random())
                                    recoveryStep = 1
                                } else {
                                    Toast.makeText(context, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
                                }
                            }
                            1 -> {
                                if (userInputText == randomText) {
                                    generatedCode = generateRandomString(8)
                                    recoveryStep = 2
                                } else {
                                    Toast.makeText(context, "El código no coincide", Toast.LENGTH_SHORT).show()
                                }
                            }
                            2 -> showResetDialog = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlack)
                ) {
                    Text(if (recoveryStep < 2) "Siguiente" else "Cerrar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, softGray)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        // Elemento decorativo de fondo (Token 3)
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-100).dp, y = (-100).dp)
                .clip(CircleShape)
                .background(accentPink.copy(alpha = 0.3f))
        )

        Column(
            modifier = modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Icono Superior
            Surface(
                modifier = Modifier.size(92.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        tint = primaryBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Título fluido
            Text(
                text = "Bienvenido de nuevo",
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = primaryBlack,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Main Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, primaryBlack, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CustomInputField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = "Nombre o Correo",
                        icon = Icons.Outlined.Person,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CustomInputField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Contraseña",
                        icon = Icons.Outlined.Lock,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onTogglePassword = { passwordVisible = !passwordVisible },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = { 
                            scope.launch {
                                val isValid = (username == storedUserName || username == storedUserEmail) && 
                                             (password == storedUserPassword || (generatedCode.isNotEmpty() && password == generatedCode))
                                if (isValid) {
                                    onNavigateToHome()
                                } else {
                                    Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                                }
                            }
                         },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlack, contentColor = Color.White),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                    ) {
                        Text("Entrar", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Footer Links
            TextButton(onClick = onNavigateToRegister) {
                Text(
                    text = "¿No tienes cuenta? Regístrate aquí",
                    color = primaryBlack,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            TextButton(
                onClick = {
                    recoveryStep = 0
                    recoveryUserIdentify = ""
                    showResetDialog = true
                }
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    color = primaryBlack.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    Detalle_SantTheme {
        LoginScreen(onNavigateToHome = {}, onNavigateToRegister = {})
    }
}

@Composable
private fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.6f)) },
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = Color.Black.copy(0.7f)) },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = null
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(20.dp),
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
