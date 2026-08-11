-- ---------------------------------------------------------------------------
-- Money Explorer - esquema de base de datos (database/schema.sql)
-- Motor: SQLite gestionado por Room 2.6.1
-- Version del esquema: 1
--
-- Este fichero documenta el esquema que Room genera a partir de las entidades
-- Kotlin. La aplicacion NO ejecuta este SQL: Room crea las tablas por si mismo.
-- Se incluye como documentacion y para poder inspeccionar la base de datos.
-- ---------------------------------------------------------------------------

PRAGMA foreign_keys = ON;

-- Perfil unico del nino (siempre una sola fila, id = 1)
CREATE TABLE IF NOT EXISTS user_profile (
    id              INTEGER NOT NULL PRIMARY KEY,
    name            TEXT    NOT NULL,
    avatarEmoji     TEXT    NOT NULL,
    experience      INTEGER NOT NULL,
    level           INTEGER NOT NULL,
    onboardingDone  INTEGER NOT NULL,
    createdAt       INTEGER NOT NULL
);

-- Monedero ficticio (siempre una sola fila, id = 1)
CREATE TABLE IF NOT EXISTS wallet (
    id              INTEGER NOT NULL PRIMARY KEY,
    availableCoins  INTEGER NOT NULL,
    savedCoins      INTEGER NOT NULL,
    totalEarned     INTEGER NOT NULL,
    totalSpent      INTEGER NOT NULL,
    totalSaved      INTEGER NOT NULL,
    lastAllowanceAt INTEGER NOT NULL
);

-- Movimientos: ingreso, compra, ahorro, retirada de ahorro y compartir
CREATE TABLE IF NOT EXISTS transactions (
    id           INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    type         TEXT    NOT NULL,
    amount       INTEGER NOT NULL,
    description  TEXT    NOT NULL,
    emoji        TEXT    NOT NULL,
    createdAt    INTEGER NOT NULL
);

-- Metas de ahorro (maximo tres activas, regla aplicada en el repositorio)
CREATE TABLE IF NOT EXISTS savings_goals (
    id            INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    name          TEXT    NOT NULL,
    emoji         TEXT    NOT NULL,
    targetAmount  INTEGER NOT NULL,
    currentAmount INTEGER NOT NULL,
    completed     INTEGER NOT NULL,
    createdAt     INTEGER NOT NULL
);

-- Aportaciones concretas a una meta
CREATE TABLE IF NOT EXISTS goal_contributions (
    id        INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    goalId    INTEGER NOT NULL,
    amount    INTEGER NOT NULL,
    createdAt INTEGER NOT NULL,
    FOREIGN KEY (goalId) REFERENCES savings_goals (id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS index_goal_contributions_goalId
    ON goal_contributions (goalId);

-- Repartos de presupuesto: ahorrar / gastar / compartir
CREATE TABLE IF NOT EXISTS budgets (
    id                INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    saveAmount        INTEGER NOT NULL,
    spendAmount       INTEGER NOT NULL,
    shareAmount       INTEGER NOT NULL,
    availableAtMoment INTEGER NOT NULL,
    perfect           INTEGER NOT NULL,
    createdAt         INTEGER NOT NULL
);

-- Tarjetas del minijuego necesidad o deseo
CREATE TABLE IF NOT EXISTS quiz_questions (
    id          INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    label       TEXT    NOT NULL,
    emoji       TEXT    NOT NULL,
    isNeed      INTEGER NOT NULL,
    explanation TEXT    NOT NULL
);

-- Respuestas dadas por el nino
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id           INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    questionId   INTEGER NOT NULL,
    answeredNeed INTEGER NOT NULL,
    correct      INTEGER NOT NULL,
    createdAt    INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS index_quiz_attempts_questionId
    ON quiz_attempts (questionId);

-- Catalogo de insignias
CREATE TABLE IF NOT EXISTS badges (
    id          INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    code        TEXT    NOT NULL,
    name        TEXT    NOT NULL,
    description TEXT    NOT NULL,
    emoji       TEXT    NOT NULL
);
CREATE UNIQUE INDEX IF NOT EXISTS index_badges_code
    ON badges (code);

-- Insignias conseguidas. El indice unico impide entregar dos veces la misma.
CREATE TABLE IF NOT EXISTS user_badges (
    id        INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    badgeCode TEXT    NOT NULL,
    earnedAt  INTEGER NOT NULL
);
CREATE UNIQUE INDEX IF NOT EXISTS index_user_badges_badgeCode
    ON user_badges (badgeCode);

-- Productos ficticios de la tienda simulada
CREATE TABLE IF NOT EXISTS shop_items (
    id         INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    name       TEXT    NOT NULL,
    emoji      TEXT    NOT NULL,
    price      INTEGER NOT NULL,
    category   TEXT    NOT NULL,
    reflection TEXT    NOT NULL
);
