# [Nombre de tu App] — Lista de la Compra Accesible

Producto Mínimo Viable (MVP) desarrollado en Android nativo con **Jetpack Compose**, arquitectura **MVVM** y persistencia local mediante **Room**, diseñado con foco en la usabilidad y accesibilidad para personas mayores (alto contraste, tipografía legible, controles híbridos y confirmaciones de seguridad).

---

## 1. Alcance implementado respecto a la UT1

Se ha implementado el flujo completo planificado en los mockups de la UT1, estructurado en tres estados de ciclo de vida de la lista (*Preparación*, *En compra* e *Historial de solo lectura*):

* **Gestión de listas:** Creación personalizada (nombre, icono y color), listado de compras pendientes, historial de compras finalizadas/incompletas, reutilización de listas desde el historial y descarte seguro de listas pendientes.
* **Preparación y edición de compra:** Adición continua de artículos con categorización, notas y precio opcional; selector híbrido de cantidades (botones `-`/`+` y teclado numérico); edición completa de artículos ya añadidos y renombrado de listas.
* **Modo compra y finalización:** Marcado interactivo de productos (`Checkbox`), cálculo en tiempo real, diálogo de confirmación antes de cerrar la compra y sistema de recordatorios de productos pendientes de compras anteriores.
* **Pendiente para futuras iteraciones (fuera del alcance MVP):** Entrada de artículos por dictado de voz y escaneo de códigos de barras mediante cámara.

---

## 2. Arquitectura y Stack Tecnológico

* **Lenguaje y UI:** Kotlin + Jetpack Compose (Material 3), con todos los textos externalizados en `res/values/strings.xml`.
* **Arquitectura:** MVVM estricta (`UI -> ViewModel -> Repository -> DAO -> Room`), instanciando los ViewModels mediante `ViewModelProvider.Factory` y exponiendo estados reactivos con `StateFlow`.
* **Persistencia:** Room (`@Entity` para listas y artículos, `@Dao` con operaciones CRUD completas y consultas reactivas mediante `Flow`).
* **Navegación:** Navigation Compose con rutas tipadas mediante `sealed class`, barra de navegación inferior (`BottomBar`) y paso de argumentos (`listaId`) entre pantallas.

---

## 3. Comparativa: Mockups UT1 vs. Aplicación Real

Las pruebas visuales se han realizado en dos dispositivos virtuales (AVD) con distintas resoluciones y factores de forma:
* **AVD 1:** [Pixel 8a — 1080x2400 px, API 37.2]
* **AVD 2:** [Pixel 9 Pro XL — 1344x2992 px, API 37]

| Pantalla | Mockup UT1 | App Real (Pixel 8a) | App Real (Pixel 9 Pro XL) |
| :--- | :---: | :---: | :---: |
| **Listado Principal** | ![Mockup Inicio](docs/mockup_inicio.png) | ![AVD1 Inicio](docs/avd1_inicio.png) | ![AVD2 Inicio](docs/avd2_inicio.png) |
| **Detalle / Modo Compra** | ![Mockup Detalle](docs/mockup_detalle.png) | ![AVD1 Detalle](docs/avd1_detalle.png) | ![AVD2 Detalle](docs/avd2_detalle.png) |
| **Añadir Artículo** | ![Mockup Anadir](docs/mockup_anadir.png) | ![AVD1 Anadir](docs/avd1_anadir.png) | ![AVD2 Anadir](docs/avd2_anadir.png) |
| **Historial** | ![Mockup Historial](docs/mockup_historial.png) | ![AVD1 Historial](docs/avd1_historial.png) | ![AVD2 Historial](docs/avd2_historial.png) |


---

## 4. Uso de IA

Durante el desarrollo de este MVP se ha utilizado **Gemini** como asistente de programación y revisión técnica bajo supervisión y validación continua:

* **Arquitectura y persistencia:** Apoyo en el diseño de las entidades relacionales de Room, consultas reactivas con `Flow`, limpieza de artículos asociados y configuración de `ViewModelProvider.Factory`.
* **Interfaz y accesibilidad en Compose:** Refinamiento de componentes accesibles para personas mayores (diálogos de confirmación para evitar acciones destructivas accidentales, selector numérico híbrido `-`/`+` con `OutlinedTextField` y retroalimentación inmediata mediante `Toast` respetando las reglas de Lint con `stringResource`).
* **Depuración y buenas prácticas:** Resolución de advertencias de estado en Compose (`remember` vs. `rememberSaveable` con entidades de Room) y auditoría final de requisitos técnicos.
