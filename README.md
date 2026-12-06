# Patio Basket

Gestor de un club humilde de baloncesto, en el espíritu de *PC Basket* y con un toque en pantalla que hace crecer la caja, al estilo de los idle de móvil. Empiezas en **Primera Nacional**, con el **CB Patio Sur** de Valdeolmos, y la temporada se simula jornada a jornada.

Los nombres de ligas, clubes y jugadores son inventados. No hay marcas ni plantillas reales.

## Qué hay en esta versión (0.1.0)

- Cuatro pantallas: **Inicio** (resumen y el balón que ingresa dinero), **Plantilla**, **Liga** (clasificación, calendario y plan de partido) y **Mercado** (cerrado, a propósito).
- Tres categorías de ocho equipos: División de Honor, Liga Federativa y Primera Nacional. Calendario de ida y vuelta.
- Partidos simulados con las medias del quinteto, el banquillo y un plan sencillo: ritmo, defensa individual o en zona, y jugada clave.
- Al cerrar la temporada, ascienden dos y descienden dos. El dinero y la plantilla siguen en la partida.
- El dinero de cada toque depende de la media y del puesto de la plantilla, y se guarda en el teléfono.

La lógica de liga, partidos y economía está en Kotlin puro (`app/src/main/java/es/patio/basket/game`), sin dependencias de Android, y tiene tests de unidad. La partida se guarda como JSON en DataStore.

## Requisitos

- Android Studio actual, capaz de abrir un proyecto con Android Gradle Plugin 9.5.
- JDK 17 o superior. El JDK que trae Android Studio vale. En terminal también sirve un JDK 21.
- Android SDK con la plataforma **API 37** (`platforms;android-37`) y build-tools 37. Android Studio la descarga al sincronizar si falta.

No hace falta tener Gradle instalado: el proyecto incluye el wrapper (`./gradlew`).

## Abrir el proyecto

1. Clona el repositorio y abre la carpeta en Android Studio (*File → Open*) o en Cursor.
2. Espera a que termine el *Sync* de Gradle. La primera vez descarga dependencias y, si hace falta, el SDK.
3. Si el sync dice que no encuentra el SDK, abre *Settings → Languages & Frameworks → Android SDK* y anota la ruta. Android Studio escribe `local.properties` con `sdk.dir=...`. Ese archivo no se sube a git.

## Compilar

En la raíz del proyecto:

```bash
./gradlew assembleDebug
./gradlew test
```

El APK de depuración queda en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

En Android Studio también puedes usar el botón **Run** con el teléfono conectado.

## Instalarla en el teléfono

1. En el teléfono: **Ajustes → Información del teléfono** y pulsa siete veces **Número de compilación** hasta que se activen las opciones de desarrollador.
2. Entra en **Ajustes → Sistema → Opciones de desarrollador** (la ruta cambia un poco según la marca) y activa **Depuración USB**.
3. Conecta el teléfono por USB. Si pregunta el modo, elige **Transferencia de archivos**. Acepta el aviso de «¿Permitir depuración USB?» y marca recordarlo.
4. Comprueba que el ordenador lo ve. El `adb` está en `platform-tools` del Android SDK:

```bash
adb devices
```

Tiene que aparecer el dispositivo como `device`, no como `unauthorized`.

5. Instala el APK:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`-r` sustituye una instalación anterior sin borrar los datos. Si prefieres no usar la terminal, en Android Studio elige el teléfono en el desplegable de dispositivos y pulsa **Run**.

La app se llama **Patio Basket** y no pide internet.

## Cómo se juega

- En **Inicio**, toca el balón. Cada toque suma euros según la plantilla. El saldo queda guardado.
- En **Liga**, elige ritmo, defensa y jugada, y pulsa **Simular jornada**. Se disputan a la vez los partidos de las tres categorías. La tabla usa 2 puntos por victoria y desempata por la diferencia de tantos.
- Cuando no queden jornadas, **Cerrar temporada** aplica ascensos y descensos (dos por categoría, salvo que ya estés en la cima o en el fondo), cumple un año a los jugadores y genera el calendario nuevo.
- **Plantilla** enseña puesto, edad, cinco atributos, valor de mercado y ficha anual. La ficha se muestra, pero todavía no se cobra.
- **Mercado** explica lo que vendrá. No se puede fichar.

## Hoja de ruta

1. **Mercado de fichajes.** Comprar y vender. El valor ya depende de la media y de la edad; faltan la oferta, el salario al fichar y que el jugador nuevo entre en el toque.
2. **Estadios.** Del patio al polideportivo, al pabellón municipal y a un pabellón grande. Suben la taquilla del día de partido y el ingreso del toque.
3. **Tácticas avanzadas.** Quinteto titular elegido a mano, banquillo, ajustes por rival y un parte de partido más legible que el marcador pelado.
4. **Balance económico.** Cobrar fichas, ingresos de abonos y de partido, y una caja que también pueda quedarse en números rojos.

## Versiones

- Android Gradle Plugin 9.3.0 (la 9.5 pide un Android Studio más nuevo)
- Kotlin 2.5.0
- Jetpack Compose (BOM 2026.09.00, Compose 1.12.1), Material 3. Compose 1.13 pide `compileSdk` 37.1, y esa plataforma menor exige AGP 9.3.1 o superior.
- Gradle 9.9.3, vía el wrapper (AGP 9.3 pide como mínimo Gradle 9.5)
- `minSdk` 26, `compileSdk` 37, `targetSdk` 37
