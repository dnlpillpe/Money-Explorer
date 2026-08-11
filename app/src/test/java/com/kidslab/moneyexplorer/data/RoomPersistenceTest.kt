package com.kidslab.moneyexplorer.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kidslab.moneyexplorer.data.local.AppDatabase
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Comprueba que los datos sobreviven al cierre y reapertura de la base de datos. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RoomPersistenceTest {

    private val fileName = "money_explorer_test.db"

    private fun openDatabase(context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, fileName)
            .addCallback(AppDatabase.seedCallback())
            .allowMainThreadQueries()
            .build()

    @Test
    fun `los movimientos y las metas persisten al reabrir la base de datos`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase(fileName)

        var database = openDatabase(context)
        var repository = MoneyExplorerRepository(database)
        repository.ensureInitialized()
        repository.createGoal("Mi meta guardada", "\uD83C\uDFAF", 30)
        repository.depositToSavings(10)
        val savedBefore = repository.getWallet().savedCoins
        database.close()

        database = openDatabase(context)
        repository = MoneyExplorerRepository(database)

        val goals = database.savingsGoalDao().getGoals()
        assertEquals(1, goals.size)
        assertEquals("Mi meta guardada", goals.first().name)
        assertEquals(savedBefore, repository.getWallet().savedCoins)
        assertTrue(database.transactionDao().getAll().isNotEmpty())

        database.close()
        context.deleteDatabase(fileName)
    }
}
