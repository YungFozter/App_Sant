package com.example.detalle_sant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.SavedSignature
import com.example.detalle_sant.data.SignatureRepository
import com.example.detalle_sant.data.SignatureRole
import com.example.detalle_sant.ui.theme.Detalle_SantTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignaturesListScreen(
    onNavigateUp: () -> Unit,
    onEditSignature: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val signatureRepository = remember { SignatureRepository.getInstance(context) }
    val allSignatures by signatureRepository.allSignatures.collectAsState(initial = emptyList())

    val senderSignatures = allSignatures.filter { it.role == SignatureRole.REMITENTE }
    val customerSignatures = allSignatures.filter { it.role == SignatureRole.CLIENTE_DESTINATARIO }

    var signatureToDelete by remember { mutableStateOf<SavedSignature?>(null) }

    val primaryBlack = Color(0xFF1A1A1A)
    val accentPink = Color(0xFFFFDADA)
    val softGray = Color(0xFFF8F9FA)

    if (signatureToDelete != null) {
        AlertDialog(
            onDismissRequest = { signatureToDelete = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(32.dp),
            title = { 
                Text(
                    text = "Eliminar Firma", 
                    fontWeight = FontWeight.Black,
                    color = primaryBlack
                ) 
            },
            text = { 
                Text(
                    text = "¿Estás seguro de que deseas eliminar esta firma permanentemente?",
                    color = primaryBlack,
                    fontWeight = FontWeight.Medium
                ) 
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            signatureRepository.deleteSignature(signatureToDelete!!.id)
                            signatureToDelete = null
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { signatureToDelete = null },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Cancelar", color = primaryBlack, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.White, softGray)))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Gestión de Firmas",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = primaryBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        Text(
                            text = "Todas tus\nFirmas Guardadas",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = primaryBlack,
                            lineHeight = 38.sp,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }

                    // Sección Remitente
                    item { SignatureSectionHeader("FIRMA REMITENTE", senderSignatures.size, primaryBlack) }
                    if (senderSignatures.isEmpty()) {
                        item { Text("No hay firmas de remitente", color = Color.Gray, modifier = Modifier.padding(8.dp)) }
                    } else {
                        items(senderSignatures, key = { it.id }) { signature ->
                            SignatureCard(
                                signature = signature,
                                primaryBlack = primaryBlack,
                                onEdit = { onEditSignature(signature.id) },
                                onDelete = { signatureToDelete = signature }
                            )
                        }
                    }

                    // Sección Cliente
                    item { SignatureSectionHeader("FIRMA CLIENTE", customerSignatures.size, primaryBlack) }
                    if (customerSignatures.isEmpty()) {
                        item { Text("No hay firmas de cliente", color = Color.Gray, modifier = Modifier.padding(8.dp)) }
                    } else {
                        items(customerSignatures, key = { it.id }) { signature ->
                            SignatureCard(
                                signature = signature,
                                primaryBlack = primaryBlack,
                                onEdit = { onEditSignature(signature.id) },
                                onDelete = { signatureToDelete = signature }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SignatureSectionHeader(title: String, count: Int, primaryBlack: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title, 
            fontWeight = FontWeight.Black, 
            color = primaryBlack.copy(alpha = 0.6f), 
            fontSize = 12.sp, 
            letterSpacing = 1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(color = primaryBlack.copy(0.05f), shape = CircleShape) {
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
fun SignatureCard(
    signature: SavedSignature,
    primaryBlack: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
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
                    text = signature.name, 
                    fontWeight = FontWeight.Black, 
                    color = primaryBlack, 
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Creada: ${sdf.format(signature.createdAt)}", 
                    fontSize = 12.sp, 
                    color = primaryBlack.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
