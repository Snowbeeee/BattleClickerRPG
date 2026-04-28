# ⚔️ Battle Clicker RPG

**Battle Clicker RPG** es un videojuego **RPG incremental / clicker** para **Android**, desarrollado como proyecto indie con un fuerte enfoque en **sistemas de juego, progresión, estadísticas y estabilidad técnica**.

El juego combina mecánicas de clicker clásico con elementos de RPG: jefes, habilidades, objetos y seguimiento detallado del progreso del jugador, todo presentado en una interfaz fullscreen inmersiva.

---

## 🎮 Características principales

- 🖱️ Combate **Clicker RPG**
- 👹 Bosses por niveles con tiempos récord
- 🧙 Sistema de habilidades con estadísticas de uso
- 🎒 Objetos consumibles con tracking persistente
- 📊 Pantalla final de estadísticas animada
- 🕒 Seguimiento del tiempo total jugado
- 🗺️ Contenido secreto desbloqueable
- 🌍 Soporte multi-idioma
- 🔊 Sistema de audio centralizado
- 📱 Modo fullscreen inmersivo (sin barras del sistema)

---

## 📊 Sistema de estadísticas

El juego registra y persiste información como:

- Total de clicks
- Intentos realizados
- Muertes
- Tiempo total jugado
- Mejores tiempos contra bosses
- Uso de habilidades
- Uso de objetos

Estas estadísticas se muestran en una **pantalla final animada**, con contadores progresivos y feedback visual.

---

## 🗄️ Base de datos (SQLite)

- Base de datos incluida desde `assets/game.db`
- Copia automática solo en la primera instalación
- Sistema de **migraciones por versión**
- Sin pérdida de progreso del jugador
- Preparada para ampliaciones futuras

```
Instalación nueva → copia desde assets
Actualización → migraciones incrementales
```

---

## 🔊 Sistema de audio

- Gestión centralizada mediante `SoundManager`
- Uso de `SoundPool` para efectos de sonido
- Anti-spam de sonidos
- Variación de pitch y volumen en enemigos
- Respeta los ajustes de volumen del jugador
- Sonidos de UI, combate y eventos especiales

---

## 🖥️ Interfaz y experiencia de usuario

- UI completamente **fullscreen (immersive mode)**
- Reaplicación automática del modo inmersivo al recuperar foco
- Diálogos y pantallas especiales sin romper el fullscreen
- Animaciones suaves y feedback constante
- Soporte para orientación vertical y horizontal

---

## 🧩 Arquitectura del proyecto

- Lenguaje: **Java (Android SDK)**
- Arquitectura modular y mantenible
- Separación clara de responsabilidades:
  - `ui` → Activities, Dialogs y Fragments
  - `data` → SQLite y DAOs
  - `audio` → Gestión de sonido
  - `core` → Lógica del juego

---

## 🚀 Estado del proyecto

🛠️ **En desarrollo activo**

El núcleo del juego y los sistemas principales están implementados y el proyecto está preparado para seguir creciendo con nuevo contenido, mejoras y futuras publicaciones.

---

## 👤 Autores

**Juan Miguel Sarria Orozco** 

**Alejandro Estébanez Moreno** 

**Eduardo García Rivas** 

---

## 📜 Licencia

Este proyecto es propiedad del autor.  
El código y los recursos no pueden ser reutilizados sin permiso explícito.