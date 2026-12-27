# Relato Misionero (`misionero.y.rumbo`)

Aplicación Android (Kotlin + Jetpack Compose + Material 3) para el estudio semanal del **Misionero Adventista (Adultos e Infantil)** de la Iglesia Adventista del Séptimo Día.

## Características
- **Vista "Este Sábado":** Detecta automáticamente el sábado actual o próximo y destaca el relato de la semana.
- **Misionero Adultos + Infantil:** Cambio rápido entre ediciones desde la pantalla principal.
- **Lector pensado para la iglesia:** Tamaño de letra ajustable (14–28 pt), tema Claro / Sepia / Oscuro, opción de mantener la pantalla encendida, cápsula informativa, nota de ofrenda y botón de compartir.
- **Videos oficiales:** Enlace directo a *Mission Spotlight* (`adventistmission.org/mission-awareness/mission-spotlight/weekly`).
- **Offline-first + Actualización remota:** Todo el trimestre está embebido offline y se puede actualizar sin publicar un nuevo APK/AAB mediante GitHub Pages (`docs/content/`).

## Actualizar contenido trimestral sin subir nueva versión
1. Agrega el archivo del nuevo trimestre en `docs/content/es/2027-q2.json` (y en `app/src/main/assets/content/es/` si también lo quieres embebido).
2. Registra el trimestre en `docs/content/manifest.json`.
3. Haz `git push` a `main`. GitHub Pages publicará los archivos y los usuarios podrán sincronizar desde el ícono de nube en la app.

## Política de Privacidad
Disponible en `docs/privacy.html` (publicada vía GitHub Pages en `https://abramfer.github.io/RelatoMisionero/privacy.html`).
