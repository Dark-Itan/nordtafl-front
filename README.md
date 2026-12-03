# NordTafl Mobile

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Railway-0B0D0E?logo=railway&logoColor=white)

## Introducción

**Hnefatafl**, conocido como el ajedrez vikingo, es un juego de estrategia por turnos en el que un bando defiende a su rey mientras el otro intenta capturarlo. **NordTafl Mobile** lleva esa experiencia a Android con una interfaz moderna, cuentas de usuario y partidas online 1v1.

La aplicación permite registrarse, iniciar sesión, encontrar oponente mediante matchmaking, jugar la partida, consultar la clasificación ELO y revisar el historial de enfrentamientos. Está pensada tanto para jugadores que descubren el Hnefatafl por primera vez como para quienes buscan partidas rápidas y competitivas.

## Funcionalidades

- **Autenticación completa:** registro, inicio de sesión, verificación por OTP, recuperación de contraseña, Google Sign-In y renovación de sesión.
- **Perfil de usuario:** datos personales, avatar, cambio de contraseña, estadísticas y eliminación de cuenta.
- **Acceso rápido:** desbloqueo mediante huella dactilar con `BiometricPrompt`.
- **Lobby y matchmaking:** búsqueda de oponente online 1v1 y punto de entrada al resto de la app.
- **Partida:** tablero de Hnefatafl, selección y movimiento de piezas, estado del turno y fin de partida.
- **Ranking:** clasificación de jugadores por puntuación ELO.
- **Historial:** últimas partidas con resultado y oponente, con descarte de entradas mediante swipe.

## Arquitectura

El proyecto sigue **MVVM con Clean Architecture**, organizado **por features**. Cada feature es un módulo vertical con sus propias capas, de modo que el código de una funcionalidad no se mezcla con el de otra.

```mermaid
flowchart LR
    UI["UI · Jetpack Compose"] --> VM["ViewModel · StateFlow"]
    VM --> DOMAIN["Domain · UseCases / Repositories"]
    DOMAIN --> DATA["Data · DataSources / DTOs"]
    DATA --> API["Retrofit → Backend Railway"]
    DATA --> LOCAL["DataStore / SharedPreferences"]
```

```
app/src/main/java/com/example/nordtafl/
├── core/
│   ├── navigation/   # Grafo de navegación
│   ├── network/      # Retrofit, interceptores y manejo de errores
│   ├── security/     # Tokens, sesión y almacenamiento cifrado
│   └── ui/           # Tema, componentes y utilidades visuales
└── features/
    ├── auth/         # Login, registro, OTP, Google Sign-In y refresh de token
    ├── splash/       # Arranque y validación de sesión
    ├── onboarding/   # Tutorial inicial
    ├── lobby/        # Home, estadísticas y matchmaking
    ├── profile/      # Perfil, avatar, contraseña, biometría y baja de cuenta
    ├── game/         # Tablero, movimientos y estado de la partida
    ├── ranking/      # Clasificación ELO
    └── history/      # Historial de partidas
```

## Estructura por Features

Cada feature del proyecto replica la misma estructura interna para mantener el aislamiento y la cohesión:

| Capa | Responsabilidad |
| :--- | :--- |
| `presentation` | Pantallas Compose, `UiState` y ViewModels. La UI solo reacciona al estado. |
| `domain` | Modelos, contratos de repositorio, validadores y UseCases. |
| `data` | Implementaciones de repositorio, DataSources, DTOs y mapeos `toDomain()`. |

Principios que se respetan en todo el proyecto:

- La UI no contiene lógica de negocio: únicamente renderiza el `UiState`.
- Los ViewModels no conocen Retrofit, el almacenamiento de tokens ni APIs de Android.
- Los DTOs de red mueren en la capa `data`; el dominio trabaja con sus propios modelos.
- Los errores se propagan como `Result` con excepciones tipadas, nunca como `Exception` genérica.
- La sesión se guarda con `EncryptedSharedPreferences` y `DataStore`; la persistencia local de cada feature usa su propio DataSource.

## Stack y versiones

| Componente | Versión |
|---|---|
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.1.1 |
| Jetpack Compose BOM | 2026.02.01 |
| Material 3 | vía Compose BOM |
| Retrofit + Gson | 2.11.0 |
| OkHttp Logging | 4.12.0 |
| DataStore Preferences | 1.1.1 |
| Firebase Auth BOM | 33.7.0 |
| Biometric | 1.2.0-alpha05 |
| minSdk / targetSdk / compileSdk | 26 / 36 / 37 |

## Requisitos

- **Android Studio**
- **JDK 21**
- Dispositivo o emulador Android con **API 26 o superior**
- **Conexión a internet** (partidas y datos se obtienen del backend)

## Cómo ejecutar

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/Dark-Itan/nordtafl-front.git
   ```

2. Abrir el proyecto en **Android Studio**.
3. Sincronizar Gradle (*Sync Project with Gradle Files*).
4. Ejecutar la app en un dispositivo o emulador.

El backend ya está desplegado en Railway y la app apunta a él, por lo que **no necesitas configurar ninguna URL ni credencial de servidor**.

## Archivos de configuración privados

Por seguridad, las credenciales de servicios externos **no se incluyen en el repositorio**. El proyecto integra Google Sign-In mediante Firebase, que requiere dos archivos locales:

- `app/google-services.json`
- `local.properties`, con el Client ID web de Google

Ambos están excluidos en `.gitignore`. Si necesitas compilar la app con el inicio de sesión de Google habilitado, solicita estos archivos al autor y colócalos en las rutas indicadas. La configuración se entrega por un canal privado y nunca se versiona.

## Vista previa

![NordTafl Mobile](preview.png)

## Alcances de esta versión

- Flujo completo de autenticación con cuenta propia y con Google.
- Gestión de perfil: datos, avatar, contraseña y eliminación de cuenta.
- Matchmaking online 1v1 y partida funcional de Hnefatafl.
- Ranking ELO e historial de partidas.
- Arquitectura por features con separación estricta de capas.
- Interfaz completa en Jetpack Compose con Material 3.

## Limitaciones conocidas

- El descarte de partidas del historial se guarda **localmente**; no elimina la partida en el servidor.
- La reproducción paso a paso de partidas antiguas aún no está implementada.
- El matchmaking es online 1v1: no existen salas privadas por código.
- La app requiere conexión a internet para jugar; no hay modo offline.

## Roadmap · Segunda versión

- Salas privadas para jugar con amigos mediante código de invitación.
- Modo contra bot para practicar sin conexión.
- Reproducción de partidas del historial, movimiento a movimiento.
- Eliminación de partidas del historial también en el servidor.
- Notificaciones de turno y de partida encontrada.
- Soporte de idioma inglés y tema claro/oscuro.
- Mejoras de accesibilidad y de rendimiento del tablero.

---

**Autor:** Geovany Guadalupe Gomez Rodas

**Repositorio:** [github.com/Dark-Itan/nordtafl-front](https://github.com/Dark-Itan/nordtafl-front.git)

Proyecto desarrollado en 2026.
