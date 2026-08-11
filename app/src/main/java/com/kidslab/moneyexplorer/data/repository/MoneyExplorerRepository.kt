package com.kidslab.moneyexplorer.data.repository

import com.kidslab.moneyexplorer.data.local.AppDatabase
import com.kidslab.moneyexplorer.data.local.SeedData
import com.kidslab.moneyexplorer.data.local.entity.Badge
import com.kidslab.moneyexplorer.data.local.entity.Budget
import com.kidslab.moneyexplorer.data.local.entity.GoalContribution
import com.kidslab.moneyexplorer.data.local.entity.QuizAttempt
import com.kidslab.moneyexplorer.data.local.entity.QuizQuestion
import com.kidslab.moneyexplorer.data.local.entity.SavingsGoal
import com.kidslab.moneyexplorer.data.local.entity.ShopItem
import com.kidslab.moneyexplorer.data.local.entity.Transaction
import com.kidslab.moneyexplorer.data.local.entity.TransactionType
import com.kidslab.moneyexplorer.data.local.entity.UserBadge
import com.kidslab.moneyexplorer.data.local.entity.UserProfile
import com.kidslab.moneyexplorer.data.local.entity.Wallet
import com.kidslab.moneyexplorer.domain.BadgeEvaluator
import com.kidslab.moneyexplorer.domain.BudgetCalculator
import com.kidslab.moneyexplorer.domain.BudgetSplit
import com.kidslab.moneyexplorer.domain.RewardsCalculator
import com.kidslab.moneyexplorer.domain.StarterGoals
import com.kidslab.moneyexplorer.domain.UserStats
import com.kidslab.moneyexplorer.domain.WalletRules
import kotlinx.coroutines.flow.Flow

/**
 * Unica puerta de entrada a los datos de Money Explorer.
 *
 * Aqui viven las reglas duras: el saldo nunca es negativo, no se compra por encima
 * del saldo y una insignia no se entrega dos veces.
 */
