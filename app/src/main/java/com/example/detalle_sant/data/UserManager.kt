package com.example.detalle_sant.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// IMPORTANTE: Definir esto fuera de la clase para asegurar que sea una instancia única (Singleton)
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserManager(private val context: Context) {

    companion object {
        val USER_NAME_KEY = stringPreferencesKey("USER_NAME")
        val USER_EMAIL_KEY = stringPreferencesKey("USER_EMAIL")
        val USER_PASSWORD_KEY = stringPreferencesKey("USER_PASSWORD")
        val USER_PHONE_KEY = stringPreferencesKey("USER_PHONE")
        val USER_NIT_KEY = stringPreferencesKey("USER_NIT")
        val TOTAL_AMOUNT_KEY = stringPreferencesKey("TOTAL_AMOUNT")
    }

    suspend fun storeUser(name: String, email: String, password: String, phone: String = "", nit: String = "") {
        context.dataStore.edit {
            it[USER_NAME_KEY] = name
            it[USER_EMAIL_KEY] = email
            it[USER_PASSWORD_KEY] = password
            it[USER_PHONE_KEY] = phone
            it[USER_NIT_KEY] = nit
        }
    }

    suspend fun storeTotalAmount(amount: String) {
        context.dataStore.edit {
            it[TOTAL_AMOUNT_KEY] = amount
        }
    }

    val userNameFlow: Flow<String?> = context.dataStore.data.map {
        it[USER_NAME_KEY]
    }

    val userEmailFlow: Flow<String?> = context.dataStore.data.map {
        it[USER_EMAIL_KEY]
    }

    val userPasswordFlow: Flow<String?> = context.dataStore.data.map {
        it[USER_PASSWORD_KEY]
    }

    val userPhoneFlow: Flow<String?> = context.dataStore.data.map {
        it[USER_PHONE_KEY]
    }

    val userNitFlow: Flow<String?> = context.dataStore.data.map {
        it[USER_NIT_KEY]
    }

    val totalAmountFlow: Flow<String?> = context.dataStore.data.map {
        it[TOTAL_AMOUNT_KEY]
    }
}