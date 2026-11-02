package com.example.detalle_sant

import com.example.detalle_sant.data.Customer
import com.example.detalle_sant.data.DetailDraft
import com.example.detalle_sant.data.DetailDraftStore
import com.example.detalle_sant.data.InvoiceItem
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CreateDetailDraftTest {

    @Before
    fun setup() {
        DetailDraftStore.clear("user_owner1@example.com_new_detail")
        DetailDraftStore.clear("user_owner2@example.com_new_detail")
    }

    @Test
    fun testDraftIsolationBetweenOwners() {
        val owner1Key = "user_owner1@example.com_new_detail"
        val owner2Key = "user_owner2@example.com_new_detail"

        val draftOwner1 = DetailDraft(
            client = "Empresa Alpha",
            clientNit = "1234567019",
            clientPhone = "70011223",
            equipment = "Laptop Dell",
            brand = "Dell",
            model = "Inspiron 15",
            fault = "No enciende",
            repair = "Cambio de mosfet",
            itemTotal = "350",
            items = listOf(
                InvoiceItem(
                    id = 1001L,
                    equipment = "Laptop Dell",
                    brand = "Dell",
                    model = "Inspiron 15",
                    fault = "No enciende",
                    repair = "Cambio de mosfet",
                    totalAmount = "350"
                )
            )
        )

        val draftOwner2 = DetailDraft(
            client = "Taller Beta",
            clientNit = "9876543011",
            clientPhone = "79988776",
            equipment = "Smart TV Samsung",
            brand = "Samsung",
            model = "QLED 55",
            fault = "Pantalla oscura",
            repair = "Cambio de tira LED",
            itemTotal = "500",
            items = emptyList()
        )

        // Guardar ambos borradores
        DetailDraftStore.save(owner1Key, draftOwner1)
        DetailDraftStore.save(owner2Key, draftOwner2)

        // Verificar que cada dueño recupere exclusivamente su propio borrador
        val retrieved1 = DetailDraftStore.get(owner1Key)
        val retrieved2 = DetailDraftStore.get(owner2Key)

        assertNotNull(retrieved1)
        assertNotNull(retrieved2)
        assertEquals("Empresa Alpha", retrieved1?.client)
        assertEquals("Laptop Dell", retrieved1?.equipment)
        assertEquals(1, retrieved1?.items?.size)

        assertEquals("Taller Beta", retrieved2?.client)
        assertEquals("Smart TV Samsung", retrieved2?.equipment)
        assertEquals(0, retrieved2?.items?.size)

        // Borrar borrador de Owner 1 y asegurar que Owner 2 sigue intacto
        DetailDraftStore.clear(owner1Key)
        assertNull(DetailDraftStore.get(owner1Key))
        assertNotNull(DetailDraftStore.get(owner2Key))
        assertEquals("Taller Beta", DetailDraftStore.get(owner2Key)?.client)
    }

    @Test
    fun testCustomerMatchingLogic() {
        val customers = listOf(
            Customer(id = 1L, name = "Juan Perez", nit = "11223344", phone = "71234567"),
            Customer(id = 2L, name = "Maria Lopez", nit = "55667788", phone = "72345678")
        )

        // Match por NIT
        val matchByNit = customers.find {
            (it.name.isNotBlank() && it.name.trim().equals("Otro Nombre", ignoreCase = true)) ||
            (it.nit.isNotBlank() && it.nit.trim() == "11223344") ||
            (it.phone.isNotBlank() && it.phone.trim() == "00000000")
        }
        assertNotNull(matchByNit)
        assertEquals(1L, matchByNit?.id)

        // Match por Nombre case insensitive
        val matchByName = customers.find {
            (it.name.isNotBlank() && it.name.trim().equals("maria lopez", ignoreCase = true)) ||
            (it.nit.isNotBlank() && it.nit.trim() == "99999999") ||
            (it.phone.isNotBlank() && it.phone.trim() == "00000000")
        }
        assertNotNull(matchByName)
        assertEquals(2L, matchByName?.id)

        // Sin coincidencia
        val noMatch = customers.find {
            (it.name.isNotBlank() && it.name.trim().equals("Carlos Sanchez", ignoreCase = true)) ||
            (it.nit.isNotBlank() && it.nit.trim() == "99999999") ||
            (it.phone.isNotBlank() && it.phone.trim() == "73333333")
        }
        assertNull(noMatch)
    }
}
