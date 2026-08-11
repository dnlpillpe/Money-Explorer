package com.kidslab.moneyexplorer.ui.navigation

/** Rutas de navegacion de las 8 pantallas de Money Explorer. */
object Routes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val BUDGET = "budget"
    const val SHOP = "shop"
    const val QUIZ = "quiz"
    const val GOALS = "goals"
    const val HISTORY = "history"
    const val AWARDS = "awards"
}

/** Elementos de la barra inferior: solo 5, para no cargar la pantalla. */
data class BottomItem(val route: String, val emoji: String, val label: String)

val bottomItems: List<BottomItem> = listOf(
    BottomItem(Routes.HOME, "\uD83C\uDFE0", "Inicio"),
    BottomItem(Routes.BUDGET, "\uD83E\uDDE9", "Reparto"),
    BottomItem(Routes.SHOP, "\uD83D\uDED2", "Tienda"),
    BottomItem(Routes.GOALS, "\uD83C\uDFAF", "Metas"),
    BottomItem(Routes.AWARDS, "\uD83C\uDFC5", "Premios")
)
