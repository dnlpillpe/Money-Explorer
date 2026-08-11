# Base de datos

Money Explorer usa **Room 2.6.1** sobre SQLite, en local y sin ninguna conexion de red.
El fichero se llama `money_explorer.db` y vive en el almacenamiento privado de la aplicacion.

- Version del esquema: `1`
- Procesador de anotaciones: KSP
- `exportSchema = false` (no se versionan ficheros JSON de esquema)

## Diagrama entidad-relacion

```mermaid
erDiagram
    USER_PROFILE {
        int id PK
        string name
        string avatarEmoji
        int experience
        int level
        bool onboardingDone
        long createdAt
    }
    WALLET {
        int id PK
        int availableCoins
        int savedCoins
        int totalEarned
        int totalSpent
        int totalSaved
        long lastAllowanceAt
    }
    TRANSACTIONS {
        long id PK
        string type
        int amount
        string description
        string emoji
        long createdAt
    }
    SAVINGS_GOALS {
        long id PK
        string name
        string emoji
        int targetAmount
        int currentAmount
        bool completed
        long createdAt
    }
    GOAL_CONTRIBUTIONS {
        long id PK
        long goalId FK
        int amount
        long createdAt
    }
    BUDGETS {
        long id PK
        int saveAmount
        int spendAmount
        int shareAmount
        int availableAtMoment
        bool perfect
        long createdAt
    }
    QUIZ_QUESTIONS {
        long id PK
        string label
        string emoji
        bool isNeed
        string explanation
    }
    QUIZ_ATTEMPTS {
        long id PK
        long questionId FK
        bool answeredNeed
        bool correct
        long createdAt
    }
    BADGES {
        long id PK
        string code UK
        string name
        string description
        string emoji
    }
    USER_BADGES {
        long id PK
        string badgeCode UK
        long earnedAt
    }
    SHOP_ITEMS {
        long id PK
        string name
        string emoji
        int price
        string category
        string reflection
    }

    SAVINGS_GOALS ||--o{ GOAL_CONTRIBUTIONS : "recibe"
    QUIZ_QUESTIONS ||--o{ QUIZ_ATTEMPTS : "responde"
    BADGES ||--o| USER_BADGES : "se consigue como"
    SHOP_ITEMS ||--o{ TRANSACTIONS : "genera compra"
    WALLET ||--o{ TRANSACTIONS : "registra"
    USER_PROFILE ||--|| WALLET : "posee"
```

`SHOP_ITEMS -> TRANSACTIONS` y `WALLET -> TRANSACTIONS` son relaciones logicas: en la base
de datos el movimiento guarda una descripcion y un emoji, no una clave foranea, para que el
historial siga siendo legible aunque la tienda cambie.

## Tablas

| Tabla | Clase Kotlin | Para que sirve |
|-------|--------------|----------------|
| `user_profile` | `UserProfile` | Nombre opcional, avatar, experiencia y nivel |
| `wallet` | `Wallet` | Monedas disponibles y ahorradas, acumulados |
| `transactions` | `Transaction` | Historial de movimientos |
| `savings_goals` | `SavingsGoal` | Metas de ahorro (maximo 3) |
| `goal_contributions` | `GoalContribution` | Aportaciones a cada meta |
| `budgets` | `Budget` | Repartos ahorrar / gastar / compartir |
| `quiz_questions` | `QuizQuestion` | Tarjetas del minijuego |
| `quiz_attempts` | `QuizAttempt` | Respuestas del nino |
| `badges` | `Badge` | Catalogo de insignias |
| `user_badges` | `UserBadge` | Insignias conseguidas |
| `shop_items` | `ShopItem` | Productos ficticios de la tienda |

## Tipos de movimiento

`TransactionType` se guarda como texto mediante `Converters`:

| Valor | Significado |
|-------|-------------|
| `INCOME` | Ingreso (asignacion semanal, monedas de bienvenida) |
| `PURCHASE` | Compra en la tienda simulada |
| `SAVING` | Ahorro (hucha o aportacion a una meta) |
| `WITHDRAWAL` | Retirada de ahorro |
| `SHARE` | Parte del presupuesto dedicada a compartir |

## Restricciones e invariantes

| Regla | Donde se garantiza |
|-------|--------------------|
| El saldo nunca es negativo | `WalletRules.canSpend` + `WalletRules.sanitize` en `MoneyExplorerRepository` |
| No se compra por encima del saldo | `MoneyExplorerRepository.purchase` devuelve `OperationResult.rejected` |
| No se aporta a una meta mas de lo disponible | `MoneyExplorerRepository.contributeToGoal` |
| El presupuesto no supera el dinero disponible | `BudgetCalculator.isValid` / `canApply` |
| Los movimientos persisten | Tabla `transactions`, nunca se borra ninguna fila |
| Las metas conservan su progreso | `savings_goals.currentAmount` + `goal_contributions` |
| Una insignia no se entrega dos veces | Indice **unico** sobre `user_badges.badgeCode` + `OnConflictStrategy.IGNORE` |
| Maximo 3 metas | `MoneyExplorerRepository.createGoal` |

## Datos semilla

Se cargan una sola vez, en el `onCreate` de Room (`AppDatabase.seedCallback`), desde
`SeedData`:

- 20 productos ficticios;
- 22 tarjetas de necesidad o deseo;
- 9 insignias;
- perfil vacio y monedero con 20 monedas de bienvenida.

El equivalente en SQL puro esta en [`../database/sample_data.sql`](../database/sample_data.sql)
y el esquema documentado en [`../database/schema.sql`](../database/schema.sql).

## Consultas de ejemplo

```sql
-- Resumen de la ultima semana
SELECT type, SUM(amount)
FROM transactions
WHERE createdAt >= (strftime('%s','now') - 604800) * 1000
GROUP BY type;

-- Progreso de cada meta
SELECT name, currentAmount, targetAmount,
       ROUND(currentAmount * 100.0 / targetAmount) AS porcentaje
FROM savings_goals;

-- Insignias conseguidas
SELECT b.name, u.earnedAt
FROM user_badges u
JOIN badges b ON b.code = u.badgeCode
ORDER BY u.earnedAt DESC;
```
