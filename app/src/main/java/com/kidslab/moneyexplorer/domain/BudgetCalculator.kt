package com.kidslab.moneyexplorer.domain

/** Los tres destinos del presupuesto infantil. */
enum class BudgetBucket(val label: String, val emoji: String) {
    SAVE("Ahorrar", "\uD83D\uDC37"),
    SPEND("Gastar", "\uD83D\uDED2"),
    SHARE("Compartir", "\uD83E\uDD1D")
}

/** Reparto actual del presupuesto. */
data class BudgetSplit(
    val save: Int = 0,
    val spend: Int = 0,
    val share: Int = 0
) {
    val total: Int get() = save + spend + share

    fun valueOf(bucket: BudgetBucket): Int = when (bucket) {
        BudgetBucket.SAVE -> save
        BudgetBucket.SPEND -> spend
        BudgetBucket.SHARE -> share
    }

    fun withValue(bucket: BudgetBucket, value: Int): BudgetSplit = when (bucket) {
        BudgetBucket.SAVE -> copy(save = value)
        BudgetBucket.SPEND -> copy(spend = value)
        BudgetBucket.SHARE -> copy(share = value)
    }
}

/**
 * Calculadora del presupuesto.
 *
 * El nino nunca escribe numeros: solo pulsa botones + y -, siempre de 5 en 5.
 * El total del reparto no puede superar las monedas disponibles.
 */
object BudgetCalculator {

    const val STEP = 5

    /** Suma un paso al cubo indicado si cabe dentro del dinero disponible. */
    fun increase(split: BudgetSplit, bucket: BudgetBucket, available: Int): BudgetSplit {
        val newValue = split.valueOf(bucket) + STEP
        val newTotal = split.total + STEP
        return if (newTotal <= available) split.withValue(bucket, newValue) else split
    }

    /** Resta un paso al cubo indicado sin bajar nunca de cero. */
    fun decrease(split: BudgetSplit, bucket: BudgetBucket): BudgetSplit {
        val newValue = split.valueOf(bucket) - STEP
        return if (newValue >= 0) split.withValue(bucket, newValue) else split
    }

    /** Un reparto es valido si no hay valores negativos y no supera el disponible. */
    fun isValid(split: BudgetSplit, available: Int): Boolean =
        split.save >= 0 && split.spend >= 0 && split.share >= 0 && split.total <= available

    /** Se puede confirmar cuando hay algo repartido y el reparto es valido. */
    fun canApply(split: BudgetSplit, available: Int): Boolean =
        isValid(split, available) && split.total > 0

    /** Presupuesto perfecto: reparte todo y no deja ningun cubo vacio. */
    fun isPerfect(split: BudgetSplit, available: Int): Boolean =
        available > 0 && split.total == available &&
            split.save > 0 && split.spend > 0 && split.share > 0

    /** Porcentaje de cada cubo respecto al total repartido (0f..1f). */
    fun fraction(split: BudgetSplit, bucket: BudgetBucket): Float {
        if (split.total <= 0) return 0f
        return split.valueOf(bucket).toFloat() / split.total
    }

    /** Reparto sugerido inicial: mitad ahorro, resto gasto y compartir. */
    fun suggest(available: Int): BudgetSplit {
        if (available < STEP * 3) return BudgetSplit()
        val steps = available / STEP
        val saveSteps = steps / 2
        val shareSteps = (steps - saveSteps) / 3
        val spendSteps = steps - saveSteps - shareSteps
        return BudgetSplit(
            save = saveSteps * STEP,
            spend = spendSteps * STEP,
            share = shareSteps * STEP
        )
    }
}
