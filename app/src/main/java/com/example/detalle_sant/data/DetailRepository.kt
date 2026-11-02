package com.example.detalle_sant.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class DetailRepository private constructor(private val context: Context) {

    private val gson = Gson()
    private val fileName = "details_v2.json"
    private val file = File(context.filesDir, fileName)

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _allDetails = MutableStateFlow<List<Detail>>(emptyList())
    val allDetails: StateFlow<List<Detail>> = _allDetails.asStateFlow()

    init {
        repositoryScope.launch {
            loadDetails()
        }
    }

    private suspend fun loadDetails() = withContext(Dispatchers.IO) {
        if (file.exists()) {
            try {
                val jsonString = file.readText()
                val type = object : TypeToken<List<PersistedDetail>>() {}.type
                val persisted: List<PersistedDetail> = gson.fromJson(jsonString, type) ?: emptyList()
                val details = persisted.map { it.toDetail() }
                _allDetails.value = details
            } catch (e: Exception) {
                e.printStackTrace()
                _allDetails.value = emptyList()
            }
        } else {
            _allDetails.value = emptyList()
        }
    }

    suspend fun insertDetail(detail: Detail) {
        withContext(Dispatchers.IO) {
            val currentList = _allDetails.value.toMutableList()
            // Verificar si el detalle ya existe (por ID) para actualizarlo
            val index = currentList.indexOfFirst { it.id == detail.id }
            
            if (index != -1) {
                // Actualizar existente
                currentList[index] = detail
            } else {
                // Insertar nuevo al principio
                currentList.add(0, detail)
            }
            
            _allDetails.value = currentList
            saveToFile(currentList)
        }
    }
    
    suspend fun deleteDetail(detail: Detail) {
        withContext(Dispatchers.IO) {
            val currentList = _allDetails.value.toMutableList()
            currentList.removeIf { it.id == detail.id }
            _allDetails.value = currentList
            saveToFile(currentList)
        }
    }

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        gson.toJson(_allDetails.value)
    }

    suspend fun importJson(json: String) {
        withContext(Dispatchers.IO) {
            val type = object : TypeToken<List<PersistedDetail>>() {}.type
            val imported = gson.fromJson<List<PersistedDetail>>(json, type)
                ?.map { it.toDetail() }
                ?: emptyList()
            _allDetails.value = imported
            saveToFile(imported)
        }
    }
    
    fun getDetailById(id: Long): Detail? {
        return _allDetails.value.find { it.id == id }
    }

    private fun saveToFile(details: List<Detail>) {
        try {
            val jsonString = gson.toJson(details)
            file.writeText(jsonString)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun PersistedDetail.toDetail(): Detail {
        return Detail(
            id = id ?: System.currentTimeMillis(),
            client = client.orEmpty(),
            clientNit = clientNit.orEmpty(),
            clientPhone = clientPhone.orEmpty(),
            items = items.orEmpty().map { item ->
                InvoiceItem(
                    id = item.id ?: System.currentTimeMillis(),
                    equipment = item.equipment.orEmpty(),
                    brand = item.brand.orEmpty(),
                    model = item.model.orEmpty(),
                    fault = item.fault.orEmpty(),
                    repair = item.repair.orEmpty(),
                    totalAmount = item.totalAmount.orEmpty()
                )
            },
            status = status ?: DetailStatus.PENDING,
            date = date ?: System.currentTimeMillis(),
            receptionDate = receptionDate.orEmpty(),
            deliveryDate = deliveryDate.orEmpty(),
            noteComment = noteComment.orEmpty(),
            noteEnabled = noteEnabled ?: true,
            signaturesEnabled = signaturesEnabled ?: true,
            senderSignatureId = senderSignatureId,
            customerSignatureId = customerSignatureId
        )
    }

    private data class PersistedInvoiceItem(
        val id: Long? = null,
        val equipment: String? = null,
        val brand: String? = null,
        val model: String? = null,
        val fault: String? = null,
        val repair: String? = null,
        val totalAmount: String? = null
    )

    private data class PersistedDetail(
        val id: Long? = null,
        val client: String? = null,
        val clientNit: String? = null,
        val clientPhone: String? = null,
        val items: List<PersistedInvoiceItem>? = null,
        val status: DetailStatus? = null,
        val date: Long? = null,
        val receptionDate: String? = null,
        val deliveryDate: String? = null,
        val noteComment: String? = null,
        val noteEnabled: Boolean? = null,
        val signaturesEnabled: Boolean? = null,
        val senderSignatureId: Long? = null,
        val customerSignatureId: Long? = null
    )

    companion object {
        @Volatile
        private var INSTANCE: DetailRepository? = null

        fun getInstance(context: Context): DetailRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = DetailRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}