package com.example.detalle_sant.data

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class DataTransferManager(context: Context) {
    private val appContext = context.applicationContext
    private val customerRepository = CustomerRepository.getInstance(appContext)
    private val detailRepository = DetailRepository.getInstance(appContext)
    private val signatureRepository = SignatureRepository.getInstance(appContext)

    suspend fun exportTo(outputStream: OutputStream) {
        ZipOutputStream(BufferedOutputStream(outputStream)).use { zip ->
            writeTextEntry(zip, "customers.json", customerRepository.exportJson())
            writeTextEntry(zip, "details.json", detailRepository.exportJson())
            writeTextEntry(zip, "signatures.json", signatureRepository.exportJson())

            val signatures = signatureRepository.allSignatures.value
            signatures.forEach { signature ->
                val file = signatureRepository.getSignatureFile(signature)
                if (file.exists()) {
                    zip.putNextEntry(ZipEntry("signatures/${signature.fileName}"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
    }

    suspend fun importFrom(inputStream: InputStream) {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(BufferedInputStream(inputStream)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zip.readBytes()
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val customers = entries["customers.json"]?.toString(Charsets.UTF_8)
            ?: error("La copia no contiene clientes.")
        val details = entries["details.json"]?.toString(Charsets.UTF_8)
            ?: error("La copia no contiene historial.")
        val signatures = entries["signatures.json"]?.toString(Charsets.UTF_8)
            ?: error("La copia no contiene firmas.")

        customerRepository.importJson(customers)
        detailRepository.importJson(details)
        val signatureStreams = entries
            .filterKeys { it.startsWith("signatures/") }
            .mapKeys { it.key.removePrefix("signatures/") }
            .mapValues { it.value.inputStream() }
        signatureRepository.importJson(signatures, signatureStreams)
    }

    suspend fun exportTo(context: Context, uri: Uri) {
        context.contentResolver.openOutputStream(uri)?.use { exportTo(it) }
            ?: error("No se pudo abrir el destino de exportación.")
    }

    suspend fun importFrom(context: Context, uri: Uri) {
        context.contentResolver.openInputStream(uri)?.use { importFrom(it) }
            ?: error("No se pudo abrir el archivo seleccionado.")
    }

    private fun writeTextEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }
}
