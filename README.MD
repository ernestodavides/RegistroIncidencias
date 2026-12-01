# Registro de incidencias

Reporta y da seguimiento a problemas de equipos, infraestructura o servicios.

## Herramientas:

* **IDE**: Android Studio (Hedgehog o superior)
* **Lenguaje principal**: Kotlin (v2.4.21)
* **Android Gradle Plugin (AGP)**: v9.3.3
* **Compile SDK**: API 37.1 (Android 15)
* **Min SDK**: API 24 (Android 7.0 - Nougat)
* **Target SDK**: API 37 (Android 15)
* **Java**: Version 11 (sourceCompatibility y targetCompatibility)
* **UI Framework**: Jetpack Compose (BOM 2026.11.01)
* `androidx.activity:activity-compose`
* `androidx.compose.ui:ui`
* `androidx.compose.ui:ui-tooling-preview`
* `androidx.compose.material3:material3`
* `androidx.navigation:navigation-compose` (v2.10.2)

* **Librerías adicionales**:
* `androidx.core:core-ktx`
* `androidx.lifecycle:lifecycle-runtime-ktx`
* `androidx.lifecycle:lifecycle-viewmodel-compose` (v2.11.1)
* `androidx.compose.material:material-icons-extended` (v1.7.8)
* `androidx.room:room-runtime`, `room-ktx`, `room-compiler` (v2.8.5)
* KSP (Kotlin Symbol Processing) v2.3.6

* **Pruebas (Testing)**: JUnit (v4.13.2), Espresso (v3.7.0), AndroidX JUnit (v1.3.0)
* **Control de versiones**: Git y GitHub

## Estado actual del proyecto

* [x] Configuración inicial del proyecto y estructura de carpetas.
* [x] Archivos de configuración (Gradle) actualizados con las dependencias necesarias.
* [x] Pantalla inicial con diseño de Mesa de Ayuda TI.
* [x] Campos de entrada interactivos para `título` y `descripción` con manejo de estados.
* [x] Botón interactivo "Crear reporte" con validación de campos vacíos.
* [x] Componente `Card` dinámico para la visualización del estado o mensaje del reporte generado.
* [x] Integración inicial de sensores del dispositivo (sensor acelerómetro) mediante el uso de SensorManager, SensorEventListener y DisposableEffect en Jetpack Compose, permitiendo capturar y mostrar dinámicamente los valores de los ejes X, Y y Z en tiempo real.
* [x] Interpretación Semántica: Conversión de lecturas numéricas brutas a estados claros y legibles para el usuario.
* [x] Manejo de Disponibilidad: Validación condicional para verificar si el sensor se encuentra disponible en el dispositivo físico o emulador, mostrando un mensaje claro en caso contrario.
* [x] Análisis del comportamiento de `remember` frente a `rememberSaveable`.
* [x] Implementación de `IncidenciaViewModel` para la gestión y persistencia del estado de pantalla en `título`, `descripción` y `prioridad`.
* [x] Implementación de persistencia local con Room (Entity, DAO y Database).
* [x] Creación de la capa de datos con el patrón Repositorio (`IncidenciaRepository`).
* [x] Guardado y recuperación de incidencias desde la base de datos local.
* [x] Visualización de la lista de incidencias guardadas mediante `LazyColumn`.
* [x] Implementación de CRUD completo (Crear, Leer, Actualizar, Eliminar).
* [x] Implementación de gestos de deslizamiento (SwipeToDismiss) para editar y eliminar incidencias.
* [x] Navegación a pantalla de detalle para ver la información completa de una incidencia.
* [x] Prueba de persistencia (los datos sobreviven al cierre y reapertura de la aplicación).

## Cómo abrir el proyecto en Android Studio

1. Asegúrate de tener instalado Android Studio y Git.
2. Clona el repositorio desde GitHub:
```bash
git clone https://github.com/ernestodavides/RegistroIncidencias.git

```



## Autor

* **Nombre**: David Ernesto Escobar Castillo
* **Carnet / ID**: 29-5612-2015
* **Curso**: Técnicas de Producción Industrial de Software I - Ciclo 02-2026
* **Universidad**: Universidad Tecnológica de El Salvador