class MoneyExplorerRepository(
    private val database: AppDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {

    private val profileDao = database.userProfileDao()
    private val walletDao = database.walletDao()
    private val transactionDao = database.transactionDao()
    private val goalDao = database.savingsGoalDao()
    private val budgetDao = database.budgetDao()
    private val quizDao = database.quizDao()
    private val badgeDao = database.badgeDao()
    private val shopDao = database.shopItemDao()

    // ---------------------------------------------------------------- lecturas

    fun observeProfile(): Flow<UserProfile?> = profileDao.observeProfile()
    fun observeWallet(): Flow<Wallet?> = walletDao.observeWallet()
    fun observeTransactions(): Flow<List<Transaction>> = transactionDao.observeAll()
    fun observeGoals(): Flow<List<SavingsGoal>> = goalDao.observeGoals()
    fun observeShopItems(): Flow<List<ShopItem>> = shopDao.observeItems()
    fun observeQuizQuestions(): Flow<List<QuizQuestion>> = quizDao.observeQuestions()
    fun observeBadges(): Flow<List<Badge>> = badgeDao.observeBadges()
    fun observeUserBadges(): Flow<List<UserBadge>> = badgeDao.observeUserBadges()
    fun observeBudgets(): Flow<List<Budget>> = budgetDao.observeBudgets()
    fun observeCorrectAnswers(): Flow<Int> = quizDao.observeCorrectCount()
    fun observeAnswerCount(): Flow<Int> = quizDao.observeAttemptCount()

    suspend fun getWallet(): Wallet = requireWallet()
    suspend fun getProfile(): UserProfile = requireProfile()

    /**
     * Garantiza que existan el perfil, el monedero y el catalogo de insignias.
     * Es idempotente: se puede llamar tantas veces como haga falta.
     */
    suspend fun ensureInitialized() {
        if (profileDao.getProfile() == null) {
            profileDao.insert(UserProfile(createdAt = clock()))
        }
        if (walletDao.getWallet() == null) {
            walletDao.insert(
                Wallet(
                    availableCoins = SeedData.WELCOME_COINS,
                    totalEarned = SeedData.WELCOME_COINS
                )
            )
        }
        if (badgeDao.getBadges().isEmpty()) {
            SeedData.badges.forEach { seed ->
                badgeDao.insertBadge(
                    Badge(
                        code = seed.code,
                        name = seed.name,
                        description = seed.description,
                        emoji = seed.emoji
                    )
                )
            }
        }
    }

    private suspend fun requireProfile(): UserProfile {
        ensureInitialized()
        return profileDao.getProfile() ?: UserProfile(createdAt = clock())
    }

    private suspend fun requireWallet(): Wallet {
        ensureInitialized()
        return walletDao.getWallet() ?: Wallet()
    }

    // ------------------------------------------------------------- bienvenida

    /** Guarda el avatar, el nombre opcional y la meta inicial elegida. */
    suspend fun completeOnboarding(
        name: String,
        avatarEmoji: String,
        goalName: String,
        goalEmoji: String,
        goalTarget: Int
    ): OperationResult {
        val profile = requireProfile()
        profileDao.update(
            profile.copy(
                name = name.trim().take(20),
                avatarEmoji = avatarEmoji,
                onboardingDone = true,
                createdAt = if (profile.createdAt == 0L) clock() else profile.createdAt
            )
        )
        if (goalDao.countGoals() == 0) {
            goalDao.insert(
                SavingsGoal(
                    name = goalName.ifBlank { "Mi primera meta" }.take(24),
                    emoji = goalEmoji,
                    targetAmount = goalTarget.coerceIn(StarterGoals.MIN_TARGET, StarterGoals.MAX_TARGET),
                    createdAt = clock()
                )
            )
        }
        addExperience(RewardsCalculator.XP_ONBOARDING)
        return OperationResult.ok("Bienvenido a Money Explorer")
    }

    // --------------------------------------------------------------- ingresos

    /** Indica si ya ha pasado una semana desde la ultima asignacion. */
    fun isAllowanceAvailable(wallet: Wallet, now: Long = clock()): Boolean {
        if (wallet.lastAllowanceAt == 0L) return true
        return now - wallet.lastAllowanceAt >= WEEK_IN_MILLIS
    }

    /** Entrega la asignacion ficticia semanal. */
    suspend fun claimWeeklyAllowance(): OperationResult {
        val wallet = requireWallet()
        val now = clock()
        if (!isAllowanceAvailable(wallet, now)) {
            return OperationResult.rejected("Tu asignacion llega dentro de unos dias")
        }
        val amount = SeedData.WEEKLY_ALLOWANCE
        walletDao.update(
            wallet.copy(
                availableCoins = WalletRules.applyIncome(wallet.availableCoins, amount),
                totalEarned = wallet.totalEarned + amount,
                lastAllowanceAt = now
            )
        )
        transactionDao.insert(
            Transaction(
                type = TransactionType.INCOME,
                amount = amount,
                description = "Asignacion semanal",
                emoji = "\uD83D\uDCB0",
                createdAt = now
            )
        )
        val badges = refreshBadges()
        return OperationResult.ok("Has recibido $amount Monedas Explorer", badges)
    }

    // ----------------------------------------------------------------- tienda

    /** Compra un producto ficticio. Rechaza la compra si no hay saldo suficiente. */
    suspend fun purchase(itemId: Long): OperationResult {
        val item = shopDao.getItem(itemId)
            ?: return OperationResult.rejected("Ese producto ya no esta en la tienda")
        return purchase(item)
    }

    suspend fun purchase(item: ShopItem): OperationResult {
        val wallet = requireWallet()
        if (!WalletRules.canSpend(wallet.availableCoins, item.price)) {
            return OperationResult.rejected(
                "Te faltan ${item.price - wallet.availableCoins} monedas. Prueba a ahorrar un poco mas."
            )
        }
        val now = clock()
        walletDao.update(
            wallet.copy(
                availableCoins = WalletRules.applySpend(wallet.availableCoins, item.price),
                totalSpent = wallet.totalSpent + item.price
            )
        )
        transactionDao.insert(
            Transaction(
                type = TransactionType.PURCHASE,
                amount = item.price,
                description = item.name,
                emoji = item.emoji,
                createdAt = now
            )
        )
        addExperience(RewardsCalculator.XP_PURCHASE)
        val badges = refreshBadges()
        return OperationResult.ok(item.reflection, badges)
    }

    // ------------------------------------------------------------ presupuesto

    /**
     * Aplica el reparto del presupuesto:
     * lo de "ahorrar" pasa a la hucha, lo de "compartir" sale del monedero
     * y lo de "gastar" se queda disponible para la tienda.
     */
    suspend fun applyBudget(split: BudgetSplit): OperationResult {
        val wallet = requireWallet()
        if (!BudgetCalculator.canApply(split, wallet.availableCoins)) {
            return OperationResult.rejected("Ese reparto no cabe en tus monedas disponibles")
        }
        val now = clock()
        val perfect = BudgetCalculator.isPerfect(split, wallet.availableCoins)
        val leaving = split.save + split.share

        walletDao.update(
            wallet.copy(
                availableCoins = WalletRules.sanitize(wallet.availableCoins - leaving),
                savedCoins = wallet.savedCoins + split.save,
                totalSaved = wallet.totalSaved + split.save,
                totalSpent = wallet.totalSpent + split.share
            )
        )
        if (split.save > 0) {
            transactionDao.insert(
                Transaction(
                    type = TransactionType.SAVING,
                    amount = split.save,
                    description = "Presupuesto: a la hucha",
                    emoji = "\uD83D\uDC37",
                    createdAt = now
                )
            )
        }
        if (split.share > 0) {
            transactionDao.insert(
                Transaction(
                    type = TransactionType.SHARE,
                    amount = split.share,
                    description = "Presupuesto: compartir",
                    emoji = "\uD83E\uDD1D",
                    createdAt = now
                )
            )
        }
        budgetDao.insert(
            Budget(
                saveAmount = split.save,
                spendAmount = split.spend,
                shareAmount = split.share,
                availableAtMoment = wallet.availableCoins,
                perfect = perfect,
                createdAt = now
            )
        )
        addExperience(RewardsCalculator.XP_BUDGET)
        val badges = refreshBadges()
        val message = if (perfect) {
            "Presupuesto perfecto: has repartido todas tus monedas"
        } else {
            "Presupuesto guardado"
        }
        return OperationResult.ok(message, badges)
    }

    // ------------------------------------------------------------------ hucha

    /** Mueve monedas del monedero a la hucha general. */
    suspend fun depositToSavings(amount: Int): OperationResult {
        val wallet = requireWallet()
        if (!WalletRules.canSpend(wallet.availableCoins, amount)) {
            return OperationResult.rejected("No tienes tantas monedas disponibles")
        }
        val now = clock()
        walletDao.update(
            wallet.copy(
                availableCoins = wallet.availableCoins - amount,
                savedCoins = wallet.savedCoins + amount,
                totalSaved = wallet.totalSaved + amount
            )
        )
        transactionDao.insert(
            Transaction(
                type = TransactionType.SAVING,
                amount = amount,
                description = "A la hucha",
                emoji = "\uD83D\uDC37",
                createdAt = now
            )
        )
        addExperience(RewardsCalculator.XP_SAVING)
        val badges = refreshBadges()
        return OperationResult.ok("Has guardado $amount monedas", badges)
    }

    /** Saca monedas de la hucha. Nunca deja el ahorro en negativo. */
    suspend fun withdrawFromSavings(amount: Int): OperationResult {
        val wallet = requireWallet()
        if (!WalletRules.canWithdraw(wallet.savedCoins, amount)) {
            return OperationResult.rejected("No tienes tanto ahorro guardado")
        }
        val now = clock()
        walletDao.update(
            wallet.copy(
                availableCoins = wallet.availableCoins + amount,
                savedCoins = WalletRules.sanitize(wallet.savedCoins - amount)
            )
        )
        transactionDao.insert(
            Transaction(
                type = TransactionType.WITHDRAWAL,
                amount = amount,
                description = "Retirada de la hucha",
                emoji = "\uD83D\uDCE4",
                createdAt = now
            )
        )
        return OperationResult.ok("Has sacado $amount monedas de la hucha")
    }

    // ------------------------------------------------------------------ metas

    suspend fun createGoal(name: String, emoji: String, target: Int): OperationResult {
        if (goalDao.countGoals() >= StarterGoals.MAX_GOALS) {
            return OperationResult.rejected("Solo puedes tener ${StarterGoals.MAX_GOALS} metas a la vez")
        }
        val cleanName = name.trim().ifBlank { "Mi meta" }.take(24)
        val cleanTarget = target.coerceIn(StarterGoals.MIN_TARGET, StarterGoals.MAX_TARGET)
        goalDao.insert(
            SavingsGoal(
                name = cleanName,
                emoji = emoji,
                targetAmount = cleanTarget,
                createdAt = clock()
            )
        )
        return OperationResult.ok("Meta creada: $cleanName")
    }

    /** Aporta monedas a una meta. Nunca permite aportar mas de lo disponible. */
    suspend fun contributeToGoal(goalId: Long, amount: Int): OperationResult {
        val goal = goalDao.getGoal(goalId)
            ?: return OperationResult.rejected("Esa meta ya no existe")
        if (goal.completed) {
            return OperationResult.rejected("Esa meta ya esta completada")
        }
        val wallet = requireWallet()
        if (!WalletRules.canSpend(wallet.availableCoins, amount)) {
            return OperationResult.rejected("No tienes $amount monedas disponibles")
        }
        val now = clock()
        val newAmount = goal.currentAmount + amount
        val completed = newAmount >= goal.targetAmount

        goalDao.update(
            goal.copy(
                currentAmount = newAmount,
                completed = completed
            )
        )
        goalDao.insertContribution(
            GoalContribution(goalId = goal.id, amount = amount, createdAt = now)
        )
        walletDao.update(
            wallet.copy(
                availableCoins = WalletRules.applySpend(wallet.availableCoins, amount),
                savedCoins = wallet.savedCoins + amount,
                totalSaved = wallet.totalSaved + amount
            )
        )
        transactionDao.insert(
            Transaction(
                type = TransactionType.SAVING,
                amount = amount,
                description = "Meta: ${goal.name}",
                emoji = goal.emoji,
                createdAt = now
            )
        )
        addExperience(
            if (completed) {
                RewardsCalculator.XP_SAVING + RewardsCalculator.XP_GOAL_COMPLETED
            } else {
                RewardsCalculator.XP_SAVING
            }
        )
        val badges = refreshBadges()
        val message = if (completed) {
            "Meta completada: ${goal.name}"
        } else {
            "Has aportado $amount monedas a ${goal.name}"
        }
        return OperationResult.ok(message, badges)
    }

    // -------------------------------------------------------------- minijuego

    /** Registra la respuesta del nino a una tarjeta de necesidad o deseo. */
    suspend fun answerQuiz(questionId: Long, answeredNeed: Boolean): QuizAnswerResult {
        val question = quizDao.getQuestion(questionId)
            ?: return QuizAnswerResult(false, "Esa tarjeta ya no esta disponible")
        val correct = question.isNeed == answeredNeed
        quizDao.insertAttempt(
            QuizAttempt(
                questionId = question.id,
                answeredNeed = answeredNeed,
                correct = correct,
                createdAt = clock()
            )
        )
        addExperience(
            if (correct) RewardsCalculator.XP_CORRECT_ANSWER else RewardsCalculator.XP_WRONG_ANSWER
        )
        val badges = refreshBadges()
        return QuizAnswerResult(correct, question.explanation, badges)
    }

    // ------------------------------------------------------ experiencia y premios

    private suspend fun addExperience(amount: Int) {
        if (amount <= 0) return
        val profile = requireProfile()
        val newExperience = profile.experience + amount
        profileDao.update(
            profile.copy(
                experience = newExperience,
                level = RewardsCalculator.levelFor(newExperience)
            )
        )
    }

    /** Estadisticas actuales usadas por el evaluador de insignias. */
    suspend fun currentStats(): UserStats {
        val wallet = requireWallet()
        return UserStats(
            totalSaved = wallet.totalSaved,
            savingActions = transactionDao.countByType(TransactionType.SAVING.name),
            purchases = transactionDao.countByType(TransactionType.PURCHASE.name),
            goalsCompleted = goalDao.countCompletedGoals(),
            budgetsApplied = budgetDao.countBudgets(),
            perfectBudgets = budgetDao.countPerfectBudgets(),
            correctAnswers = quizDao.countCorrectAttempts()
        )
    }

    /**
     * Entrega las insignias merecidas que aun no se tienen.
     * Devuelve solo las nuevas: nunca repite una insignia ya conseguida.
     */
    suspend fun refreshBadges(): List<Badge> {
        ensureInitialized()
        val stats = currentStats()
        val alreadyEarned = badgeDao.getEarnedCodes().toSet()
        val newCodes = BadgeEvaluator.newBadges(stats, alreadyEarned)
        if (newCodes.isEmpty()) return emptyList()

        val catalog = badgeDao.getBadges().associateBy { it.code }
        val awarded = mutableListOf<Badge>()
        val now = clock()
        newCodes.forEach { code ->
            val inserted = badgeDao.insertUserBadge(UserBadge(badgeCode = code, earnedAt = now))
            if (inserted != -1L) {
                catalog[code]?.let { awarded.add(it) }
            }
        }
        return awarded
    }

    companion object {
        const val WEEK_IN_MILLIS: Long = 7L * 24 * 60 * 60 * 1000
    }
}
