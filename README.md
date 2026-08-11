# Money Explorer

Aplicacion Android nativa que ensena conceptos financieros basicos a ninos de 8 a 12 anos
mediante una economia **completamente ficticia**.

- Package ID: `com.kidslab.moneyexplorer`
- Version: 1.0.0
- Idioma: espanol
- Publico: 8-12 anos
- Funcionamiento: 100% offline

## Que hace

El nino recibe una asignacion ficticia semanal en "Monedas Explorer" y aprende a:

- repartirla entre **ahorrar**, **gastar** y **compartir**;
- comprar en una tienda simulada de 20 productos ficticios;
- distinguir **necesidades** de **deseos** con un minijuego de 22 tarjetas;
- crear hasta **3 metas de ahorro** y ver su progreso;
- revisar su **historial** y el resumen de la semana;
- ganar experiencia, subir de nivel y conseguir **9 insignias**.

## Que NO hace

Sin dinero real. Sin cuentas bancarias. Sin registro ni login. Sin servidor. Sin publicidad.
Sin compras. Sin chat. Sin analitica. Sin rastreo. **Sin permiso de Internet**
(el `AndroidManifest.xml` no declara ningun permiso).

Nunca ofrece consejos de inversion ni recomienda productos financieros reales.

## Pantallas

| # | Pantalla | Contenido |
|---|----------|-----------|
| 1 | Bienvenida | 12 avatares, nombre opcional, meta inicial (juguete, libro, bicicleta o personalizada) |
| 2 | Inicio / Mi dinero | Monedas disponibles y ahorradas, nivel, objetivo actual y porcentaje |
| 3 | Mi presupuesto | Reparto en ahorrar / gastar / compartir con botones + y - |
| 4 | Tienda simulada | 20 productos ficticios con precio, icono y reflexion al comprar |
| 5 | Necesidad o deseo | Minijuego de 22 tarjetas con explicacion educativa |
| 6 | Metas de ahorro | Hasta 3 metas, aportaciones rapidas +5 / +10 / +20, barra de progreso |
| 7 | Historial | Movimientos con icono y color, resumen semanal ganado / gastado / ahorrado |
| 8 | Premios | Experiencia, niveles e insignias |

## Tecnologia

Kotlin, Android nativo, Jetpack Compose, Material Design 3, MVVM, Room (KSP),
Coroutines y StateFlow, Gradle Wrapper, JDK 17, `minSdk 24`, `targetSdk 34`.

## Compilar

El proyecto se compila solo con el Gradle Wrapper:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

> El fichero `gradle/wrapper/gradle-wrapper.jar` es binario y **no se incluye** en este
> repositorio. Los workflows lo generan con `gradle wrapper --gradle-version 8.9` antes de
> compilar. En local basta con abrir el proyecto en Android Studio o ejecutar ese mismo
> comando una vez.

## Integracion continua

- `.github/workflows/android-build.yml`: ejecuta las pruebas, compila el APK de depuracion y
  lo sube como artefacto `app-debug`.
- `.github/workflows/release.yml`: al empujar la etiqueta `v1.0.0`, publica la Release
  *Money Explorer v1.0.0* con el APK `MoneyExplorer-v1.0.0.apk`.

## Pruebas

53 pruebas unitarias y de integracion (JUnit4 + Robolectric + Room en memoria):
saldo inicial, ingresos, compras, prohibicion de saldo negativo, aportaciones a metas,
metas completadas, clasificacion necesidad/deseo, presupuesto, persistencia Room e
insignias sin duplicados.

## Documentacion

- [`docs/MEMORIA_DESCRIPTIVA.md`](docs/MEMORIA_DESCRIPTIVA.md)
- [`docs/MANUAL_USUARIO.md`](docs/MANUAL_USUARIO.md)
- [`docs/MANUAL_TECNICO.md`](docs/MANUAL_TECNICO.md)
- [`docs/BASE_DE_DATOS.md`](docs/BASE_DE_DATOS.md)
- [`docs/SUBIR_A_GITHUB.md`](docs/SUBIR_A_GITHUB.md)

## Licencia

MIT. Ver [`LICENSE`](LICENSE).
