package com.kidslab.moneyexplorer.data.local

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Datos semilla de Money Explorer.
 *
 * Se insertan una unica vez, cuando Room crea la base de datos.
 * Todo es ficticio: productos, precios y monedas no tienen ningun valor real.
 */
object SeedData {

    /** Monedas de bienvenida que recibe el nino al instalar la aplicacion. */
    const val WELCOME_COINS = 20

    /** Asignacion ficticia semanal. */
    const val WEEKLY_ALLOWANCE = 60

    data class SeedShopItem(
        val name: String,
        val emoji: String,
        val price: Int,
        val category: String,
        val reflection: String
    )

    data class SeedQuizQuestion(
        val label: String,
        val emoji: String,
        val isNeed: Boolean,
        val explanation: String
    )

    data class SeedBadge(
        val code: String,
        val name: String,
        val description: String,
        val emoji: String
    )

    val shopItems: List<SeedShopItem> = listOf(
        SeedShopItem("Manzana", "\uD83C\uDF4E", 3, "Comida", "La comida sana casi siempre es una necesidad."),
        SeedShopItem("Botella de agua", "\uD83D\uDCA7", 4, "Comida", "El agua es una necesidad basica del cuerpo."),
        SeedShopItem("Lapices de colores", "\u270F\uFE0F", 6, "Escuela", "Los materiales del colegio ayudan a aprender."),
        SeedShopItem("Cuaderno", "\uD83D\uDCD3", 7, "Escuela", "Un cuaderno dura mucho tiempo: es una buena compra."),
        SeedShopItem("Helado", "\uD83C\uDF66", 8, "Antojo", "Un helado es un deseo. Se disfruta mas si lo planificas."),
        SeedShopItem("Golosinas", "\uD83C\uDF6C", 8, "Antojo", "Las golosinas se acaban rapido y el dinero tambien."),
        SeedShopItem("Palomitas", "\uD83C\uDF7F", 9, "Antojo", "Gastar poco de vez en cuando esta bien si has ahorrado."),
        SeedShopItem("Calcetines", "\uD83E\uDDE6", 10, "Ropa", "La ropa basica suele ser una necesidad."),
        SeedShopItem("Pelota", "\u26BD", 12, "Juego", "Jugar es importante: esta compra dura mucho."),
        SeedShopItem("Libro de aventuras", "\uD83D\uDCDA", 15, "Escuela", "Un libro te acompana muchas horas por poco precio."),
        SeedShopItem("Gorra", "\uD83E\uDDE2", 16, "Ropa", "Piensa si ya tienes una parecida en casa."),
        SeedShopItem("Puzzle", "\uD83E\uDDE9", 18, "Juego", "Comparar precios antes de comprar es de exploradores listos."),
        SeedShopItem("Peluche", "\uD83E\uDDF8", 20, "Juego", "Un capricho grande tarda mas en ahorrarse."),
        SeedShopItem("Entradas de cine ficticias", "\uD83C\uDFAB", 22, "Ocio", "Las experiencias tambien cuestan monedas."),
        SeedShopItem("Mochila", "\uD83C\uDF92", 25, "Escuela", "Una mochila buena dura varios cursos."),
        SeedShopItem("Zapatillas", "\uD83D\uDC5F", 30, "Ropa", "Las zapatillas son necesidad, pero el modelo caro es deseo."),
        SeedShopItem("Juego de mesa", "\uD83C\uDFB2", 32, "Juego", "Compartir un juego con la familia vale mucho."),
        SeedShopItem("Videojuego ficticio", "\uD83C\uDFAE", 40, "Ocio", "Antes de comprar, pregunta: lo usare muchos dias?"),
        SeedShopItem("Patines", "\uD83D\uDEFC", 55, "Juego", "Para esto conviene crear una meta de ahorro."),
        SeedShopItem("Bicicleta", "\uD83D\uDEB2", 90, "Juego", "Las metas grandes se logran ahorrando poco a poco.")
    )

