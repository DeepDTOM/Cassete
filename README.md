# 📼 Cassete: Retro-Cyberpunk Audio Deck

[![Android Studio](https://img.shields.io/badge/Android%20Studio-EF5350?style=for-the-badge&logo=android-studio&logoColor=white)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)

**Cassete** no es solo un reproductor de música; es una pieza de tecnología analógica recuperada de una distopía futurista. Inspirado en las legendarias pletinas **Sony de los 90** y fusionado con una estética **Cypherpunk**, este reproductor ofrece una experiencia visual y auditiva inmersiva para los amantes de lo retro y lo tecnológico.

---

## 🛠 Características Principales

### 🔋 Experiencia Analógica Realista
*   **Mecánica de Cinta Dinámica**: Los carretes no solo giran; el volumen de la cinta se traslada físicamente del rollo izquierdo al derecho según el progreso de la canción.
*   **Generador de Hiss (Siseo)**: Algoritmo de audio en tiempo real que genera ruido blanco sutil para emular la imperfección de las cintas magnéticas.
*   **Diseño Sony UX-S 90**: Interfaz refinada con texturas de metal cepillado, tornillos industriales y biseles de profundidad.

### ⚡ Guiños Cyberpunk
*   **Efecto Scanlines**: Capa visual que emula los monitores CRT antiguos con líneas de escaneo y micro-glitches aleatorios.
*   **Neon Accents**: Tornillos en verde neón y pegatina "CYPHERPUNK" amarilla con letras negras para un look rebelde.
*   **Power LED**: Indicador de encendido con lente de cristal y resplandor dinámico (Glow effect).

### 🎼 Funcionalidad de Audio Avanzada
*   **Soporte Total**: Reproduce formatos estándar y de alta fidelidad como **FLAC**, MP3 y WAV.
*   **Carga de Cintas (Carpetas)**: El botón *Eject* permite seleccionar carpetas completas, funcionando como una cinta de larga duración.
*   **Memoria Persistente**: Recuerda automáticamente la última carpeta seleccionada para que la música esté lista al abrir la app.
*   **Pantalla Digital Inteligente**: Visor LCD con efecto *marquee* para títulos largos, contador de tiempo y **VU Meter** reactivo.

### 📱 Optimización de Sistema
*   **Modo Bloqueo Inmersivo**: Al bloquear el dispositivo, la interfaz se simplifica para mostrar únicamente el casete girando en posición horizontal.
*   **Background Playback**: Optimizado con *Wake Locks* para evitar cortes de audio cuando la pantalla se apaga o la app pasa a segundo plano.

---

## 🚀 Instalación

1. Clona este repositorio.
2. Abre el proyecto en **Android Studio**.
3. Compila el módulo `:app` y genera tu APK.
4. ¡Carga tu música y disfruta del siseo analógico!

---

## 🛠 Tecnologías Utilizadas

*   **Lenguaje**: Kotlin
*   **Motor de Audio**: `MediaPlayer` + `AudioTrack` (para generación de ruido sintético).
*   **UI**: XML avanzado con `ConstraintLayout`, `CardView`, `Flow` y `Layer-lists` personalizados.
*   **Animaciones**: `RotateAnimation` y manipulación dinámica de `LayoutParams` en tiempo real para el volumen de la cinta.

---


> — **Proyecto Cassete**
