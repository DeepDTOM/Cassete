# 📼 Cassete: Retro-Cyberpunk Audio Deck

[![Android Studio](https://img.shields.io/badge/Android%20Studio-EF5350?style=for-the-badge&logo=android-studio&logoColor=white)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)

**Cassete** es un reproductor de audio para Android inspirado en las pletinas **Sony de los 90** y la estética **Cypherpunk**. Combina animaciones mecánicas de cinta, generación de *hiss* en tiempo real y reproducción continua en segundo plano.

![Captura de pantalla de Cassete: Retro-Cyberpunk Audio Deck](https://github.com/DeepDTOM/Cassete/blob/master/Captura%20de%20pantalla_20261207_144537.png?raw=true)

---

## 🛠 Características Principales

### 🔋 Experiencia Analógica
* **Mecánica de Cinta Dinámica**: El grosor visual de los rollos izquierdo y derecho cambia según el progreso de la pista, además de rotar en sincronía.
* **Generador de Hiss**: Síntesis de ruido en tiempo real mediante `AudioTrack` para aportar textura de cinta magnética.
* **Estética Sony UX-S 90**: Superficies de metal cepillado, biseles y tornillería industrial.

### ⚡ Detalles Cyberpunk
* **Efecto Scanlines**: Superposición visual tipo CRT con líneas de escaneo y *micro-glitches* puntuales.
* **Acentos Neón**: Tornillos en verde neón, indicador de encendido con *glow* y etiqueta amarilla *CYPHERPUNK*.

### 🎼 Reproducción y Controles
* **Formatos Soportados**: FLAC, MP3 y WAV.
* **Carga por Carpeta (*Eject*)**: Selecciona carpetas completas como si fueran cintas de larga duración.
* **Persistencia**: Guarda automáticamente la última carpeta cargada al reabrir la aplicación.
* **Pantalla Digital**: Título con desplazamiento *marquee*, contador de tiempo y *VU Meter* reactivo.

### 📱 Sistema y Rendimiento
* **Modo Bloqueo Horizontal**: Simplifica la vista al casete en rotación al bloquear la pantalla.
* **Reproducción en Segundo Plano**: Uso de *Wake Locks* para mantener el audio activo con la pantalla apagada o la app en segundo plano.

---

## 🚀 Instalación

### Requisitos
* **Android Studio** actualizado y SDK de Android configurado.
* Dispositivo o emulador Android compatible con los formatos de audio y permisos de almacenamiento seleccionados.

### Pasos
1. Clona este repositorio:
   ```bash
   git clone <URL-DEL-REPOSITORIO>
