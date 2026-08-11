# Memoria descriptiva - Money Explorer

## 1. Problema

La educacion financiera raramente aparece en primaria, y cuando aparece lo hace con un
vocabulario pensado para adultos. Los ninos de 8 a 12 anos ya manejan pequenas cantidades
(paga, dinero de un cumpleanos) pero no tienen un entorno seguro donde equivocarse: si
gastan mal, pierden el dinero de verdad.

Ademas, la mayoria de aplicaciones "de dinero para ninos" del mercado estan ligadas a
tarjetas, cuentas o servicios de pago reales, incluyen publicidad o exigen registro. Eso
introduce riesgos de privacidad y de gasto que no son aceptables para este publico.

Money Explorer responde a ese hueco: **un laboratorio de decisiones economicas totalmente
ficticio, sin dinero real, sin conexion y sin datos personales**.

## 2. Objetivos

### Objetivo general

Ensenar los conceptos financieros basicos (ingreso, gasto, ahorro, presupuesto, necesidad,
deseo y meta) mediante una economia simulada y gamificada.

### Objetivos especificos

1. Que el nino distinga una necesidad de un deseo.
2. Que reparta un ingreso limitado entre ahorrar, gastar y compartir.
3. Que experimente que el saldo se agota y que no se puede gastar lo que no se tiene.
4. Que fije metas de ahorro y observe su progreso.
5. Que revise sus decisiones pasadas en un historial comprensible.
6. Que mantenga la motivacion con experiencia, niveles e insignias.
7. Que todo esto ocurra sin riesgo: sin dinero real, sin Internet y sin datos personales.

## 3. Alcance

### Incluido

- 8 pantallas conectadas mediante Jetpack Navigation.
- Economia ficticia en "Monedas Explorer" con asignacion semanal de 60 monedas.
- Tienda simulada con 20 productos ficticios.
- Minijuego de clasificacion con 22 tarjetas.
- Hasta 3 metas de ahorro simultaneas.
- Historial completo con resumen semanal.
- Sistema de experiencia, niveles y 9 insignias.
- 7 capsulas educativas distribuidas por las pantallas.
- Persistencia local con Room y datos semilla.
- 53 pruebas automatizadas.
- Pipeline de CI/CD con GitHub Actions y APK publicable como Release.

### Excluido conscientemente

Dinero real, cuentas bancarias, pasarelas de pago, registro, login, servidor, publicidad,
compras dentro de la aplicacion, chat, analitica, rastreo, permiso de Internet, consejos de
inversion y recomendaciones de productos financieros.

## 4. Requisitos

### Funcionales

| ID | Requisito |
|----|-----------|
| RF-01 | El nino elige un avatar entre al menos 10 y puede escribir un nombre opcional |
| RF-02 | El nino elige una meta inicial: juguete, libro, bicicleta o personalizada |
| RF-03 | La pantalla de inicio muestra monedas disponibles, ahorradas, nivel, objetivo y porcentaje |
| RF-04 | El nino recibe una asignacion ficticia semanal |
| RF-05 | El presupuesto se reparte en ahorrar, gastar y compartir mediante botones + y - |
| RF-06 | El reparto nunca puede superar el dinero disponible |
| RF-07 | La tienda ofrece al menos 18 productos ficticios con precio e icono |
| RF-08 | Al comprar se descuentan monedas, se registra el gasto y aparece una reflexion |
| RF-09 | El minijuego ofrece al menos 20 tarjetas de necesidad o deseo con explicacion |
| RF-10 | El nino puede crear hasta 3 metas con nombre, icono y cantidad objetivo |
| RF-11 | Las aportaciones a metas se hacen con botones +5, +10 y +20 y muestran barra de progreso |
| RF-12 | El historial muestra ingresos, compras, ahorros y retiradas con icono y color |
| RF-13 | El historial muestra el resumen semanal: ganado, gastado y ahorrado |
| RF-14 | Existe un sistema de experiencia, niveles y al menos 7 insignias |
| RF-15 | Una insignia no se entrega dos veces |

### No funcionales

| ID | Requisito |
|----|-----------|
| RNF-01 | Funcionamiento completamente offline, sin permisos |
| RNF-02 | Interfaz para ninos: botones grandes, iconos, tarjetas, poco texto y colores claros |
| RNF-03 | Maximo 3 decisiones importantes por pantalla |
| RNF-04 | Nunca hay que escribir numeros: se usan botones + y - |
| RNF-05 | Todo el texto de la aplicacion en espanol |
| RNF-06 | Compatible desde Android 7.0 (`minSdk 24`) |
| RNF-07 | Los datos persisten entre sesiones |
| RNF-08 | El saldo nunca puede ser negativo |
| RNF-09 | Compilacion reproducible mediante Gradle Wrapper y GitHub Actions |

## 5. Arquitectura

MVVM sencillo en tres capas, sin librerias de inyeccion de dependencias:

```
┌────────────────────────────────────────────┐
│  UI (Jetpack Compose + Material 3)         │
│  8 pantallas + componentes reutilizables   │
└───────────────┬────────────────────────────┘
                │ StateFlow / eventos
┌───────────────▼────────────────────────────┐
│  ViewModels (uno por pantalla)             │
└───────────────┬────────────────────────────┘
                │ suspend / Flow
┌───────────────▼────────────────────────────┐
│  MoneyExplorerRepository                   │
│  aplica las reglas del dominio             │
└──────┬───────────────────────┬─────────────┘
       │                       │
┌──────▼──────────┐   ┌────────▼─────────────┐
│  domain/        │   │  Room (11 entidades) │
│  Kotlin puro    │   │  8 DAOs + semilla    │
└─────────────────┘   └──────────────────────┘
```

