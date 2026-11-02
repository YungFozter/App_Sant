package com.example.detalle_sant.ui

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.widget.Toast
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.example.detalle_sant.data.PointData
import com.example.detalle_sant.data.SignatureRepository
import com.example.detalle_sant.data.SignatureRole
import com.example.detalle_sant.data.SignatureStrokeData
import kotlinx.coroutines.launch
import kotlin.math.max
import androidx.compose.ui.graphics.toArgb

private data class SignatureStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateSignatureScreen(
    roleName: String?,
    onNavigateUp: () -> Unit,
    signatureId: Long? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val signatureRepository = remember { SignatureRepository.getInstance(context) }
    
    var signatureName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(SignatureRole.REMITENTE) }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var strokeWidth by remember { mutableStateOf(8f) }
    var strokes by remember { mutableStateOf(listOf<SignatureStroke>()) }
    var currentStroke by remember { mutableStateOf(listOf<Offset>()) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var showColorPalette by remember { mutableStateOf(false) }

    LaunchedEffect(signatureId) {
        if (signatureId != null) {
            val sig = signatureRepository.getSignatureById(signatureId)
            if (sig != null) {
                signatureName = sig.name
                selectedRole = sig.role
                strokes = sig.strokes.map { strokeData ->
                    SignatureStroke(
                        points = strokeData.points.map { Offset(it.x, it.y) },
                        color = Color(strokeData.colorArgb),
                        width = strokeData.width
                    )
                }
            }
        } else if (roleName != null) {
            runCatching { SignatureRole.valueOf(roleName) }.getOrNull()?.let {
                selectedRole = it
            }
        }
    }

    val palette = listOf(
        Color(0xFF000000),
        Color(0xFF1F3A93),
        Color(0xFF7B1FA2),
        Color(0xFFB71C1C),
        Color(0xFF00695C)
    )

    val primaryBlack = Color(0xFF111111)
    val backgroundWhite = Color(0xFFF7F7F7)
    val surfaceBlack = Color(0xFF111111)
    val surfaceGray = Color(0xFF1B1B1B)
    val borderGray = Color(0xFF2D2D2D)
    val textLight = Color(0xFFF5F5F5)
    val mutedText = Color(0xFFBDBDBD)

    val clearCanvas = {
        if (currentStroke.isNotEmpty()) {
            currentStroke = emptyList()
        } else if (strokes.isNotEmpty()) {
            strokes = strokes.dropLast(1)
        }
    }

    val renderBitmap: (IntSize) -> Bitmap = { size ->
        val bitmap = Bitmap.createBitmap(max(size.width, 1), max(size.height, 1), Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isDither = true
            color = android.graphics.Color.WHITE
        }
        canvas.drawColor(android.graphics.Color.WHITE)

        fun drawStroke(stroke: SignatureStroke) {
            if (stroke.points.isEmpty()) return
            paint.color = stroke.color.toArgb()
            paint.strokeWidth = stroke.width
            if (stroke.points.size == 1) {
                val p = stroke.points.first()
                canvas.drawPoint(p.x, p.y, paint)
                return
            }
            for (index in 0 until stroke.points.lastIndex) {
                val start = stroke.points[index]
                val end = stroke.points[index + 1]
                canvas.drawLine(start.x, start.y, end.x, end.y, paint)
            }
        }

        strokes.forEach { drawStroke(it) }
        if (currentStroke.isNotEmpty()) {
            drawStroke(SignatureStroke(currentStroke, selectedColor, strokeWidth))
        }
        bitmap
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundWhite)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Crear Firma",
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = surfaceBlack
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = surfaceBlack)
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
                Column(
                    modifier = modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.12f))
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Nombre de la firma",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = surfaceBlack
                            )
                            OutlinedTextField(
                                value = signatureName,
                                onValueChange = { signatureName = it },
                                placeholder = { Text("Ej. Firma principal", color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = surfaceBlack) },
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = surfaceBlack,
                                    unfocusedTextColor = surfaceBlack,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = surfaceBlack,
                                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                                    focusedLabelColor = surfaceBlack,
                                    unfocusedLabelColor = Color.Black,
                                    cursorColor = surfaceBlack
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        RoleToggleCard(
                            selectedRole = selectedRole,
                            onToggle = {
                                selectedRole = if (selectedRole == SignatureRole.REMITENTE) {
                                    SignatureRole.CLIENTE_DESTINATARIO
                                } else {
                                    SignatureRole.REMITENTE
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ThicknessCard(
                            value = strokeWidth,
                            onValueChange = { strokeWidth = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = { showColorPalette = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = surfaceBlack,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, borderGray)
                    ) {
                        Icon(Icons.Outlined.Palette, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Seleccionar color", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .border(1.dp, Color.Black, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .onSizeChanged { canvasSize = it }
                                .pointerInput(selectedColor, strokeWidth) {
                                    detectTapGestures(
                                        onTap = { offset ->
                                            strokes = strokes + SignatureStroke(listOf(offset), selectedColor, strokeWidth)
                                        }
                                    )
                                }
                                .pointerInput(selectedColor, strokeWidth) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            currentStroke = listOf(offset)
                                        },
                                        onDrag = { change, _ ->
                                            currentStroke = currentStroke + change.position
                                        },
                                        onDragEnd = {
                                            if (currentStroke.size > 1) {
                                                strokes = strokes + SignatureStroke(currentStroke, selectedColor, strokeWidth)
                                            }
                                            currentStroke = emptyList()
                                        }
                                    )
                                }
                        ) {
                            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                                drawRect(color = Color.White)
                                strokes.forEach { stroke ->
                                    if (stroke.points.size == 1) {
                                        drawCircle(
                                            color = stroke.color,
                                            radius = stroke.width / 2f,
                                            center = stroke.points.first()
                                        )
                                    } else {
                                        val path = Path().apply {
                                            moveTo(stroke.points.first().x, stroke.points.first().y)
                                            stroke.points.drop(1).forEach { point -> lineTo(point.x, point.y) }
                                        }
                                        drawPath(
                                            path = path,
                                            color = stroke.color,
                                            style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )
                                    }
                                }

                                if (currentStroke.isNotEmpty()) {
                                    val path = Path().apply {
                                        moveTo(currentStroke.first().x, currentStroke.first().y)
                                        currentStroke.drop(1).forEach { point -> lineTo(point.x, point.y) }
                                    }
                                    drawPath(
                                        path = path,
                                        color = selectedColor,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }

                            if (strokes.isEmpty() && currentStroke.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Dibuja aquí tu firma", color = Color.Gray)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = clearCanvas,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.Black
                            ),
                            border = BorderStroke(1.dp, borderGray)
                        ) {
                            Icon(Icons.Default.Delete, null, tint = Color.Black)
                            Spacer(Modifier.width(8.dp))
                            Text("Deshacer", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = {
                                if (signatureName.isBlank()) {
                                    Toast.makeText(context, "Ingresa un nombre para la firma", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (strokes.isEmpty()) {
                                    Toast.makeText(context, "Dibuja una firma antes de guardar", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                scope.launch {
                                    val bitmap = renderBitmap(canvasSize)
                                    val strokeDataList = strokes.map { s ->
                                        SignatureStrokeData(
                                            points = s.points.map { PointData(it.x, it.y) },
                                            colorArgb = s.color.toArgb(),
                                            width = s.width
                                        )
                                    }
                                    
                                    if (signatureId != null) {
                                        signatureRepository.updateSignature(
                                            signatureId,
                                            signatureName.trim(),
                                            selectedRole,
                                            bitmap,
                                            strokeDataList
                                        )
                                        Toast.makeText(context, "Firma actualizada", Toast.LENGTH_SHORT).show()
                                    } else {
                                        signatureRepository.saveSignature(
                                            signatureName.trim(),
                                            selectedRole,
                                            bitmap,
                                            strokeDataList
                                        )
                                        Toast.makeText(context, "Firma guardada", Toast.LENGTH_SHORT).show()
                                    }
                                    onNavigateUp()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = surfaceBlack,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Save, null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Guardar", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showColorPalette) {
        AlertDialog(
            onDismissRequest = { showColorPalette = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Seleccionar color",
                    color = surfaceBlack,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Elige el color de la firma", color = Color.DarkGray)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        palette.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .border(
                                        width = if (selectedColor == color) 2.dp else 1.dp,
                                        color = if (selectedColor == color) surfaceBlack else Color.LightGray,
                                        shape = RoundedCornerShape(50)
                                    )
                                    .background(color, RoundedCornerShape(50))
                                    .clickable { selectedColor = color }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showColorPalette = false },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = surfaceBlack, contentColor = Color.White)
                ) {
                    Text("Listo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showColorPalette = false },
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Cancelar", color = surfaceBlack)
                }
            }
        )
    }
}

@Composable
fun RoleToggleCard(
    selectedRole: SignatureRole,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        modifier = modifier.defaultMinSize(minHeight = 88.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Tipo de firma",
                color = Color.Gray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = selectedRole.displayName,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Toca para cambiar",
                color = Color.Gray,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ThicknessCard(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 88.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "GROSOR",
                color = Color.Gray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 3f..20f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Black,
                    activeTrackColor = Color.Black,
                    inactiveTrackColor = Color.LightGray
                )
            )
        }
    }
}
