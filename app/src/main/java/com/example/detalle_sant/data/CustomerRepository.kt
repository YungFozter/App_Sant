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

class CustomerRepository private constructor(private val context: Context) {

    private val gson = Gson()
    private val fileName = "customers_v1.json"
    private val file = File(context.filesDir, fileName)

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _allCustomers = MutableStateFlow<List<Customer>>(emptyList())
    val allCustomers: StateFlow<List<Customer>> = _allCustomers.asStateFlow()

    init {
        repositoryScope.launch {
            loadCustomers()
        }
    }

    private suspend fun loadCustomers() = withContext(Dispatchers.IO) {
        if (file.exists()) {
            try {
                val jsonString = file.readText()
                val type = object : TypeToken<List<PersistedCustomer>>() {}.type
                val persisted: List<PersistedCustomer> = gson.fromJson(jsonString, type) ?: emptyList()
                val customers = persisted.map { it.toCustomer() }
                _allCustomers.value = customers.sortedBy { it.name }
            } catch (e: Exception) {
                e.printStackTrace()
                _allCustomers.value = emptyList()
            }
        } else {
            _allCustomers.value = emptyList()
        }
    }

    suspend fun insertCustomer(customer: Customer) {
        withContext(Dispatchers.IO) {
            val currentList = _allCustomers.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == customer.id }
            
            if (index != -1) {
                currentList[index] = customer
            } else {
                currentList.add(customer)
            }
            
            val sortedList = currentList.sortedBy { it.name }
            _allCustomers.value = sortedList
            saveToFile(sortedList)
        }
    }
    
    suspend fun deleteCustomer(customer: Customer) {
        withContext(Dispatchers.IO) {
            val currentList = _allCustomers.value.toMutableList()
            currentList.removeIf { it.id == customer.id }
            _allCustomers.value = currentList
            saveToFile(currentList)
        }
    }

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        gson.toJson(_allCustomers.value)
    }

    suspend fun importJson(json: String) {
        withContext(Dispatchers.IO) {
            val type = object : TypeToken<List<PersistedCustomer>>() {}.type
            val imported = gson.fromJson<List<PersistedCustomer>>(json, type)
                ?.map { it.toCustomer() }
                ?.sortedBy { it.name }
                ?: emptyList()
            _allCustomers.value = imported
            saveToFile(imported)
        }
    }

    private fun saveToFile(customers: List<Customer>) {
        try {
            val jsonString = gson.toJson(customers)
            file.writeText(jsonString)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun PersistedCustomer.toCustomer(): Customer {
        return Customer(
            id = id ?: System.currentTimeMillis(),
            name = name.orEmpty(),
            nit = nit.orEmpty(),
            phone = phone.orEmpty()
        )
    }

    private data class PersistedCustomer(
        val id: Long? = null,
        val name: String? = null,
        val nit: String? = null,
        val phone: String? = null
    )

    companion object {
        @Volatile
        private var INSTANCE: CustomerRepository? = null

        fun getInstance(context: Context): CustomerRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = CustomerRepository(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
