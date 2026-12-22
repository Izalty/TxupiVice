# TxupiVice 🥚

Un "digivice" para Android para jugar con tus amigos. Cada **Txupi** es un amigo convertido en criatura (con sus sprites 3D): lo cuidas, lo entrenas, combates y evoluciona a distintas versiones según cómo lo hayas criado.

Hecho en **Java** con Views clásicas de Android (layouts XML). No usa librerías externas.

## Cómo abrirlo

1. Abre la carpeta `TxupiVice` en **Android Studio**.
2. Deja que sincronice Gradle (te pedirá aceptar la licencia del SDK si es la primera vez).
3. Pulsa ▶ Run con un móvil conectado o un emulador.

Para pasar la app a tus amigos: **Build → Build APK(s)** y envíales el archivo `app/build/outputs/apk/debug/app-debug.apk`.

## Cómo se juega

| Botón | Qué hace |
|---|---|
| 🍙 Comer | Comida (+1 hambre) o golosina (+1 ánimo, engorda) |
| 🏋️ Entrenar | Minijuego de 3 intentos: para la barra en la zona verde. Sube Fuerza, Defensa, Velocidad o Mente. Gasta 1 de energía |
| ⚔️ Combatir | Combate contra un Txupi salvaje. 👊 gana a ✨, ✨ gana a 💨, 💨 gana a 👊. Gana choques para cargar el ataque especial 🔥 |
| 🧹 Limpiar | Quita las cacas (si se acumulan, enferma) |
| 💡 Luz | Apagar la luz para que duerma: gasta menos y recupera energía más rápido |
| 💊 Curar | Cura la enfermedad |
| 📊 Estado | Ficha completa y tiempo para la próxima evolución |
| 🤝 Amigos | Combates entre amigos con códigos (ver abajo) |
| 📖 Txupidex | Colección de formas, con pistas de cómo conseguir cada una |
| ⚙️ Ajustes | Nombre, velocidad del tiempo, retirar Txupi, salón de la fama |

Cuando tu Txupi necesita algo **llama** (❗ y vibración). Si no le haces caso en 15 minutos, suma un **error de cuidado**.

### Evolución

Huevo → Bebé → Novato → **Campeón** → **Definitivo**. Por defecto:

- Huevo: 1 minuto · Bebé: 20 min · Novato: 6 h · Campeón: 24 h (se cambia en `stageMinutes`).
- De Novato a Campeón decide **tu stat más alta** (Fuerza/Defensa → Bruto, Velocidad → Rayo, Mente → Sabio). Con 4 o más errores de cuidado, o si no ha entrenado, sale la versión **Gamberro**.
- De Campeón a Definitivo hacen falta **victorias** y pocos errores de cuidado; si no, acaba en la versión vaga (Sofá).

Para probar rápido, pon la velocidad del tiempo a x60 o x600 en Ajustes.

### Combates con amigos (sin servidor)

1. En 🤝 Amigos pulsa **Compartir** y manda tu código por WhatsApp/Telegram.
2. Tu amigo lo pega en su TxupiVice y combate contra tu Txupi (controlado por la IA).
3. Tú haces lo mismo con el suyo.

Todos tenéis que tener la misma Txupidex (el mismo `txupis.json`).

## Poner los sprites 3D de tus amigos

1. Renderiza a cada Txupi como **PNG con fondo transparente**, unos 512×512 px, el personaje centrado y apoyado abajo.
2. Nombra cada archivo con el **id de la forma** y ponlo en `app/src/main/assets/txupis/`:
   `txupiko_huevo.png`, `txupiko_bebe.png`, `txupiko_novato.png`, `txupiko_fuerte.png`, ...
3. Recompila. Si falta alguna imagen, la app dibuja un Txupi provisional.

La app les da un efecto 3D: los Txupis respiran, botan y giran un poco sobre sí mismos.

## Personalizar los Txupis: `app/src/main/assets/txupis.json`

- Cada elemento de `lines` es un amigo: `name`, `friend` (el nombre de tu amigo), `color` (también es el color de la carcasa) y sus `forms`.
- Cada forma tiene `id`, `name`, `stage` (0 a 4), `attack`, `description`, `bonus` (stats que gana al evolucionar) y `evolutions`.
- Las evoluciones se prueban **en orden** y gana la primera que se cumple. La última debería ir sin requisitos, para que siempre haya una.
- Requisitos en `min` / `max`: `fuerza`, `defensa`, `velocidad`, `mente`, `total`, `careMistakes`, `wins`, `battles`, `weight`, `trainings`. Y `dominant`: lista de stats, una de las cuales tiene que ser la más alta.

Para añadir un amigo nuevo, copia una línea entera, cambia los ids (que no se repitan) y añade sus imágenes.

## Estructura del código

```
app/src/main/java/com/txupivice/
├── MainActivity.java       carcasa + cambio de páginas + animación de evolución
├── Game.java               controlador: une reglas, guardado y vibración
├── data/                   modelo: Txupidex (JSON), Pet, GameState, guardado
├── game/                   reglas puras (sin Android): GameEngine, BattleEngine, FriendCode
├── pages/                  una clase por pantalla del LCD (Home, Entreno, Combate...)
└── ui/                     vistas propias: TxupiView (sprite animado), PlaceholderPainter, TimingBarView...
```

Tests de la lógica: `app/src/test/java/com/txupivice/GameEngineTest.java` (en Android Studio: botón derecho → Run).
