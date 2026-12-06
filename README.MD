# Lista de la Compra Accesible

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

### Registro Completo de Consultas e Iteraciones con IA

El desarrollo del MVP se llevó a cabo mediante un proceso iterativo de implementación, resolución de dudas técnicas, corrección de advertencias y auditoría de requisitos:

#### Fase 1: Mejoras iniciales de flujo y accesibilidad (Iteraciones 1 a 3)
1. **Definición de hoja de ruta de mejoras:** Solicitud para implementar 8 mejoras funcionales y de interfaz manteniendo la arquitectura MVVM, Room y Jetpack Compose, priorizando la accesibilidad para personas mayores.
2. **Confirmación de cierre de compra:** Implementación de un diálogo de seguridad antes de finalizar una lista para evitar cierres accidentales y avisar de artículos pendientes.
3. **Flujo de navegación tras crear lista:** Modificación de la navegación para regresar al listado principal tras crear una lista en lugar de abrir su detalle.
4. **Controles rápidos de cantidad:** Incorporación de botones `-` y `+` en las filas de artículos durante la fase de preparación (con mínimo en `1`).

#### Fase 2: Edición en fase de preparación y gestión de estado en Compose (Iteraciones 4 y 5)
5. **Renombrado de listas:** *"Pasemos a la siguiente mejora"* — Implementación del diálogo para editar el nombre de la lista pulsando sobre el título o icono de lápiz en la cabecera.
6. **Edición de artículos ya añadidos:** *"Probado, funciona correctamente, pasamos a la siguiente mejora"* — Creación de `DialogoEditarArticulo` para modificar nombre, categoría, cantidad, precio y nota de un producto existente.
7. **Duda técnica sobre ciclo de vida de estado:** *"¿Por qué `remember` en lugar de `rememberSaveable` como en las otras variables?"* — Consulta sobre la serialización en `Bundle` de entidades de Room (`ArticuloEntity` vs. tipos primitivos).
8. **Ubicación en el árbol de Composables:** *"¿Dónde exactamente va esto?"* — Consulta sobre la colocación correcta del `AlertDialog` dentro de `PantallaDetalleListaScreen`.

#### Fase 3: Teclado numérico y retroalimentación con `Toast` (Iteraciones 6 a 8)
9. **Selector híbrido de cantidad:** *"Pasemos a la siguiente mejora"* — Combinación de botones `-`/`+` con `OutlinedTextField` numérico en `PantallaAnadirArticuloScreen`.
10. **Integración con lógica existente:** *"No entiendo esta parte. Y mi `onClick` tiene esto..."* — Adaptación de la conversión segura `cantidadTexto.toIntOrNull()` dentro del evento de guardado actual.
11. **Notificaciones `Toast` en acciones clave:** *"Probado, funciona correctamente, pasamos a la siguiente mejora"* — Incorporación de mensajes de confirmación al crear, renombrar, editar, eliminar y finalizar.
12. **Sintaxis de callbacks en Compose:** *"No entiendo bien cómo debería modificar mi `onClick` para añadir eso"* — Resolución del paso de lambdas `{ nuevoId -> ... }` en `PantallaCrearListaScreen`.
13. **Resolución de advertencias de Lint:** *"Me da error en `context.getString`"* (con captura de pantalla) — Refactorización para extraer cadenas mediante `stringResource(...)` en el ámbito `@Composable`.
14. **Estandarización del patrón anti-Lint:** *"Aplica este patrón a las otras clases donde se usa el `Toast`"* — Aplicación de `stringResource` en `PantallaDetalleListaScreen`.
15. **Adición continua de artículos:** *"Aplícalo a `PantallaAnadirArticuloScreen`"* — Limpieza automática del formulario tras guardar un producto junto con el `Toast` de confirmación.
16. **Exploración de posicionamiento de avisos:** *"¿Cómo podría controlar dónde aparecen los mensajes `Toast`?"* — Consulta sobre las limitaciones de `setGravity()` en Android 11+ y alternativas personalizadas en Compose.

#### Fase 4: Reutilización de historial y borrado seguro de listas (Iteraciones 9 y 10)
17. **Revisión de progreso:** *"Recuérdame de nuevo qué mejoras hemos implementado"* — Recapitulación de las 8 mejoras completadas antes de ampliar el alcance.
18. **Nuevas funcionalidades de gestión:** *"Lo siguiente es implementar estas 2 mejoras: crear una nueva lista a partir de una en el historial y descartar listas pendientes."*
19. **Ajuste al modelo de datos propio:** *"No tengo ningún parámetro con ese nombre"* — Adaptación de `reutilizarListaHistorial` a los campos reales de `ListaCompraEntity`.
20. **Validación de formato de fecha:** *"Lo he hecho así basándome en cómo está hecho en Crear Listas, ¿es correcto?"* — Verificación de la copia de listas y artículos con `SimpleDateFormat("dd MMMM, yyyy", ...)`.
21. **Persistencia de borrado en Room:** *"No tengo un método de borrar lista en mi `ListaCompraDao` / `ListaCompraRepository`"* — Implementación de `@Delete` y limpieza de artículos asociados por `listaId`.

#### Fase 5: Auditoría técnica y documentación de entrega
22. **Verificación de requisitos del MVP:** *"Vamos a pasar a la revisión de cara a la entrega..."* — Comprobación de cumplimiento de MVVM, Room con `Flow`, `ViewModelProvider.Factory`, navegación con `sealed class`, externalización en `strings.xml` y generación de documentación para `README.md`.
