package com.example.detalle_sant.data

// Modelo de datos para un Item individual (Servicio/Reparación)
data class InvoiceItem(
    val id: Long = System.currentTimeMillis(),
    val equipment: String, // Equipo Electrónico
    val brand: String,     // Marca
    val model: String,     // Modelo
    val fault: String,     // Falla
    val repair: String,     // Reparacion
    val totalAmount: String = "" // Total específico para este item
)

// Estado del Detalle
enum class DetailStatus {
    PENDING,
    FINISHED
}

enum class SignatureRole {
    REMITENTE,
    CLIENTE_DESTINATARIO;

    val displayName: String
        get() = when (this) {
            REMITENTE -> "FIRMA REMITENTE"
            CLIENTE_DESTINATARIO -> "FIRMA CLIENTE/DESTINATARIO"
        }
}

data class SavedSignature(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val role: SignatureRole = SignatureRole.REMITENTE,
    val fileName: String,
    val createdAt: Long = System.currentTimeMillis(),
    val strokes: List<SignatureStrokeData> = emptyList()
)

data class Customer(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val nit: String = "",
    val phone: String = ""
)

data class SignatureStrokeData(
    val points: List<PointData>,
    val colorArgb: Int,
    val width: Float
)

data class PointData(
    val x: Float,
    val y: Float
)

// El modelo de datos que usarán las Vistas (Screens).
data class Detail(
    val id: Long = 0,
    val client: String, // "Cliente"
    val clientNit: String,
    val clientPhone: String,
    val items: List<InvoiceItem>,
    val status: DetailStatus,
    val date: Long,
    val receptionDate: String = "",
    val deliveryDate: String = "",
    val noteComment: String = "",
    val noteEnabled: Boolean = true,
    val signaturesEnabled: Boolean = true,
    val senderSignatureId: Long? = null,
    val customerSignatureId: Long? = null
    // Se elimina totalAmount global de Detail
)

data class DetailDraft(
    val client: String = "",
    val clientNit: String = "",
    val clientPhone: String = "",
    val receptionDate: String = "",
    val deliveryDate: String = "",
    val noteComment: String = "",
    val noteEnabled: Boolean = true,
    val noteListModeEnabled: Boolean = false,
    val signaturesEnabled: Boolean = true,
    val equipment: String = "",
    val brand: String = "",
    val model: String = "",
    val fault: String = "",
    val repair: String = "",
    val itemTotal: String = "",
    val items: List<InvoiceItem> = emptyList(),
    val itemBeingEditedId: Long? = null,
    val senderSignatureId: Long? = null,
    val customerSignatureId: Long? = null
)
