package com.example.detalle_sant.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.detalle_sant.data.InvoiceItem
import com.example.detalle_sant.data.SavedSignature

/**
 * Tarjeta contenedor principal para las secciones del formulario.
 */
@Composable
fun CreateDetailMainCard(
    primaryBlack: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(32.dp),
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, primaryBlack, shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

/** Alias para mantener compatibilidad en todo el proyecto */
@Composable
fun PremiumMainCard(
    primaryBlack: Color,
    shape: Shape = RoundedCornerShape(32.dp),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) = CreateDetailMainCard(
    primaryBlack = primaryBlack,
    modifier = modifier,
    shape = shape,
    content = content
)

/**
 * Campo de texto estilizado de alto rendimiento para el formulario de Detalle.
 * Reutiliza opciones de teclado y colores para evitar sobrecostos en recomposición.
 */
@Composable
fun CreateDetailInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    shape: Shape = RoundedCornerShape(20.dp),
    colors: TextFieldColors? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val keyboardOptions = remember(keyboardType, minLines) {
        KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = if (minLines > 1) ImeAction.Default else ImeAction.Next
        )
    }

    val resolvedColors = colors ?: OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.Black,
        unfocusedBorderColor = Color.Transparent,
        focusedContainerColor = Color(0xFFF1F1F1),
        unfocusedContainerColor = Color(0xFFF1F1F1),
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
        modifier = modifier.fillMaxWidth(),
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = trailingIcon,
        singleLine = minLines == 1,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = shape,
        colors = resolvedColors
    )
}

/** Alias para mantener compatibilidad en todo el proyecto */
@Composable
fun PremiumInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    shape: Shape = RoundedCornerShape(20.dp),
    colors: TextFieldColors? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) = CreateDetailInputField(
    value = value,
    onValueChange = onValueChange,
    placeholder = placeholder,
    icon = icon,
    modifier = modifier,
    minLines = minLines,
    keyboardType = keyboardType,
    shape = shape,
    colors = colors,
    trailingIcon = trailingIcon
)

/**
 * Elemento de fila para cada equipo agregado al detalle técnico.
 */
@Composable
fun CreateDetailItemRow(
    item: InvoiceItem,
    primaryBlack: Color,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F1F1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Devices,
                    contentDescription = null,
                    tint = primaryBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.equipment,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = primaryBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.brand} • ${item.model}",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar item",
                    tint = Color.Red.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Alias para mantener compatibilidad en todo el proyecto */
@Composable
fun PremiumItemRow(
    item: InvoiceItem,
    primaryBlack: Color,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) = CreateDetailItemRow(
    item = item,
    primaryBlack = primaryBlack,
    onDelete = onDelete,
    onClick = onClick,
    modifier = modifier
)

/**
 * Tarjeta de selección de firma digital para remitente o cliente.
 */
@Composable
fun CreateDetailSignatureCard(
    title: String,
    selectedSignatureId: Long?,
    signatures: List<SavedSignature>,
    primaryBlack: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSignatureSelected: (Long?) -> Unit,
    onCreateSignature: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSignature = remember(signatures, selectedSignatureId) {
        signatures.find { it.id == selectedSignatureId }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.6f),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF1F1F1),
        border = if (selectedSignature != null) BorderStroke(1.dp, primaryBlack.copy(alpha = 0.2f)) else null
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Black,
                color = primaryBlack.copy(alpha = 0.6f),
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
                        Icon(Icons.Outlined.ArrowDropDown, contentDescription = null, tint = primaryBlack)
                    }
                }

                DropdownMenu(
                    expanded = expanded && enabled,
                    onDismissRequest = { expanded = false },
                    containerColor = Color.White,
                    modifier = Modifier.border(1.dp, primaryBlack.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "NINGUNA",
                                color = primaryBlack,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        },
                        onClick = {
                            onSignatureSelected(null)
                            expanded = false
                        }
                    )
                    signatures.forEach { signature ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = signature.name,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlack,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Draw,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Dibujar Nueva",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Alias para mantener compatibilidad en todo el proyecto */
@Composable
fun SignatureDocumentCard(
    title: String,
    selectedSignatureId: Long?,
    signatures: List<SavedSignature>,
    primaryBlack: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSignatureSelected: (Long?) -> Unit,
    onCreateSignature: () -> Unit
) = CreateDetailSignatureCard(
    title = title,
    selectedSignatureId = selectedSignatureId,
    signatures = signatures,
    primaryBlack = primaryBlack,
    modifier = modifier,
    enabled = enabled,
    onSignatureSelected = onSignatureSelected,
    onCreateSignature = onCreateSignature
)

/**
 * Encabezado de sección con interruptor Habilitado / Desactivado.
 */
@Composable
fun CreateDetailSectionHeader(
    title: String,
    isEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryBlack = Color(0xFF1A1A1A)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = primaryBlack.copy(alpha = 0.6f),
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

/** Alias para mantener compatibilidad en todo el proyecto */
@Composable
fun SectionHeader(
    title: String,
    isEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) = CreateDetailSectionHeader(
    title = title,
    isEnabled = isEnabled,
    onToggle = onToggle,
    modifier = modifier
)