Las reglas criticas viven en `domain/` como funciones puras, lo que permite probarlas sin
emulador y garantiza que la UI no pueda saltarselas.

## 6. Pantallas

1. **Bienvenida**: 12 avatares, nombre opcional y meta inicial (tres decisiones).
2. **Inicio / Mi dinero**: disponibles, ahorradas, nivel, objetivo con porcentaje,
   asignacion semanal y capsula educativa.
3. **Mi presupuesto**: tres cubos (ahorrar, gastar, compartir) con botones + y -, contador
   de monedas pendientes y confirmacion.
4. **Tienda ficticia**: 20 productos con emoji, precio, categoria y reflexion al comprar.
5. **Necesidad o deseo**: 22 tarjetas con dos botones grandes y explicacion educativa.
6. **Metas de ahorro**: hasta 3 metas, barra de progreso y aportaciones +5 / +10 / +20.
7. **Historial**: resumen semanal y lista de movimientos con icono y color por tipo.
8. **Premios**: nivel, experiencia y 9 insignias (las bloqueadas con candado).

## 7. Gamificacion

| Accion | Experiencia |
|--------|-------------|
| Completar la bienvenida | 10 |
| Comprar en la tienda | 2 |
| Ahorrar o aportar a una meta | 5 |
| Acertar una tarjeta | 10 |
| Fallar una tarjeta | 2 |
| Confirmar un presupuesto | 15 |
| Completar una meta | 50 adicionales |

Cada 100 puntos se sube un nivel. Fallar tambien suma un poco: el objetivo es premiar el
intento y la reflexion, no castigar el error.

Las 9 insignias son: Primer ahorro, Ahorrador 50, Meta cumplida, Presupuesto perfecto,
5 decisiones correctas, 10 decisiones correctas, Semana responsable, Primera compra y
Comprador consciente.

## 8. Modelo de datos

11 entidades Room: `UserProfile`, `Wallet`, `Transaction`, `SavingsGoal`,
`GoalContribution`, `Budget`, `QuizQuestion`, `QuizAttempt`, `Badge`, `UserBadge` y
`ShopItem`.

El detalle completo, el diagrama entidad-relacion en Mermaid y las invariantes estan en
[`BASE_DE_DATOS.md`](BASE_DE_DATOS.md).

Invariantes principales: saldo nunca negativo, compras limitadas por el saldo, movimientos
persistentes, metas que conservan su progreso e insignias irrepetibles gracias a un indice
unico sobre `user_badges.badgeCode`.

## 9. Pruebas

53 pruebas automatizadas en 8 clases, ejecutables con `./gradlew testDebugUnitTest`:

- **Dominio (27 pruebas)**: reglas del monedero, presupuesto, recompensas, insignias y
  contenido educativo. Kotlin puro, sin Android.
- **Integracion (26 pruebas)**: repositorio contra Room en memoria bajo Robolectric,
  persistencia real cerrando y reabriendo la base de datos, y resumen semanal.

Casos exigidos y cubiertos: saldo inicial, registrar ingreso, realizar compra, impedir saldo
negativo, aportar a una meta, completar una meta, clasificacion necesidad/deseo,
presupuesto, persistencia Room e insignias sin duplicados.

## 10. Limitaciones

1. **El proyecto no se ha compilado en el entorno de generacion**: no habia Android SDK,
   Kotlin ni conexion de red. La primera compilacion real ocurre en GitHub Actions.
2. `gradle/wrapper/gradle-wrapper.jar` no se incluye por ser binario; los workflows lo
   generan con `gradle wrapper --gradle-version 8.9`.
3. No hay pruebas instrumentadas ni de UI Compose: solo unitarias y de integracion JVM.
4. El APK que produce la CI es de **depuracion** y no esta firmado para produccion.
5. Los textos estan escritos directamente en los composables en lugar de en `strings.xml`,
   por lo que traducir la aplicacion requiere refactorizar.
6. No hay migraciones Room: se usa `fallbackToDestructiveMigration()`.
7. Un unico perfil por instalacion: no hay modo multi-nino.
8. El icono de la aplicacion es un vector simple, sin icono adaptativo con capas.
9. Sin sonidos ni animaciones de recompensa.

## 11. Conclusiones

Money Explorer demuestra que se puede ensenar economia basica a ninos sin exponerlos a
ningun riesgo: la aplicacion no pide permisos, no se conecta a Internet, no recoge datos
personales y no maneja dinero real.

La separacion entre un dominio de Kotlin puro y una capa de datos con Room ha permitido
escribir 53 pruebas que blindan las reglas mas delicadas (saldo no negativo, compras
limitadas, insignias irrepetibles) sin necesitar emulador, lo que hace viable un pipeline de
CI rapido y verificable.

El resultado es un MVP completo y coherente: 8 pantallas conectadas, una economia ficticia
consistente, gamificacion que premia la reflexion mas que el acierto, y un proceso de
compilacion automatizado que produce un APK instalable a partir del codigo fuente.
