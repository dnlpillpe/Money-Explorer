package com.kidslab.moneyexplorer.domain

/** Capsula educativa breve. Nunca contiene consejos de inversion ni productos financieros reales. */
data class EducationCapsule(
    val concept: String,
    val emoji: String,
    val text: String
)

object EducationCapsules {

    val all: List<EducationCapsule> = listOf(
        EducationCapsule(
            "Ingreso",
            "\uD83D\uDCB0",
            "Un ingreso son las monedas que entran, como tu asignacion semanal."
        ),
        EducationCapsule(
            "Gasto",
            "\uD83D\uDED2",
            "Un gasto son las monedas que salen cuando compras algo."
        ),
        EducationCapsule(
            "Ahorro",
            "\uD83D\uDC37",
            "Ahorrar es guardar monedas hoy para algo importante de manana."
        ),
        EducationCapsule(
            "Presupuesto",
            "\uD83E\uDDE9",
            "Un presupuesto es decidir antes cuanto ahorras, cuanto gastas y cuanto compartes."
        ),
        EducationCapsule(
            "Necesidad",
            "\uD83D\uDCA7",
            "Una necesidad es algo que hace falta de verdad, como el agua o la comida."
        ),
        EducationCapsule(
            "Deseo",
            "\uD83C\uDF66",
            "Un deseo es algo que apetece pero no hace falta. Se disfruta mas si lo planificas."
        ),
        EducationCapsule(
            "Meta",
            "\uD83C\uDFAF",
            "Una meta es un objetivo de ahorro: sabes cuanto necesitas y cuanto te falta."
        )
    )

    /** Capsula del dia, elegida de forma estable a partir de un numero. */
    fun capsuleFor(seed: Int): EducationCapsule {
        val index = if (all.isEmpty()) 0 else ((seed % all.size) + all.size) % all.size
        return all[index]
    }

    fun byConcept(concept: String): EducationCapsule? =
        all.firstOrNull { it.concept.equals(concept, ignoreCase = true) }
}
