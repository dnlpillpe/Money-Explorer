package com.kidslab.moneyexplorer.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kidslab.moneyexplorer.data.local.AppDatabase
import com.kidslab.moneyexplorer.data.local.SeedData
import com.kidslab.moneyexplorer.data.local.entity.TransactionType
import com.kidslab.moneyexplorer.data.repository.MoneyExplorerRepository
import com.kidslab.moneyexplorer.domain.BadgeEvaluator
import com.kidslab.moneyexplorer.domain.BudgetSplit
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pruebas de integracion del repositorio sobre una base de datos Room en memoria.
 * Cubren las reglas criticas del MVP: saldo, compras, metas, presupuesto e insignias.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MoneyExplorerRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: MoneyExplorerRepository

    private val fixedNow = 1_700_000_000_000L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .addCallback(AppDatabase.seedCallback())
            .allowMainThreadQueries()
            .build()
        repository = MoneyExplorerRepository(database) { fixedNow }
    }

    @After
    fun tearDown() {
        database.close()
    }

    // --------------------------------------------------------------- semilla

    @Test
    fun `los datos semilla cargan tienda preguntas e insignias`() = runTest {
        repository.ensureInitialized()
        assertTrue(database.shopItemDao().countItems() >= 18)
        assertTrue(database.quizDao().countQuestions() >= 20)
        assertTrue(database.badgeDao().getBadges().size >= 7)
    }

    @Test
    fun `el saldo inicial son las monedas de bienvenida`() = runTest {
        val wallet = repository.getWallet()
        assertEquals(SeedData.WELCOME_COINS, wallet.availableCoins)
        assertEquals(0, wallet.savedCoins)
    }

    // -------------------------------------------------------------- ingresos

    @Test
    fun `registrar ingreso suma la asignacion semanal`() = runTest {
        val result = repository.claimWeeklyAllowance()
        assertTrue(result.success)
        val wallet = repository.getWallet()
        assertEquals(SeedData.WELCOME_COINS + SeedData.WEEKLY_ALLOWANCE, wallet.availableCoins)
        assertTrue(database.transactionDao().countByType(TransactionType.INCOME.name) >= 1)
    }

    @Test
    fun `la asignacion no se puede cobrar dos veces la misma semana`() = runTest {
        repository.claimWeeklyAllowance()
        val second = repository.claimWeeklyAllowance()
        assertFalse(second.success)
        assertEquals(
            SeedData.WELCOME_COINS + SeedData.WEEKLY_ALLOWANCE,
            repository.getWallet().availableCoins
        )
    }

    // --------------------------------------------------------------- compras

    @Test
    fun `realizar una compra descuenta monedas y deja registro`() = runTest {
        repository.claimWeeklyAllowance()
        val item = database.shopItemDao().getItems().first { it.price <= 10 }
        val before = repository.getWallet().availableCoins

        val result = repository.purchase(item)

        assertTrue(result.success)
        assertEquals(before - item.price, repository.getWallet().availableCoins)
        assertEquals(1, database.transactionDao().countByType(TransactionType.PURCHASE.name))
    }

    @Test
    fun `no se permite comprar por encima del saldo`() = runTest {
        val expensive = database.shopItemDao().getItems().maxByOrNull { it.price }!!
        val before = repository.getWallet().availableCoins

        val result = repository.purchase(expensive)

        assertFalse(result.success)
        assertEquals(before, repository.getWallet().availableCoins)
        assertEquals(0, database.transactionDao().countByType(TransactionType.PURCHASE.name))
    }

    @Test
    fun `el saldo nunca queda negativo tras muchas compras`() = runTest {
        val item = database.shopItemDao().getItems().first { it.price <= 10 }
        repeat(20) { repository.purchase(item) }
        assertTrue(repository.getWallet().availableCoins >= 0)
    }

    // ----------------------------------------------------------- presupuesto

    @Test
    fun `un reparto que cabe en el saldo se aplica correctamente`() = runTest {
        val split = BudgetSplit(save = 10, spend = 5, share = 5)
        val result = repository.applyBudget(split)

        assertTrue(result.success)
        val wallet = repository.getWallet()
        assertEquals(SeedData.WELCOME_COINS - 15, wallet.availableCoins)
        assertEquals(10, wallet.savedCoins)
        assertEquals(1, database.budgetDao().countBudgets())
    }

    @Test
    fun `un reparto mayor que el saldo se rechaza`() = runTest {
        val result = repository.applyBudget(BudgetSplit(save = 20, spend = 20, share = 20))
        assertFalse(result.success)
        assertEquals(0, database.budgetDao().countBudgets())
        assertEquals(SeedData.WELCOME_COINS, repository.getWallet().availableCoins)
    }

    @Test
    fun `repartir todas las monedas da la insignia de presupuesto perfecto`() = runTest {
        repository.applyBudget(BudgetSplit(save = 10, spend = 5, share = 5))
        assertEquals(1, database.budgetDao().countPerfectBudgets())
        assertEquals(1, database.badgeDao().countByCode(BadgeEvaluator.PRESUPUESTO_PERFECTO))
    }

    // ------------------------------------------------------------ hucha

    @Test
    fun `retirar del ahorro devuelve monedas al monedero`() = runTest {
        repository.depositToSavings(10)
        val result = repository.withdrawFromSavings(10)

        assertTrue(result.success)
        val wallet = repository.getWallet()
        assertEquals(SeedData.WELCOME_COINS, wallet.availableCoins)
        assertEquals(0, wallet.savedCoins)
        assertEquals(1, database.transactionDao().countByType(TransactionType.WITHDRAWAL.name))
    }

    @Test
    fun `no se puede retirar mas ahorro del que hay`() = runTest {
        val result = repository.withdrawFromSavings(999)
        assertFalse(result.success)
        assertEquals(0, repository.getWallet().savedCoins)
    }

    // ----------------------------------------------------------------- metas

    @Test
    fun `aportar a una meta aumenta su progreso`() = runTest {
        repository.createGoal("Patines", "\uD83D\uDEFC", 40)
        val goal = database.savingsGoalDao().getGoals().first()

        val result = repository.contributeToGoal(goal.id, 20)

        assertTrue(result.success)
        val updated = database.savingsGoalDao().getGoal(goal.id)!!
        assertEquals(20, updated.currentAmount)
        assertFalse(updated.completed)
        assertEquals(SeedData.WELCOME_COINS - 20, repository.getWallet().availableCoins)
    }

    @Test
    fun `no se puede aportar mas de lo disponible`() = runTest {
        repository.createGoal("Bici", "\uD83D\uDEB2", 100)
        val goal = database.savingsGoalDao().getGoals().first()

        val result = repository.contributeToGoal(goal.id, 100)

        assertFalse(result.success)
        assertEquals(0, database.savingsGoalDao().getGoal(goal.id)!!.currentAmount)
    }

    @Test
    fun `completar una meta la marca y entrega la insignia`() = runTest {
        repository.createGoal("Libro", "\uD83D\uDCDA", 20)
        val goal = database.savingsGoalDao().getGoals().first()

        repository.contributeToGoal(goal.id, 20)

        val updated = database.savingsGoalDao().getGoal(goal.id)!!
        assertTrue(updated.completed)
        assertEquals(1, database.badgeDao().countByCode(BadgeEvaluator.META_CUMPLIDA))
    }

    @Test
    fun `solo se permiten tres metas a la vez`() = runTest {
        repository.createGoal("Meta 1", "\uD83C\uDFAF", 20)
        repository.createGoal("Meta 2", "\uD83C\uDFAF", 20)
        repository.createGoal("Meta 3", "\uD83C\uDFAF", 20)
        val fourth = repository.createGoal("Meta 4", "\uD83C\uDFAF", 20)

        assertFalse(fourth.success)
        assertEquals(3, database.savingsGoalDao().countGoals())
    }

    // ------------------------------------------------------------- minijuego

    @Test
    fun `clasificar bien una necesidad cuenta como acierto`() = runTest {
        val need = database.quizDao().getQuestions().first { it.isNeed }
        val result = repository.answerQuiz(need.id, answeredNeed = true)

        assertTrue(result.correct)
        assertEquals(1, database.quizDao().countCorrectAttempts())
    }

    @Test
    fun `clasificar mal un deseo cuenta como fallo pero se registra`() = runTest {
        val want = database.quizDao().getQuestions().first { !it.isNeed }
        val result = repository.answerQuiz(want.id, answeredNeed = true)

        assertFalse(result.correct)
        assertEquals(1, database.quizDao().countAttempts())
        assertEquals(0, database.quizDao().countCorrectAttempts())
    }

    @Test
    fun `cinco aciertos entregan la insignia de decisiones`() = runTest {
        database.quizDao().getQuestions().filter { it.isNeed }.take(5).forEach {
            repository.answerQuiz(it.id, answeredNeed = true)
        }
        assertEquals(1, database.badgeDao().countByCode(BadgeEvaluator.DECISIONES_5))
    }

    // ------------------------------------------------------------- insignias

    @Test
    fun `una insignia nunca se entrega dos veces`() = runTest {
        repository.depositToSavings(10)
        assertEquals(1, database.badgeDao().countByCode(BadgeEvaluator.PRIMER_AHORRO))

        val secondRound = repository.refreshBadges()
        val thirdRound = repository.refreshBadges()

        assertTrue(secondRound.isEmpty())
        assertTrue(thirdRound.isEmpty())
        assertEquals(1, database.badgeDao().countByCode(BadgeEvaluator.PRIMER_AHORRO))
    }

    @Test
    fun `el onboarding guarda avatar nombre y primera meta`() = runTest {
        repository.completeOnboarding(
            name = "Ana",
            avatarEmoji = "\uD83D\uDC3C",
            goalName = "Una bicicleta",
            goalEmoji = "\uD83D\uDEB2",
            goalTarget = 120
        )
        val profile = repository.getProfile()
        assertEquals("Ana", profile.name)
        assertTrue(profile.onboardingDone)
        assertEquals(1, database.savingsGoalDao().countGoals())
    }

    @Test
    fun `la experiencia sube y con ella el nivel`() = runTest {
        repeat(12) {
            val need = database.quizDao().getQuestions().first { q -> q.isNeed }
            repository.answerQuiz(need.id, answeredNeed = true)
        }
        val profile = repository.getProfile()
        assertTrue(profile.experience >= 120)
        assertTrue(profile.level >= 2)
    }
}
