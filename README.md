# Patio Basket

Eres el entrenador del **CB Patio Sur** de Valdeolmos, no el dueño. Empiezas en la **Liga del Patio** y el consejo te deja un presupuesto. La partida está pensada para muchas temporadas: subir hasta la Liga Magna lleva una carrera, no una tarde.

Los nombres de ligas, clubes y jugadores son inventados. No hay marcas ni plantillas reales.

## Qué hay en esta versión (0.3.0)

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

- En **Inicio** el fondo es el parquet. Arriba, una franja azul marino con el presupuesto, la liga y el puesto, la temporada, la afición, la reputación y el buzón (el número rojo son ofertas). El balón naranja sigue sumando poco: en la Liga del Patio una plantilla normal ronda los 15–25 € por toque. Debajo van el quinteto, el próximo rival y el botón de jugar la jornada.
- Cada **jornada** abre el desglose: taquilla, tienda, prima, patrocinio, fichas, viaje (180 € abajo, 2.600 € en la Magna) y mantenimiento. La entrada se pone en Liga. En el Patio el precio justo ronda los 3 € y el aforo parte de 160 localidades: subir el precio llena menos y enfada a la afición. El patrocinio de camiseta abajo anda por unas decenas de euros por jornada, no por miles. Nada de esto acorta la subida a la Magna.
- El tope salarial de la Liga del Patio es 36.000 €. En la Liga Magna, 1.200.000 €. No se ficha por encima.
- **Mercado**: en la ventana puedes ofertar, aceptar o contraofertar. Las subastas duran dos jornadas. La IA puja de una en una. Si la puja final no llega a la reserva, no hay venta.
- **Instalaciones**: el primer nivel del pabellón en el Patio cuesta 4.500 €. Del 3 en adelante la obra tarda dos jornadas. El consejo autoriza 12.000 € de obra al año abajo y 280.000 € en la Magna.
- **Entrenador**: un partido da 1 punto de conocimiento y una victoria 3. El primer nodo cuesta 2; luego 4, 7 y 10, y cada uno pide el anterior. El sueldo personal y los años de contrato van aparte del presupuesto del club. Si cumples el objetivo y la directiva confía, sube la nómina y renuevan. Si fallas, bajan el sueldo o no renuevan. Las ofertas de otros banquillos enseñan su sueldo y caducan en jornadas.
- La **afición** (0–100) sube con victorias, entradas justas y ascensos, y baja con derrotas, entradas caras o vender a un ídolo. Mueve un poco el aforo, la tienda y la paciencia del consejo. La confianza de la directiva pesa en la renovación y en el despido: un descenso sigue costando el banquillo.
- Puedes poner a un jugador a la venta o en subasta en cualquier momento. Sigue en el quinteto hasta que se cierre el trato, y el trato solo se firma con el mercado abierto. La bandeja junta ofertas de banquillo, pujas por tus jugadores, patrocinios y el **parte semanal**.
- Cada jornada el parte cuenta lesiones, altas, cambios de media y avisos de fatiga o sanción. Un lesionado no entra en el quinteto y baja el toque. En Plantilla el quinteto se coloca en la media pista y tiene una nota de 0 a 110: una estrella (media 90 o más) suma bonus y jugar fuera de puesto resta. Despedir paga una indemnización, más barata con Negociación; si es un ídolo, baja la afición. El buzón marca los partes sin leer.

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
