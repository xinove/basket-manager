# Patio Basket

Eres el entrenador del **CB Patio Sur** de Valdeolmos, no el dueño. Empiezas en la **Liga del Patio** y el consejo te deja un presupuesto. La partida está pensada para muchas temporadas: subir hasta la Liga Magna lleva una carrera, no una tarde.

Los nombres de ligas, clubes y jugadores son inventados. No hay marcas ni plantillas reales.

## Qué hay en esta versión (0.2.0)

- Seis categorías de diez equipos, de abajo arriba: **Liga del Patio**, **Liga Autonómica**, **Primera Nacional**, **División de Plata**, **División de Oro** y **Liga Magna**. Ida y vuelta (18 jornadas). Ascienden dos y descienden dos.
- El dinero de la barra es el **presupuesto del club**. Cada jornada se cobran fichas, viaje y mantenimiento. La taquilla entra en casa. Si te pasas de presupuesto, baja la moral y el consejo puede obligar a vender.
- **Mercado** con ventanas (pretemporada y mitad de liga): comprar, ofertas de otros clubes, contraoferta, agentes libres y **subastas** de dos jornadas, con precio de reserva.
- **Instalaciones** (pabellón, vestuarios, gimnasio, cantera, médico, tienda, ojeadores), pagadas con el presupuesto y con un tope de obra que marca el consejo cada temporada.
- **Entrenador**: puntos de conocimiento, árbol (táctica, desarrollo, mercado, vestuario, economía) y ofertas de banquillo. Si aceptas, cambias de club y dejas allí plantilla, presupuesto e instalaciones. El árbol y la reputación se quedan. Una mala temporada puede destituirte.
- Retratos y escudos en pixel art. Partidas viejas se reinician: no son compatibles con esta versión.

La lógica de liga, partidos y economía está en Kotlin puro (`app/src/main/java/es/patio/basket/game`), sin dependencias de Android, y tiene tests de unidad. La partida se guarda como JSON en DataStore.

## Requisitos

- Android Studio que acepte Android Gradle Plugin 9.3 (esta instalación llega hasta la 9.3.0).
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

- En **Inicio** está el presupuesto, el objetivo del consejo y el balón. El toque ingresa poco: en la Liga del Patio una plantilla normal ronda los 15–25 € por toque, y a partir de cierto nivel de plantilla crece más despacio. La tienda y el árbol de economía lo suben.
- Cada **jornada** resta la parte de las fichas, el viaje (180 € abajo, 2.600 € en la Magna) y el mantenimiento. En casa entra la taquilla (unos 1.050 € abajo; el pabellón la multiplica).
- El tope salarial de la Liga del Patio es 36.000 €. En la Liga Magna, 1.200.000 €. No se ficha por encima.
- **Mercado**: en la ventana puedes ofertar, aceptar o contraofertar. Las subastas duran dos jornadas. La IA puja de una en una. Si la puja final no llega a la reserva, no hay venta.
- **Instalaciones**: el primer nivel del pabellón en el Patio cuesta 4.500 €. Del 3 en adelante la obra tarda dos jornadas. El consejo autoriza 12.000 € de obra al año abajo y 280.000 € en la Magna.
- **Entrenador**: un partido da 1 punto de conocimiento y una victoria 3. El primer nodo cuesta 2; luego 4, 7 y 10, y cada uno pide el anterior. Al cerrar la temporada, si no cumples el objetivo y además desciendes o acabas en los dos últimos, te destituyen.

## Hoja de ruta

1. Quinteto elegido a mano y un parte de partido más largo.
2. Más rondas de copa visibles, no solo el cierre de temporada.
3. Negociación con cifra libre, además de los botones de oferta.

## Versiones

- Android Gradle Plugin 9.3.0 (la 9.5 pide un Android Studio más nuevo)
- Kotlin 2.5.0
- Jetpack Compose (BOM 2026.09.00, Compose 1.12.1), Material 3. Compose 1.13 pide `compileSdk` 37.1, y esa plataforma menor exige AGP 9.3.1 o superior.
- Gradle 9.9.3, vía el wrapper (AGP 9.3 pide como mínimo Gradle 9.5)
- `minSdk` 26, `compileSdk` 37, `targetSdk` 37
