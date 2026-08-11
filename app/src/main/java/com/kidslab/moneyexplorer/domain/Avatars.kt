package com.kidslab.moneyexplorer.domain

/** Avatares disponibles en la pantalla de bienvenida (12 opciones). */
object Avatars {

    val all: List<String> = listOf(
        "\uD83E\uDD8A", // zorro
        "\uD83D\uDC3C", // panda
        "\uD83D\uDC28", // koala
        "\uD83D\uDC2F", // tigre
        "\uD83D\uDC38", // rana
        "\uD83D\uDC27", // pinguino
        "\uD83E\uDD84", // unicornio
        "\uD83D\uDC35", // mono
        "\uD83D\uDC30", // conejo
        "\uD83D\uDC22", // tortuga
        "\uD83E\uDD89", // buho
        "\uD83D\uDC19"  // pulpo
    )

    val default: String get() = all.first()
}

/** Metas iniciales sugeridas durante la bienvenida. */
object StarterGoals {

    data class StarterGoal(val name: String, val emoji: String, val target: Int)

    val all: List<StarterGoal> = listOf(
        StarterGoal("Un juguete", "\uD83E\uDDF8", 40),
        StarterGoal("Un libro", "\uD83D\uDCDA", 30),
        StarterGoal("Una bicicleta", "\uD83D\uDEB2", 120)
    )

    const val MAX_GOALS = 3
    const val MIN_TARGET = 10
    const val MAX_TARGET = 500
}
