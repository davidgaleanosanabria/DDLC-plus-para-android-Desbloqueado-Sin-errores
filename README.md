# DDLC Plus Mobile Nexora

Bifurcación de [HiroStuff/DDLC-Plus-Mobile](https://github.com/HiroStuff/DDLC-Plus-Mobile) con parches personales para compilar un APK de Android de *Doki Doki Literature Club! Plus* desde GitHub Actions, sin necesidad de Ren'Py instalado en el equipo.

> Uso personal y educativo. El contenido de DDLC pertenece a Team Salvato. Este proyecto no es oficial.

## Contenido del repositorio

```
.
├── .github/workflows/
│   └── Buidl_apk_0.2.yml        # Workflow que compila el APK
└── DDLC-Plus-Mobile-main/
    ├── game/                    # Código y assets del juego (Ren'Py)
    ├── android.json             # Nombre, paquete, versión e icono del APK
    ├── android-presplash.jpg    # Pantalla de carga (logo DDLC)
    ├── android-downloading.jpg  # Pantalla de descarga
    ├── android-icon_foreground.png  # Icono adaptativo (primer plano)
    ├── android-icon_background.png  # Icono adaptativo (fondo)
    └── android-overlay/
        └── org/renpy/android/
            └── PlaybackService.java  # Reproductor de música para Android
```

## Cambios respecto al original

- **Desbloqueo de Plus:** `game/zzz_force_plus.rpy` y bloques `# === FORCE PLUS ===` en `definitions-plus.rpy` desbloquean todo el contenido de Plus al arrancar.
- **Identidad del APK:** nombre *Doki Doki Literature Club! Plus Nexora* y paquete `com.nexora.dokidokiliteratureclubplus`, para que pueda convivir con DDLC original.
- **Iconos:** icono adaptativo con el badge de DDLC en lugar del icono por defecto de Ren'Py.
- **Clase `PlaybackService`:** el proyecto base la usa para la música, la configuración y la galería en Android, pero no la incluye en el build. El workflow la monta en el proyecto RAPT del builder.

## Compilar el APK

El workflow se ejecuta manualmente desde la pestaña **Actions**:

1. Entra a **Actions** → **Crear APK de Android**.
2. Pulsa **Ejecutar flujo de trabajo**.
3. Al terminar, descarga el artefacto `DDLC-Plus-Mobile-apk` desde la ejecución. Es un `.zip` que contiene el `.apk`.

El paso **Compilar APK** verifica que exista `android-overlay/org/renpy/android/PlaybackService.java` antes de empezar. Si falta, falla con un mensaje claro.

## Instalar en Android

1. Descomprime el artefacto y copia el `.apk` al teléfono.
2. Permite la instalación de apps desconocidas para el gestor de archivos que uses.
3. Instala el APK.

## Estado

- [x] Compilación del APK desde GitHub Actions
- [x] Desbloqueo de Plus
- [x] Icono y pantalla de carga con el logo de DDLC
- [ ] Música, configuración y galería verificadas en el celular

## Créditos

- **Team Salvato** por *Doki Doki Literature Club!*
- **HiroStuff** por la versión móvil original
- **Ren'Py** por el motor del juego
- 
