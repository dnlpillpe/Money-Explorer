# Manual tecnico

## Resumen

| Elemento | Valor |
|----------|-------|
| Nombre | Money Explorer |
| Package ID | `com.kidslab.moneyexplorer` |
| Version | 1.0.0 (`versionCode` 1) |
| Lenguaje | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material Design 3 |
| Arquitectura | MVVM sencillo (UI - ViewModel - Repository - Room) |
| Persistencia | Room 2.6.1 con KSP |
| Asincronia | Coroutines + Flow / StateFlow |
| JDK | 17 |
| `minSdk` / `targetSdk` / `compileSdk` | 24 / 34 / 34 |
| AGP | 8.5.2 |
| Gradle | 8.9 (wrapper) |
| Permisos | ninguno |

## Estructura del repositorio

```
app/                     modulo Android
  src/main/java/com/kidslab/moneyexplorer/
    data/local/entity/   11 entidades Room
    data/local/dao/      8 DAOs
    data/local/          AppDatabase, Converters, SeedData
    data/repository/     MoneyExplorerRepository, OperationResult
    domain/              reglas puras (sin Android)
    ui/theme/            colores, tipografia, tema
    ui/navigation/       rutas y NavHost
    ui/components/       componentes reutilizables
    ui/screens/          8 pantallas, cada una con su ViewModel
  src/test/java/...      53 pruebas
database/                schema.sql y sample_data.sql
docs/                    documentacion
gradle/                  wrapper
.github/workflows/       android-build.yml y release.yml
```

## Capas

### Dominio (`domain/`)

Kotlin puro, sin dependencias de Android, por lo que se prueba con JUnit sin emulador.

- `WalletRules`: saldo nunca negativo, limites de gasto y retirada.
- `BudgetCalculator` + `BudgetSplit` + `BudgetBucket`: reparto de 5 en 5, validaciones,
  presupuesto perfecto y sugerencia automatica.
- `RewardsCalculator`: experiencia, niveles (100 XP por nivel) y progreso de metas.
- `BadgeEvaluator` + `UserStats`: funcion pura que devuelve las insignias merecidas.
- `EducationCapsules`: 7 capsulas educativas (ingreso, gasto, ahorro, presupuesto,
  necesidad, deseo, meta).
- `Avatars` y `StarterGoals`: catalogos de la bienvenida.

### Datos (`data/`)

- 11 entidades Room y 8 DAOs con consultas `suspend` y `Flow`.
- `Converters` transforma `TransactionType` a texto.
- `AppDatabase` es un singleton con un `Callback.onCreate` que inserta los datos semilla
  mediante `execSQL`.
- `MoneyExplorerRepository` es la unica puerta de entrada: expone `Flow` para la UI y
  funciones `suspend` para las acciones. Cada accion devuelve un `OperationResult` con
  mensaje en espanol y las insignias nuevas.

El reloj se inyecta (`clock: () -> Long`) para que las pruebas sean deterministas.

### Presentacion (`ui/`)

- Un `ViewModel` por pantalla, creado por `MoneyExplorerViewModelFactory` (sin Hilt ni Dagger).
- El estado se expone como `StateFlow<XxxUiState>` construido con `combine(...)` sobre los
  `Flow` del repositorio y `stateIn(SharingStarted.WhileSubscribed(5000))`.
- La UI solo recoge estado con `collectAsState()` y lanza eventos al ViewModel.
- `MoneyExplorerApp` monta el `NavHost` y la barra inferior de 5 destinos; la bienvenida se
  muestra solo si `onboardingDone` es falso.

## Flujo de una accion

```
Pantalla (Compose)
   -> ViewModel.accion()
      -> Repository.accion()  [valida reglas de dominio]
         -> DAOs (Room)
      <- OperationResult
   <- StateFlow actualizado por los Flow de Room
Pantalla se recompone
```

Las reglas de negocio nunca viven en la UI: la pantalla solo pinta y desactiva botones.

## Decisiones de diseno

- **Iconografia con emoji** en lugar de recursos vectoriales o `material-icons-extended`:
  reduce el peso del APK, evita dependencias y es mas expresiva para ninos.
- **Sin `TopAppBar`**: se usa un `ScreenHeader` propio para no depender de APIs
  experimentales de Material 3.
- **Barra de progreso propia** (`KidProgressBar`) con `Box` en lugar de
  `LinearProgressIndicator`, para controlar grosor y color.
- **Maximo 3 decisiones importantes por pantalla**, botones de al menos 52-60 dp y textos
  cortos.
- **`exportSchema = false`** y `fallbackToDestructiveMigration()`: en un MVP sin usuarios
  reales no se mantienen migraciones.

## Pruebas

```bash
./gradlew testDebugUnitTest
```

53 pruebas repartidas en 8 clases:

| Clase | Pruebas | Cubre |
|-------|---------|-------|
| `WalletRulesTest` | 6 | Saldo nunca negativo, limites de gasto y retirada |
| `BudgetCalculatorTest` | 8 | Pasos de 5, tope del disponible, presupuesto perfecto |
| `RewardsCalculatorTest` | 4 | Experiencia, niveles y porcentaje de meta |
| `BadgeEvaluatorTest` | 6 | Insignias merecidas y no repetidas |
| `EducationCapsulesTest` | 3 | 7 conceptos, 12 avatares, 3 metas iniciales |
| `MoneyExplorerRepositoryTest` | 22 | Saldo inicial, ingresos, compras, metas, presupuesto, minijuego, insignias |
| `RoomPersistenceTest` | 1 | Los datos sobreviven al cerrar y reabrir la base de datos |
| `WeekSummaryTest` | 3 | Resumen semanal ganado / gastado / ahorrado |

Las pruebas de integracion usan **Robolectric** con una base de datos Room en memoria
(`Room.inMemoryDatabaseBuilder`) y el mismo callback de datos semilla que la aplicacion real.

## Integracion continua

`android-build.yml` (push, pull request y ejecucion manual):

1. `actions/checkout@v4`
2. `actions/setup-java@v4` con Temurin 17
3. `gradle/actions/setup-gradle@v4`
4. `gradle wrapper --gradle-version 8.9` (genera el JAR del wrapper)
5. `./gradlew testDebugUnitTest`
6. `./gradlew assembleDebug`
7. Sube el informe de pruebas y `app/build/outputs/apk/debug/app-debug.apk`

`release.yml` (etiquetas `v*`): repite pruebas y compilacion, renombra el APK a
`MoneyExplorer-v1.0.0.apk` y crea la Release *Money Explorer v1.0.0*.

## Compilar en local

```bash
gradle wrapper --gradle-version 8.9   # solo la primera vez, genera gradle-wrapper.jar
./gradlew testDebugUnitTest
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Android Studio (Ladybug o superior) abre el proyecto directamente y regenera el wrapper solo.

## Extensiones futuras

- Migraciones Room reales cuando cambie el esquema.
- Pruebas de UI con `compose-ui-test` y `createComposeRule`.
- Sonidos y animaciones de recompensa.
- Modo familia con varios perfiles.
- Extraer los textos a `strings.xml` para permitir traducciones.
