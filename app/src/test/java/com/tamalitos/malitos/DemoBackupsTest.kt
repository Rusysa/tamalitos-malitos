package com.tamalitos.malitos

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE, application = Application::class)
class DemoBackupsTest {
    @Test fun allDemoFilesImportIntoSqliteAndRestoreDifferentBalances() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val samples = listOf(
            Triple("demo-03-liquidado.json", 12, 0L),
            Triple("demo-01-sin-anticipo.json", 10, 30_000L),
            Triple("demo-02-con-anticipo.json", 11, 15_000L),
        )
        BusinessStore(context).use { store ->
            for ((file, paymentCount, balance) in samples) {
                val backup = checkNotNull(javaClass.getResourceAsStream("/$file")) { "No se encontró $file" }
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                store.importBackup(backup)
                val orders = store.orders()
                val customers = store.customers().associateBy { it.id }
                assertEquals(file, 10, customers.size)
                assertEquals(file, 10, store.products(includeInactive = true).size)
                assertEquals(file, 10, store.expenses().size)
                assertEquals(file, 10, orders.size)
                assertEquals(file, 10, orders.sumOf { it.items.size })
                assertEquals(file, paymentCount, orders.sumOf { it.payments.size })
                orders.forEach { order -> assertEquals(file, customers[order.customerId]?.name, order.customerName) }
                assertEquals(file, "Mariana Solverde", checkNotNull(store.order(1L)).customerName)
                assertEquals(file, balance, checkNotNull(store.order(1L)).balanceCents)
            }
        }
    }
}
