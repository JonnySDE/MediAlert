# MediAlert

App Android para que los pacientes no olviden sus medicamentos y su médico pueda dar seguimiento a cada toma.

El médico envía una receta firmada con huella. El paciente la inicia y el celular le avisa con alarma, vibración y linterna a la hora de cada toma. Cada respuesta (Tomar, Posponer u Omitir) le llega al médico, y si el paciente pierde varias tomas seguidas, el médico recibe una alerta.

**API (backend):** [manu-09-web/MediAlert-API](https://github.com/manu-09-web/MediAlert-API)

---

## Funciones

### Paciente
- **Hoy:** la próxima toma con los botones Tomar, Posponer 15 min y Omitir, y la línea de tiempo del día.
- **Mis recetas:** las recetas nuevas del médico y los tratamientos en curso con su progreso.
- **Iniciar tratamiento:** se elige la hora de la primera toma y se programan todas las alarmas.
- **Alarma en pantalla completa:** aparece sobre la pantalla de bloqueo, vibra y hace parpadear la linterna.
- **Historial:** porcentaje de cumplimiento, tratamientos terminados o cancelados y el registro de tomas por día.
- **Mis médicos:** vincularse con un médico escaneando su código QR o escribiendo su código, y contactarlo.
- **Mi perfil:** activar o desactivar la vibración y la linterna, y cerrar sesión.
- **Sin internet:** las tomas se guardan en el celular y las respuestas se envían al volver la red.

### Médico
- **Mis pacientes:** lista de pacientes vinculados, con su cumplimiento y las tomas perdidas seguidas.
- **Vincular paciente:** genera un código QR de un solo uso.
- **Crear receta:** se firma con huella o con el PIN del celular.
- **Detalle del paciente y de cada receta:** tomas tomadas, omitidas y perdidas; se puede cancelar una receta.
- **Alertas:** aviso cuando un paciente pierde varias tomas seguidas.
- **Perfil:** qué avisos recibir y cerrar sesión.

---

## Tecnologías

| | |
|---|---|
| Lenguaje | Kotlin |
| Interfaz | Jetpack Compose (Material 3) |
| Arquitectura | MVVM + Clean Architecture |
| Inyección de dependencias | Hilt |
| Red | Retrofit, OkHttp, Kotlinx Serialization |
| Base de datos local | Room |
| Preferencias y sesión | DataStore |
| Tareas en segundo plano | WorkManager y AlarmManager |
| Notificaciones push | Firebase Cloud Messaging |
| Cámara y QR | CameraX y ZXing |
| Huella | Biometric |

**Hardware que usa:** cámara (escanear el QR), linterna y vibración (alarma), lector de huella (firmar recetas) y alarmas exactas del sistema.

Android 7.0 (API 24) o superior.

---

## Arquitectura

Cada función vive en su carpeta dentro de `features/`, separada en tres capas:

```
features/<función>/
├── data/          → de dónde salen los datos: la API (Retrofit) y el celular (Room, DataStore)
├── domain/        → las reglas: entidades, casos de uso e interfaces de los repositorios
├── presentation/  → lo que se ve: pantallas en Compose y sus ViewModels
└── di/            → módulos de Hilt que conectan las interfaces con su implementación
```

| Carpeta | Qué contiene |
|---|---|
| `features/auth` | Inicio de sesión, registro y cierre de sesión |
| `features/treatment` | Recetas, tomas, Hoy, Historial y sincronización con la API |
| `features/reminder` | Alarmas de cada toma y la pantalla de recordatorio |
| `features/mydoctors` | Vincular, ver y contactar médicos (paciente) |
| `features/doctor` | Todo el módulo del médico |
| `features/notifications` | Notificaciones push y registro del celular |
| `features/permissions` | Permisos del celular, vibración y linterna |
| `features/profile` | Mi perfil del paciente |
| `core/` | Lo que comparten todas: red, sesión, navegación, hardware y utilidades |

---

## Cómo correrla

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Espera a que termine de sincronizar Gradle.
3. Conecta un celular con depuración USB o abre un emulador.
4. Dale al botón ▶ **Run**.

La app ya apunta a la API desplegada (`API_BASE_URL` en `app/build.gradle.kts`). Para usar una API local, cambia esa URL. Las instrucciones para levantarla están en el [repositorio de la API](https://github.com/manu-09-web/MediAlert-API).

### Permisos recomendados

Para que la alarma suene a tiempo y se abra en pantalla completa:

- Permitir **notificaciones** y **alarmas y recordatorios**.
- Quitar la **optimización de batería** para MediAlert.
- En celulares **Xiaomi**: en *Ajustes → Aplicaciones → MediAlert → Otros permisos*, activar **Mostrar en pantalla de bloqueo** y **Mostrar ventanas emergentes al ejecutarse en segundo plano**.

La app tiene una pantalla de **Permisos del celular** (en Mi perfil) que lleva a cada ajuste.

---

## Pruebas

Pruebas unitarias de los casos de uso, ViewModels y formateadores:

```bash
./gradlew testDebugUnitTest
```

---

## Equipo

- **Manuel** ([manu-09-web](https://github.com/manu-09-web))
- **Jonathan** ([JonnySDE](https://github.com/JonnySDE))
