package com.example.detalle_sant.data

import android.content.Context
import android.graphics.Bitmap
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
import java.io.FileOutputStream
import java.io.InputStream

class SignatureRepository private constructor(private val context: Context) {

    private val gson = Gson()
    private val fileName = "signatures_v1.json"
    private val storageFile = File(context.filesDir, fileName)
    private val signaturesDir = File(context.filesDir, "signatures").apply { mkdirs() }

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _allSignatures = MutableStateFlow<List<SavedSignature>>(emptyList())
    val allSignatures: StateFlow<List<SavedSignature>> = _allSignatures.asStateFlow()

    init {
        repositoryScope.launch {
            loadSignatures()
        }
    }

    private suspend fun loadSignatures() = withContext(Dispatchers.IO) {
        if (!storageFile.exists()) {
            _allSignatures.value = emptyList()
            return@withContext
        }

        val signatures = try {
            val jsonString = storageFile.readText()
            val type = object : TypeToken<List<PersistedSignature>>() {}.type
            val persisted: List<PersistedSignature> = gson.fromJson(jsonString, type) ?: emptyList()
            persisted.map { it.toSavedSignature() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }

        _allSignatures.value = signatures.filter { File(signaturesDir, it.fileName).exists() }
    }

    private fun PersistedSignature.toSavedSignature(): SavedSignature {
        return SavedSignature(
            id = id ?: System.currentTimeMillis(),
            name = name.orEmpty(),
            role = role ?: SignatureRole.REMITENTE,
            fileName = fileName.orEmpty(),
            createdAt = createdAt ?: System.currentTimeMillis(),
            strokes = strokes?.map { stroke ->
                SignatureStrokeData(
                    points = stroke.points?.map { PointData(it.x ?: 0f, it.y ?: 0f) } ?: emptyList(),
                    colorArgb = stroke.colorArgb ?: 0xFF000000.toInt(),
                    width = stroke.width ?: 8f
                )
            } ?: emptyList()
        )
    }

    private data class PersistedPointData(val x: Float? = null, val y: Float? = null)
    private data class PersistedStrokeData(
        val points: List<PersistedPointData>? = null,
        val colorArgb: Int? = null,
        val width: Float? = null
    )
    private data class PersistedSignature(
        val id: Long? = null,
        val name: String? = null,
        val role: SignatureRole? = null,
        val fileName: String? = null,
        val createdAt: Long? = null,
        val strokes: List<PersistedStrokeData>? = null
    )

    suspend fun saveSignature(
        name: String,
        role: SignatureRole,
        bitmap: Bitmap,
        strokes: List<SignatureStrokeData> = emptyList()
    ): SavedSignature {
        return withContext(Dispatchers.IO) {
            val id = System.currentTimeMillis()
            val fileName = "signature_$id.png"
            val file = File(signaturesDir, fileName)

            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            }

            val signature = SavedSignature(
                id = id,
                name = name,
                role = role,
                fileName = fileName,
                createdAt = System.currentTimeMillis(),
                strokes = strokes
            )

            val currentList = _allSignatures.value.toMutableList()
            currentList.add(0, signature)
            _allSignatures.value = currentList
            saveToFile(currentList)
            signature
        }
    }

    suspend fun updateSignature(
        id: Long,
        name: String,
        role: SignatureRole,
        bitmap: Bitmap,
        strokes: List<SignatureStrokeData>
    ) {
        withContext(Dispatchers.IO) {
            val currentList = _allSignatures.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1) {
                val oldSignature = currentList[index]
                val fileName = oldSignature.fileName
                val file = File(signaturesDir, fileName)

                FileOutputStream(file).use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }

                val updatedSignature = oldSignature.copy(
                    name = name,
                    role = role,
                    strokes = strokes
                )
                currentList[index] = updatedSignature
                _allSignatures.value = currentList
                saveToFile(currentList)
            }
        }
    }

    suspend fun deleteSignature(id: Long) {
        withContext(Dispatchers.IO) {
            val currentList = _allSignatures.value.toMutableList()
            val signature = currentList.find { it.id == id }
            if (signature != null) {
                val file = File(signaturesDir, signature.fileName)
                if (file.exists()) {
                    file.delete()
                }
                currentList.remove(signature)
                _allSignatures.value = currentList
                saveToFile(currentList)
            }
        }
    }

    fun getSignatureById(id: Long): SavedSignature? {
        return _allSignatures.value.find { it.id == id }
    }

    fun getSignatureFile(signature: SavedSignature): File {
        return File(signaturesDir, signature.fileName)
    }

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        gson.toJson(_allSignatures.value)
    }

    suspend fun importJson(json: String, files: Map<String, InputStream>) {
        withContext(Dispatchers.IO) {
            val type = object : TypeToken<List<PersistedSignature>>() {}.type
            val imported = gson.fromJson<List<PersistedSignature>>(json, type)
                ?.map { it.toSavedSignature() }
                ?: emptyList()

            signaturesDir.listFiles()?.forEach { it.delete() }
            imported.forEach { signature ->
                files[signature.fileName]?.use { input ->
                    File(signaturesDir, signature.fileName).outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }

            val validSignatures = imported.filter { File(signaturesDir, it.fileName).exists() }
            _allSignatures.value = validSignatures
            saveToFile(validSignatures)
        }
    }

    private fun saveToFile(signatures: List<SavedSignature>) {
        storageFile.writeText(gson.toJson(signatures))
    }

    companion object {
        @Volatile
        private var INSTANCE: SignatureRepository? = null

        fun getInstance(context: Context): SignatureRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = SignatureRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