    val quizQuestions: List<SeedQuizQuestion> = listOf(
        SeedQuizQuestion("Agua", "\uD83D\uDCA7", true, "El agua es una necesidad: sin ella el cuerpo no funciona."),
        SeedQuizQuestion("Comida", "\uD83C\uDF5B", true, "Comer cada dia es una necesidad basica."),
        SeedQuizQuestion("Abrigo", "\uD83E\uDDE5", true, "El abrigo protege del frio: es una necesidad."),
        SeedQuizQuestion("Zapatillas", "\uD83D\uDC5F", true, "Calzarse es una necesidad, aunque la marca sea un deseo."),
        SeedQuizQuestion("Medicinas", "\uD83D\uDC8A", true, "Cuidar la salud es una necesidad."),
        SeedQuizQuestion("Cuaderno del colegio", "\uD83D\uDCD3", true, "El material escolar es una necesidad para aprender."),
        SeedQuizQuestion("Casa", "\uD83C\uDFE0", true, "Tener donde vivir es una necesidad."),
        SeedQuizQuestion("Jabon", "\uD83E\uDDFC", true, "La higiene es una necesidad para estar sano."),
        SeedQuizQuestion("Luz de casa", "\uD83D\uDCA1", true, "La electricidad basica es una necesidad del hogar."),
        SeedQuizQuestion("Transporte al colegio", "\uD83D\uDE8C", true, "Llegar al colegio es una necesidad."),
        SeedQuizQuestion("Fruta", "\uD83C\uDF4E", true, "Alimentarse bien es una necesidad."),
        SeedQuizQuestion("Juguete nuevo", "\uD83E\uDDF8", false, "Un juguete nuevo es un deseo: divierte, pero no es imprescindible."),
        SeedQuizQuestion("Golosinas", "\uD83C\uDF6C", false, "Las golosinas son un deseo."),
        SeedQuizQuestion("Consola", "\uD83C\uDFAE", false, "Una consola es un deseo, no una necesidad."),
        SeedQuizQuestion("Helado", "\uD83C\uDF66", false, "El helado es un deseo delicioso."),
        SeedQuizQuestion("Peluche gigante", "\uD83E\uDDF8", false, "Es un deseo: conviene ahorrarlo antes de comprarlo."),
        SeedQuizQuestion("Videojuego ficticio", "\uD83D\uDCBE", false, "Es un deseo. Puedes ponerlo como meta de ahorro."),
        SeedQuizQuestion("Gorra de moda", "\uD83E\uDDE2", false, "La moda suele ser un deseo."),
        SeedQuizQuestion("Entradas de cine", "\uD83C\uDFAB", false, "El ocio es un deseo que se disfruta mas si esta planificado."),
        SeedQuizQuestion("Patines", "\uD83D\uDEFC", false, "Son un deseo estupendo para una meta de ahorro."),
        SeedQuizQuestion("Refresco", "\uD83E\uDD64", false, "Un refresco es un deseo; el agua es la necesidad."),
        SeedQuizQuestion("Mochila con luces", "\u2728", false, "La mochila es necesidad, los extras brillantes son deseo.")
    )

    val badges: List<SeedBadge> = listOf(
        SeedBadge("PRIMER_AHORRO", "Primer ahorro", "Guardaste monedas por primera vez.", "\uD83D\uDC37"),
        SeedBadge("AHORRADOR_50", "Ahorrador 50", "Has ahorrado 50 monedas en total.", "\uD83C\uDFE6"),
        SeedBadge("META_CUMPLIDA", "Meta cumplida", "Completaste una meta de ahorro.", "\uD83C\uDFAF"),
        SeedBadge("PRESUPUESTO_PERFECTO", "Presupuesto perfecto", "Repartiste todas tus monedas en ahorrar, gastar y compartir.", "\uD83E\uDDE9"),
        SeedBadge("DECISIONES_5", "5 decisiones correctas", "Acertaste 5 tarjetas de necesidad o deseo.", "\uD83E\uDDE0"),
        SeedBadge("DECISIONES_10", "10 decisiones correctas", "Acertaste 10 tarjetas de necesidad o deseo.", "\uD83C\uDF1F"),
        SeedBadge("SEMANA_RESPONSABLE", "Semana responsable", "Presupuesto hecho, ahorros guardados y decisiones acertadas.", "\uD83D\uDCC5"),
        SeedBadge("PRIMERA_COMPRA", "Primera compra", "Compraste tu primer producto en la tienda ficticia.", "\uD83D\uDED2"),
        SeedBadge("COMPRADOR_CONSCIENTE", "Comprador consciente", "Hiciste 5 compras pensando antes de gastar.", "\uD83E\uDDD0")
    )

    private fun q(text: String): String = "'" + text.replace("'", "''") + "'"

    /** Inserta todos los datos semilla usando SQL directo (se ejecuta dentro de onCreate). */
    fun seed(db: SupportSQLiteDatabase, now: Long) {
        db.execSQL(
            "INSERT OR REPLACE INTO user_profile " +
                "(id, name, avatarEmoji, experience, level, onboardingDone, createdAt) " +
                "VALUES (1, '', '\uD83E\uDD8A', 0, 1, 0, $now)"
        )
        db.execSQL(
            "INSERT OR REPLACE INTO wallet " +
                "(id, availableCoins, savedCoins, totalEarned, totalSpent, totalSaved, lastAllowanceAt) " +
                "VALUES (1, $WELCOME_COINS, 0, $WELCOME_COINS, 0, 0, 0)"
        )
        db.execSQL(
            "INSERT INTO transactions (type, amount, description, emoji, createdAt) " +
                "VALUES ('INCOME', $WELCOME_COINS, 'Monedas de bienvenida', '\uD83C\uDF81', $now)"
        )

        shopItems.forEach { item ->
            db.execSQL(
                "INSERT INTO shop_items (name, emoji, price, category, reflection) VALUES (" +
                    "${q(item.name)}, ${q(item.emoji)}, ${item.price}, ${q(item.category)}, ${q(item.reflection)})"
            )
        }

        quizQuestions.forEach { question ->
            db.execSQL(
                "INSERT INTO quiz_questions (label, emoji, isNeed, explanation) VALUES (" +
                    "${q(question.label)}, ${q(question.emoji)}, ${if (question.isNeed) 1 else 0}, " +
                    "${q(question.explanation)})"
            )
        }

        badges.forEach { badge ->
            db.execSQL(
                "INSERT OR IGNORE INTO badges (code, name, description, emoji) VALUES (" +
                    "${q(badge.code)}, ${q(badge.name)}, ${q(badge.description)}, ${q(badge.emoji)})"
            )
        }
    }
}
