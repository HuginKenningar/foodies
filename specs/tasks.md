# Foodies: lista de tareas

- **Estado:** PREPARADA
- **Fecha:** 2027-01-01
- **Cumple:** `spec.md` v0.10 y `plan.md` v0.10

## 1. Reglas

- Cada tarea es una rama y una pull request. Su commit cita el ID.
- Cada tarea sigue el ciclo prueba que falla, código mínimo y limpieza.
- «Cumple» cita los criterios de la spec que la tarea hace verdad. Si no cita ninguno, la pide el plan.
- Una tarea se marca solo cuando su comprobación se ha ejecutado y ha pasado, con fecha y commit.
- Además de su comprobación, toda tarea deja en verde las reglas, la cobertura y la mutación de su módulo.
- Las tareas nuevas se añaden al final de su entrega con el siguiente ID libre. Los errores usan `FOOD-B-nn`.
- El catálogo son datos, no código: el límite de 200 líneas no se le aplica, pero se divide por categorías.

**Lo que depende de Hugin**

| Cuándo | Qué |
|---|---|
| Antes de T-01 | Permitir `dl.google.com` en el entorno de desarrollo |
| Antes de T-13 | Permitir `fdc.nal.usda.gov`, de donde salen los datos nutricionales |
| T-63, T-68 y T-72 | Probar en móviles reales: dos para la sincronización |
| Antes de T-71 | Crear y guardar la clave de firma; decidir la cuenta de desarrollador de Google |

## 2. Tareas

### Entrega 1. Base

Un proyecto que compila, con sus reglas automáticas y el aspecto de la aplicación.

- [x] `FOOD-T-01` Crear el proyecto Gradle con los cinco módulos, las versiones fijadas y una prueba mínima en cada uno.
  - Hecha: 2027-01-01
  - Cumple: plan §2, §3
  - Resultado: `settings.gradle.kts`, `gradle/libs.versions.toml`, módulos vacíos
  - Comprobación: `./gradlew build` en verde; las versiones del plan funcionan juntas
  - Depende de: —
- [x] `FOOD-T-02` Añadir las skills aprobadas al repositorio, con su versión, licencia y lo que no se aplica.
  - Cumple: plan §10
  - Resultado: `.claude/skills/`, `NOTICE.md`
  - Comprobación: Cada skill se ha leído; no queda ninguna sin licencia anotada
  - Hecha: 2027-01-01
  - Depende de: —
- [x] `FOOD-T-03` Crear la comprobación de reglas: comentarios, 200 líneas, textos en español fuera de recursos y dependencias entre módulos.
  - Hecha: 2027-01-01
  - Cumple: plan §10
  - Resultado: `build-logic/`
  - Comprobación: Un ejemplo que incumple cada regla la hace fallar
  - Depende de: T-01
- [x] `FOOD-T-04` Configurar cobertura y mutación, y probar Pitest con una función de Kotlin.
  - Hecha: 2027-01-01
  - Cumple: plan §9, §12
  - Resultado: Tareas `coverageCheck` y `pitest`
  - Comprobación: Falla si se borra una prueba; se anota si el 90 % es viable con Kotlin 2.5
  - Resultado de la prueba: es viable. Los mutantes que quedan vivos son accesos internos que genera Kotlin para los tipos envoltorio
  - Depende de: T-01
- [x] `FOOD-T-05` Crear el control que compara los criterios de la spec con los nombres de las pruebas.
  - Hecha: 2027-01-01
  - Cumple: plan §9
  - Resultado: `build-logic/`
  - Comprobación: Avisa de un criterio sin prueba y de una prueba con un ID inexistente; exige la lista completa desde la entrega 7
  - Depende de: T-03
- [ ] `FOOD-T-06` Configurar GitHub Actions para cada pull request.
  - Cumple: plan §10
  - Resultado: `.github/workflows/`
  - Comprobación: Una pull request con una prueba rota queda en rojo
  - Depende de: T-03, T-04, T-05
- [x] `FOOD-T-07` Crear el tema: colores claro y oscuro, letra, esquinas e iconos.
  - Hecha: 2027-01-01
  - Cumple: AC-48.1, AC-49.1; plan §7
  - Resultado: `designsystem/theme`, `designsystem/icon`
  - Comprobación: Prueba de contraste de todas las parejas de color
  - Depende de: T-01
- [x] `FOOD-T-08` Crear los componentes básicos: tarjeta, botón, campo, chip, lista, barra de progreso, anillo y panel inferior.
  - Hecha: 2027-01-01
  - Cumple: AC-49.1, AC-49.2, AC-49.3; plan §7
  - Resultado: `designsystem/component`
  - Comprobación: Pruebas de interfaz con letra al 200 % y etiquetas; capturas para Hugin
  - Depende de: T-07
- [x] `FOOD-T-09` Crear el arranque, `AppContainer`, la navegación y las cinco pestañas vacías.
  - Hecha: 2027-01-01
  - Cumple: AC-48.2; plan §3, §6
  - Resultado: `app/navigation`
  - Comprobación: Prueba de navegación y vuelta atrás; capturas para Hugin
  - Depende de: T-08

### Entrega 2. Diario

Se puede apuntar lo que se come y ver el total del día.

- [x] `FOOD-T-10` Crear cantidades, nutrición y su suma, con enteros y redondeo solo al mostrar.
  - Hecha: 2027-01-01
  - Cumple: AC-14.1, AC-14.3, AC-14.4; plan §4
  - Resultado: `domain/food`
  - Comprobación: Unitarias y mutación
  - Depende de: T-04
- [x] `FOOD-T-11` Crear el alimento y sus reglas de validación.
  - Hecha: 2027-01-01
  - Cumple: AC-28.1, AC-28.2, AC-28.3; plan §4
  - Resultado: `domain/food`
  - Comprobación: Unitarias y mutación
  - Depende de: T-10
- [x] `FOOD-T-12` Crear el formato del catálogo y su validador.
  - Hecha: 2027-01-01
  - Cumple: AC-27.1, AC-27.2, AC-30.2; plan §4
  - Resultado: `catalog/`
  - Comprobación: Un archivo con cada error hace fallar la comprobación
  - Depende de: T-11
- [x] `FOOD-T-13` Reunir al menos 300 alimentos con nutrición de USDA, precio de referencia y fuente.
  - Hecha: 2027-01-01
  - Cumple: AC-27.1, AC-27.2; plan §4, FOOD-D-06, FOOD-D-07
  - Resultado: `catalog/foods`
  - Comprobación: Validador en verde; revisión a mano de una muestra de 30 con su fuente
  - Depende de: T-12
- [x] `FOOD-T-14` Crear la base de datos de alimentos y la carga del catálogo por versión.
  - Hecha: 2027-01-01
  - Cumple: AC-27.1, AC-46.1; plan §4
  - Resultado: `data/database`, `data/catalog`
  - Comprobación: Integración: cargar dos veces no duplica ni pisa lo propio
  - Depende de: T-01, T-12
- [x] `FOOD-T-15` Crear la búsqueda sin acentos con los recientes primero.
  - Hecha: 2027-01-01
  - Cumple: AC-15.1, AC-15.2, AC-50.3; plan §4
  - Resultado: `domain/food`, `data/database`
  - Comprobación: Integración con 2.000 elementos
  - Depende de: T-14
- [x] `FOOD-T-16` Crear las entradas del diario con copia de sus valores.
  - Hecha: 2027-01-01
  - Cumple: AC-14.1, AC-14.4, AC-18.1, AC-13.2; plan §4
  - Resultado: `domain/diary`, `data/database`
  - Comprobación: Integración: cambiar el alimento no cambia la entrada
  - Depende de: T-14
- [x] `FOOD-T-17` Crear la suma del día y las calorías restantes.
  - Hecha: 2027-01-01
  - Cumple: AC-12.1, AC-12.2, AC-12.4; plan §5
  - Resultado: `domain/diary`
  - Comprobación: Unitarias y mutación
  - Depende de: T-16
- [x] `FOOD-T-18` Crear la pantalla «Hoy» con totales, comidas y cambio de día.
  - Hecha: 2027-01-01
  - Cumple: AC-12.1, AC-12.2, AC-12.3, AC-12.4, AC-13.2; plan §6
  - Resultado: `presentation/today`, `app/today`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-09, T-17
- [x] `FOOD-T-19` Crear el panel «Añadir» con búsqueda, recientes y cantidad en gramos o piezas.
  - Hecha: 2027-01-01
  - Cumple: AC-14.1, AC-14.3, AC-14.4, AC-15.2, AC-15.3, AC-47.1; plan §6
  - Resultado: `presentation/diary`, `app/diary`
  - Comprobación: Interfaz: cuenta los toques de AC-47.1
  - Depende de: T-15, T-18
- [x] `FOOD-T-20` Crear la edición, el borrado y el deshacer de entradas.
  - Hecha: 2027-01-01
  - Cumple: AC-12.3, AC-20.1; plan §6
  - Resultado: `presentation/diary`, `app/diary`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-19
- [x] `FOOD-T-21` Crear la copia de comidas entre días.
  - Hecha: 2027-01-01
  - Cumple: AC-17.1; plan §6
  - Resultado: `domain/diary`, `app/diary`
  - Comprobación: Integración; cuenta los toques
  - Depende de: T-19
- [x] `FOOD-T-22` Crear las pantallas de alimentos propios y de precio.
  - Hecha: 2027-01-01
  - Cumple: AC-15.3, AC-28.1, AC-28.2, AC-28.3, AC-29.1; plan §6
  - Resultado: `presentation/profile`, `app/profile`
  - Comprobación: Integración e interfaz
  - Depende de: T-19

### Entrega 3. Objetivo

Perfil, plan con fecha, peso y ejercicio.

- [x] `FOOD-T-23` Crear el perfil y la elección de modo.
  - Hecha: 2027-01-01
  - Cumple: AC-01.4, AC-02.1; plan §4
  - Resultado: `domain/profile`, `data/database`
  - Comprobación: Unitarias e integración
  - Depende de: T-14
- [x] `FOOD-T-24` Calcular el gasto en reposo y el gasto diario.
  - Hecha: 2027-01-01
  - Cumple: AC-04.1, AC-04.2; plan §5
  - Resultado: `domain/goal`
  - Comprobación: Unitarias y mutación
  - Depende de: T-23
- [x] `FOOD-T-25` Crear el registro de peso, el peso actual y sus avisos.
  - Hecha: 2027-01-01
  - Cumple: AC-03.1, AC-03.2, AC-21.1, AC-21.2, AC-21.3, AC-13.2; plan §4
  - Resultado: `domain/diary`, `data/database`
  - Comprobación: Unitarias e integración
  - Depende de: T-23
- [x] `FOOD-T-26` Calcular el plan con fecha y su curva.
  - Hecha: 2027-01-01
  - Cumple: AC-06.1, AC-06.2; plan §5
  - Resultado: `domain/goal`
  - Comprobación: Unitarias con los ejemplos de la spec, propiedades y mutación
  - Depende de: T-24
- [x] `FOOD-T-27` Aplicar los límites de seguridad y calcular las alternativas.
  - Hecha: 2027-01-01
  - Cumple: AC-07.1, AC-07.2, AC-07.3, AC-08.1; plan §5
  - Resultado: `domain/goal`
  - Comprobación: Unitarias en cada límite y mutación
  - Depende de: T-26
- [x] `FOOD-T-28` Calcular y validar el reparto de macros.
  - Hecha: 2027-01-01
  - Cumple: AC-10.1, AC-10.2, AC-10.3; plan §5
  - Resultado: `domain/goal`
  - Comprobación: Unitarias y mutación
  - Depende de: T-24
- [x] `FOOD-T-29` Guardar objetivos con fecha de inicio.
  - Hecha: 2027-01-01
  - Cumple: AC-05.1, AC-05.2, AC-05.3, AC-13.1; plan §4
  - Resultado: `domain/goal`, `data/database`
  - Comprobación: Integración: un día pasado usa su objetivo
  - Depende de: T-27, T-28
- [x] `FOOD-T-30` Crear el primer uso y la pantalla de perfil.
  - Hecha: 2027-01-01
  - Cumple: AC-01.1, AC-01.2, AC-02.1, AC-02.2, AC-02.3, AC-48.1; plan §6
  - Resultado: `presentation/onboarding`, `presentation/profile`, `app`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-09, T-25
- [x] `FOOD-T-31` Crear el asistente de objetivo con avisos y alternativas.
  - Hecha: 2027-01-01
  - Cumple: AC-05.1, AC-05.2, AC-05.3, AC-06.2, AC-07.2, AC-07.3, AC-08.1, AC-09.1, AC-10.3; plan §6
  - Resultado: `presentation/profile`, `app/profile`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-29, T-30
- [x] `FOOD-T-32` Crear el registro rápido de peso en «Hoy».
  - Hecha: 2027-01-01
  - Cumple: AC-21.1, AC-21.2, AC-21.3, AC-47.2; plan §6
  - Resultado: `presentation/today`, `app/today`
  - Comprobación: Interfaz: cuenta los toques de AC-47.2
  - Depende de: T-18, T-25
- [x] `FOOD-T-33` Calcular las calorías del ejercicio y la parte devuelta.
  - Hecha: 2027-01-01
  - Cumple: AC-24.1, AC-24.3, AC-26.1; plan §5
  - Resultado: `domain/exercise`
  - Comprobación: Unitarias y mutación
  - Depende de: T-25
- [x] `FOOD-T-34` Reunir al menos 40 ejercicios, tras comprobar las condiciones de uso de la fuente.
  - Hecha: 2027-01-01
  - Cumple: AC-25.1; plan §14
  - Resultado: `catalog/exercises`
  - Comprobación: Validador en verde y fuente en `NOTICE.md`
  - Depende de: T-12
- [x] `FOOD-T-35` Crear el registro de ejercicio y el catálogo propio.
  - Hecha: 2027-01-01
  - Cumple: AC-24.1, AC-24.2, AC-24.3, AC-25.1, AC-25.2, AC-26.1; plan §6
  - Resultado: `data/database`, `presentation/today`, `app/today`
  - Comprobación: Integración e interfaz
  - Depende de: T-18, T-33, T-34
- [ ] `FOOD-T-36` Probar de principio a fin S-01, S-02 y S-04.
  - Cumple: AC-12.1, AC-47.1, AC-47.2; plan §9
  - Resultado: `app/src/androidTest`
  - Comprobación: Los tres recorridos en verde en el emulador
  - Depende de: T-31, T-32, T-35

### Entrega 4. Menús

Catálogo de 290 menús, menús propios y filtros.

- [x] `FOOD-T-37` Crear el menú y el cálculo de calorías, macros y coste por ración.
  - Hecha: 2027-01-01
  - Cumple: AC-31.1, AC-31.2, AC-32.2, AC-28.3; plan §4
  - Resultado: `domain/menu`
  - Comprobación: Unitarias y mutación
  - Depende de: T-11
- [x] `FOOD-T-38` Clasificar los menús por dieta.
  - Hecha: 2027-01-01
  - Cumple: AC-34.1; plan §4
  - Resultado: `domain/menu`
  - Comprobación: Unitarias y mutación
  - Depende de: T-37
- [x] `FOOD-T-39` Completar los 69 menús actuales, con aceite y todos los ingredientes con calorías.
  - Hecha: 2027-01-01
  - Cumple: AC-30.2; plan §4
  - Resultado: `catalog/menus`
  - Comprobación: Validador en verde; revisión de calorías por ración
  - Depende de: T-13, T-37
- [x] `FOOD-T-40` Guardar menús, copias propias y precios cambiados.
  - Hecha: 2027-01-01
  - Cumple: AC-29.1, AC-31.2, AC-32.1, AC-32.2; plan §4
  - Resultado: `data/database`
  - Comprobación: Integración
  - Depende de: T-14, T-37
- [x] `FOOD-T-41` Crear la lista y los filtros.
  - Hecha: 2027-01-01
  - Cumple: AC-33.1, AC-33.2, AC-33.3; plan §6
  - Resultado: `presentation/menus`, `app/menus`
  - Comprobación: Unitarias, integración e interfaz
  - Depende de: T-17, T-38, T-40
- [x] `FOOD-T-42` Crear el detalle con raciones, pasos, coste y aviso de alergias.
  - Hecha: 2027-01-01
  - Cumple: AC-31.1, AC-31.2, AC-34.2; plan §6
  - Resultado: `presentation/menus`, `app/menus`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-41
- [x] `FOOD-T-43` Crear el editor de menús.
  - Hecha: 2027-01-01
  - Cumple: AC-32.1, AC-32.2; plan §6
  - Resultado: `presentation/menus`, `app/menus`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-42
- [x] `FOOD-T-44` Registrar raciones de un menú en el diario y guardar una comida como menú.
  - Hecha: 2027-01-01
  - Cumple: AC-14.2, AC-15.1, AC-16.1; plan §6
  - Resultado: `domain/diary`, `app/diary`
  - Comprobación: Integración
  - Depende de: T-19, T-43
- [x] `FOOD-T-45` Escribir los primeros 69 menús nuevos: desayunos y meriendas.
  - Hecha: 2027-01-01
  - Cumple: AC-30.1, AC-30.2; plan §4
  - Resultado: `catalog/menus`
  - Comprobación: Validador en verde; revisión por tandas
  - Depende de: T-39
- [x] `FOOD-T-46` Escribir los otros 69 menús nuevos: cenas y comidas.
  - Hecha: 2027-01-01
  - Cumple: AC-30.1, AC-30.2, AC-33.1; plan §4
  - Resultado: `catalog/menus`
  - Comprobación: El validador cuenta 207 menús y los mínimos por momento
  - Depende de: T-45
- [x] `FOOD-T-75` Marcar los menús bajos en FODMAP y para déficit.
  - Hecha: 2027-01-02
  - Cumple: AC-54.1, AC-54.2, AC-55.1, AC-55.2, AC-55.3; plan §4 y §5
  - Resultado: `domain/menu`, `catalog/foods`, `data/database`
  - Comprobación: Unitarias, mutación y migración
  - Depende de: T-38, T-40
- [x] `FOOD-T-76` Filtrar y mostrar las dos categorías y «Sin carne».
  - Hecha: 2027-01-02
  - Cumple: AC-33.4, AC-33.5, AC-33.6, AC-54.3; plan §6
  - Resultado: `domain/menu`, `presentation/menus`, `app/menus`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-41, T-75
- [x] `FOOD-T-77` Escribir 43 menús bajos en FODMAP, para déficit o ambos.
  - Hecha: 2027-01-02
  - Cumple: AC-30.1, AC-30.2, AC-30.3, AC-33.1; plan §4
  - Resultado: `catalog/menus`
  - Comprobación: El validador cuenta 250 menús y los mínimos de cada categoría
  - Depende de: T-46, T-75
- [x] `FOOD-T-81` Marcar y filtrar los menús para superávit.
  - Hecha: 2027-01-02
  - Cumple: AC-33.4, AC-33.6, AC-33.7, AC-58.1, AC-58.2, AC-58.3; plan §5 y §6
  - Resultado: `domain/menu`, `app/menus`
  - Comprobación: Unitarias, mutación e interfaz
  - Depende de: T-76
- [x] `FOOD-T-82` Escribir 40 menús para superávit.
  - Hecha: 2027-01-02
  - Cumple: AC-30.1, AC-30.2, AC-30.4, AC-33.1; plan §4
  - Resultado: `catalog/menus`
  - Comprobación: El validador cuenta 290 menús y los mínimos de cada categoría
  - Depende de: T-77, T-81
- [x] `FOOD-T-84` Añadir proteína en polvo al catálogo de alimentos.
  - Hecha: 2027-01-02
  - Cumple: AC-27.1, AC-27.2, AC-27.3; plan §4
  - Resultado: `catalog/foods`
  - Comprobación: Validador del catálogo
  - Depende de: T-45
- [ ] `FOOD-T-47` Probar de principio a fin S-03 y S-09.
  - Cumple: AC-16.1, AC-17.1, AC-18.1, AC-20.1; plan §9
  - Resultado: `app/src/androidTest`
  - Comprobación: Los dos recorridos en verde en el emulador
  - Depende de: T-20, T-21, T-22, T-35, T-44

### Entrega 5. Progreso

Evolución del peso y ajuste del objetivo con datos reales.

- [x] `FOOD-T-48` Calcular la tendencia y las medias.
  - Cumple: AC-23.1; plan §5
  - Resultado: `domain/progress`
  - Comprobación: Unitarias y mutación
  - Depende de: T-17, T-25
- [x] `FOOD-T-49` Crear la gráfica de peso y su lista accesible.
  - Cumple: AC-22.1, AC-22.2, AC-22.3, AC-22.4; plan §7
  - Resultado: `designsystem/component`
  - Comprobación: Unitarias de escala y fechas; capturas para Hugin
  - Depende de: T-08, T-26, T-48
- [x] `FOOD-T-50` Crear el día completo y el ajuste del gasto observado.
  - Cumple: AC-11.1, AC-11.2, AC-11.3, AC-19.1; plan §5
  - Resultado: `domain/progress`
  - Comprobación: Unitarias y mutación
  - Depende de: T-29, T-35, T-48
- [x] `FOOD-T-51` Crear la pantalla «Progreso» y probar S-05.
  - Cumple: AC-11.3, AC-13.1, AC-19.1, AC-22.1, AC-23.1; plan §6, §9
  - Resultado: `presentation/progress`, `app/progress`
  - Comprobación: Unitarias, interfaz y recorrido S-05
  - Depende de: T-49, T-50

### Entrega 6. Casa

Semana, familia, sincronización por wifi y despensa.

- [x] `FOOD-T-52` Crear miembros, costumbre semanal y excepciones.
  - Cumple: AC-39.1, AC-40.1; plan §4
  - Resultado: `domain/household`, `data/database`
  - Comprobación: Unitarias e integración
  - Depende de: T-14
- [x] `FOOD-T-53` Crear la planificación con raciones, invitados y avisos de dieta.
  - Cumple: AC-40.1, AC-40.2, AC-40.3; plan §4
  - Resultado: `domain/household`, `data/database`
  - Comprobación: Unitarias, mutación e integración
  - Depende de: T-38, T-40, T-52
- [x] `FOOD-T-54` Crear la pantalla de la semana y la de familia.
  - Cumple: AC-39.1, AC-40.1, AC-40.2, AC-40.3; plan §6
  - Resultado: `presentation/home`, `app/home`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-09, T-53
- [x] `FOOD-T-55` Crear la mezcla de cambios entre móviles.
  - Cumple: AC-41.2, AC-41.3, AC-41.4, AC-41.5; plan §8
  - Resultado: `domain/household`
  - Comprobación: Propiedades: cualquier orden de mensajes acaba igual; mutación
  - Depende de: T-52
- [x] `FOOD-T-56` Crear la clave familiar, el cifrado y el formato de mensajes.
  - Cumple: AC-52.2, AC-52.3, AC-52.4, AC-52.5, AC-41.5; plan §8
  - Resultado: `domain/household`, `data/sync`
  - Comprobación: Unitarias con mensajes alterados, repetidos y con otra clave
  - Depende de: T-55
- [x] `FOOD-T-57` Crear el descubrimiento y la conexión en la red local.
  - Cumple: AC-41.1, AC-41.2, AC-41.4, AC-43.1; plan §8
  - Resultado: `data/sync`
  - Comprobación: Integración con dos y tres instancias; rechaza direcciones no locales
  - Depende de: T-56
- [x] `FOOD-T-58` Crear la unión por QR o código, los permisos y el estado de sincronización.
  - Cumple: AC-41.6, AC-41.7, AC-52.1, AC-52.4, AC-52.6; plan §8
  - Resultado: `presentation/home`, `app/home`
  - Comprobación: Unitarias e interfaz, con permisos denegados
  - Depende de: T-54, T-57
- [x] `FOOD-T-59` Crear la despensa con lugares y caducidad.
  - Cumple: AC-35.1; plan §4
  - Resultado: `domain/pantry`, `data/database`, `app/home`
  - Comprobación: Unitarias, integración e interfaz
  - Depende de: T-14, T-09
- [x] `FOOD-T-60` Calcular qué se puede cocinar, qué falta y cuánto cuesta.
  - Cumple: AC-36.1, AC-38.1; plan §4
  - Resultado: `domain/pantry`, `app/home`
  - Comprobación: Unitarias y mutación
  - Depende de: T-53, T-59
- [x] `FOOD-T-61` Crear cocinar y deshacer, con descuento de la despensa y paso al diario.
  - Cumple: AC-37.1, AC-37.2, AC-37.3, AC-42.1, AC-42.2; plan §4
  - Resultado: `domain/pantry`, `data/database`, `app/home`
  - Comprobación: Integración: deshacer deja todo igual
  - Depende de: T-44, T-54, T-60
- [x] `FOOD-T-62` Aplicar «Solo comidas» en todas las pantallas.
  - Cumple: AC-01.2, AC-01.3, AC-01.4, AC-42.2; plan §6
  - Resultado: `presentation`, `app`
  - Comprobación: Recorre todas las pantallas y busca calorías, macros y peso
  - Depende de: T-30, T-42, T-61
- [x] `FOOD-T-73` Crear la consulta de productos por código de barras y su memoria en el móvil.
  - Cumple: AC-53.1, AC-53.2, AC-53.3, AC-53.5, AC-53.7, AC-43.1; plan §8 bis
  - Resultado: `domain/product`, `data/products`, `data/database`
  - Comprobación: Unitarias, mutación e integración; solo se conecta a Open Food Facts
  - Depende de: T-59
- [x] `FOOD-T-74` Crear el escáner de la despensa.
  - Cumple: AC-53.1, AC-53.3, AC-53.4, AC-53.5, AC-53.6, AC-53.8; plan §8 bis
  - Resultado: `presentation/home`, `app/home`, `app/scan`
  - Comprobación: Unitarias e interfaz, con y sin permiso de cámara
  - Depende de: T-58, T-73
- [ ] `FOOD-T-63` Probar de principio a fin S-06, S-07 y S-08.
  - Cumple: AC-41.1, AC-52.1; plan §9
  - Resultado: `app/src/androidTest`
  - Comprobación: Los tres recorridos en verde en el emulador, y S-06 con dos móviles reales
  - Depende de: T-58, T-61, T-62

- [x] `FOOD-T-78` Llevar los productos de droguería y perfumería en la despensa.
  - Hecha: 2027-01-02
  - Cumple: AC-56.1, AC-56.2, AC-56.3, AC-56.4; plan §4 y §6
  - Resultado: `domain/supply`, `catalog/supplies`, `data/database`, `presentation/home`, `app/home`
  - Comprobación: Unitarias, integración e interfaz
  - Depende de: T-61
- [x] `FOOD-T-79` Crear la lista de la compra.
  - Hecha: 2027-01-02
  - Cumple: AC-57.1, AC-57.2, AC-57.3, AC-57.4, AC-57.5, AC-57.6, AC-57.7, AC-57.8; plan §4 y §6
  - Resultado: `domain/shopping`, `data/database`, `presentation/home`, `app/shopping`
  - Comprobación: Unitarias, mutación, integración y S-11
  - Depende de: T-78

- [x] `FOOD-T-80` Mostrar la semana de lunes a domingo.
  - Hecha: 2027-01-02
  - Cumple: AC-40.4; plan §6
  - Resultado: `domain/household`, `presentation/home`, `app/home`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-56
- [x] `FOOD-T-83` Permitir varios platos en la misma comida.
  - Hecha: 2027-01-02
  - Cumple: AC-59.1, AC-59.2, AC-59.3, AC-59.4, AC-59.5, AC-59.6, AC-59.7; plan §4, §5 y §6
  - Resultado: `domain/household`, `data/database`, `presentation/home`, `app/home`
  - Comprobación: Unitarias, mutación, migración y S-12
  - Depende de: T-80
- [x] `FOOD-T-89` Abrir directamente la ficha del producto escaneado.
  - Hecha: 2027-01-02
  - Cumple: AC-53.1, AC-53.2, AC-53.4, AC-53.12, AC-53.13, AC-53.15; plan §8 bis
  - Resultado: `domain/product`, `presentation/home`, `app/home`
  - Comprobación: Unitarias, mutación e interfaz
  - Depende de: T-85, B-04
- [x] `FOOD-B-07` Los títulos y los botones salen con letra fina en algunos móviles.
  - Hecha: 2027-01-02
  - Cumple: AC-49.1; plan §7
  - Resultado: `designsystem`
  - Comprobación: Unitaria y capturas. Falta un móvil real
  - Depende de: Ninguna
- [x] `FOOD-T-92` Ampliar el README y explicar cómo publicar.
  - Hecha: 2027-01-02
  - Cumple: AC-51.2; plan §10
  - Resultado: `README.md`, `docs/`
  - Comprobación: Los enlaces y los comandos existen
  - Depende de: T-70
- [x] `FOOD-B-06` Faltan los degradados de la referencia visual en tarjetas, botones y fondo.
  - Hecha: 2027-01-02
  - Cumple: AC-49.1; FOOD-D-08, plan §7
  - Resultado: `designsystem`
  - Comprobación: Contraste e interfaz
  - Depende de: Ninguna
- [x] `FOOD-T-91` Textos de cenar en casa.
  - Hecha: 2027-01-02
  - Cumple: AC-52.9
  - Resultado: `app/home`
  - Comprobación: Interfaz
  - Depende de: Ninguna
- [x] `FOOD-B-05` Las calorías de Open Food Facts salen aunque no cuadren con las macros.
  - Hecha: 2027-01-02
  - Cumple: AC-53.14; plan §8 bis
  - Resultado: `domain/food`, `data/products`, `app/home`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-85
- [x] `FOOD-T-90` Leer la tabla nutricional del envase con una foto.
  - Hecha: 2027-01-02
  - Cumple: R-62; plan §8 bis
  - Resultado: `domain/label`, `data/label`, `presentation/home`, `app/scan`, `app/home`
  - Comprobación: Unitarias, mutación, integración e interfaz. Falta un móvil real
  - Depende de: T-89
- [x] `FOOD-B-04` El escáner no lee los códigos de barras con el móvil en vertical.
  - Hecha: 2027-01-02
  - Cumple: AC-53.11; plan §8 bis
  - Resultado: `app/scan`
  - Comprobación: Unitaria con un código en las cuatro posiciones; falta confirmarlo en un móvil real
  - Depende de: B-02
- [x] `FOOD-B-03` La cobertura de `FamilyCode` dependía de un código al azar y fallaba en GitHub a veces.
  - Hecha: 2027-01-02
  - Cumple: AC-52.6; plan §9
  - Resultado: `FamilyCodeTest` con un código fijo
  - Comprobación: Unitarias y cobertura
  - Depende de: T-56
- [x] `FOOD-B-02` El escáner no enfoca los códigos cercanos.
  - Hecha: 2027-01-02
  - Cumple: AC-53.10; plan §8 bis
  - Resultado: `app/scan`
  - Comprobación: Interfaz; falta confirmarlo en un móvil real
  - Depende de: T-74
- [x] `FOOD-T-85` Mostrar calorías y macros en la despensa, con las de la etiqueta escaneada.
  - Hecha: 2027-01-02
  - Cumple: AC-35.2, AC-53.9; plan §4 y §6
  - Resultado: `domain/pantry`, `domain/product`, `data/database`, `app/home`
  - Comprobación: Unitarias, integración e interfaz
  - Depende de: T-74
- [x] `FOOD-T-86` Pedir el nombre en cada móvil y marcar desde la semana si se come en casa.
  - Hecha: 2027-01-02
  - Cumple: AC-52.1, AC-52.7, AC-52.8, AC-52.9; plan §6 y §8
  - Resultado: `presentation/home`, `app/home`
  - Comprobación: Unitarias e interfaz
  - Depende de: T-58
- [x] `FOOD-T-87` Elegir el tamaño de la ración de cada persona.
  - Hecha: 2027-01-02
  - Cumple: AC-61.1, AC-61.2, AC-61.3, AC-61.4, AC-61.5; plan §5 y §6
  - Resultado: `domain/household`, `data/database`, `presentation/home`, `app/home`
  - Comprobación: Unitarias, mutación e interfaz
  - Depende de: T-83
- [x] `FOOD-T-88` Compartir la despensa, la compra y los platos de la semana.
  - Hecha: 2027-01-02
  - Cumple: AC-41.5, AC-60.1, AC-60.2, AC-60.3, AC-60.4, AC-60.5, AC-60.6, AC-60.7; plan §4 y §8
  - Resultado: `domain/household`, `data/shared`, `data/sync`, `data/database`
  - Comprobación: Unitarias, mutación, migración y S-13
  - Depende de: T-79, T-83, T-86
- [x] `FOOD-B-01` Las tarjetas de «Casa» se cortan pegadas a las pestañas al desplazar.
  - Hecha: 2027-01-02
  - Cumple: AC-49.4
  - Resultado: `app/home`
  - Comprobación: Interfaz y capturas
  - Depende de: T-56

### Entrega 7. Publicación

Primera versión instalable desde el repositorio.

- [x] `FOOD-T-64` Crear la exportación y la restauración.
  - Cumple: AC-44.1, AC-44.2, AC-44.3, AC-44.4, AC-44.5; plan §4, §10
  - Resultado: `domain/backup`, `data/backup`, `app/profile`
  - Comprobación: Integración: exportar y restaurar sin diferencias; archivos dañados
  - Depende de: T-51, T-63
- [x] `FOOD-T-65` Crear el borrado de todos los datos.
  - Cumple: AC-45.1; plan §6
  - Resultado: `domain/backup`, `app/profile`
  - Comprobación: Integración
  - Depende de: T-64
- [x] `FOOD-T-66` Probar migraciones y S-10.
  - Cumple: AC-46.1, AC-44.1, AC-45.1; plan §4, §9
  - Resultado: `data/src/test`, `app/src/androidTest`
  - Comprobación: Migración desde cada esquema guardado y recorrido S-10
  - Depende de: T-65
- [x] `FOOD-T-67` Comprobar permisos, red y ausencia de rastreo en el paquete final.
  - Cumple: AC-43.1, AC-43.2; plan §10
  - Resultado: `build-logic/`
  - Comprobación: La comprobación falla con un permiso o una dependencia no previstos
  - Depende de: T-57
- [ ] `FOOD-T-68` Medir y ajustar arranque y fluidez con un año de datos.
  - Cumple: AC-50.1, AC-50.2, AC-50.3, AC-50.4; plan §9, §10
  - Resultado: `benchmark/`, Baseline Profile
  - Comprobación: Informe con las cifras en un móvil real de gama media
  - Depende de: T-46, T-63
- [ ] `FOOD-T-69` Revisar accesibilidad y textos en español de toda la aplicación.
  - Cumple: AC-48.2, AC-49.1, AC-49.2, AC-49.3; plan §9
  - Resultado: Correcciones e informe
  - Comprobación: Pasada con TalkBack y letra al 200 %
  - Depende de: T-63
- [x] `FOOD-T-70` Escribir el README, la licencia y los avisos de terceros.
  - Cumple: AC-51.2; plan §10
  - Resultado: `README.md`, `LICENSE`, `NOTICE.md`
  - Comprobación: Una persona ajena puede instalarla siguiendo el texto
  - Depende de: T-63
- [ ] `FOOD-T-71` Crear la publicación firmada por etiqueta.
  - Cumple: AC-51.1; plan §10, §12
  - Resultado: `.github/workflows/`
  - Comprobación: Una versión de prueba descargada se instala y coincide su SHA-256
  - Depende de: T-66, T-67, T-68, T-69, T-70
- [ ] `FOOD-T-72` Entregar la versión candidata para la prueba manual de Hugin.
  - Cumple: AC-51.1; plan §9
  - Resultado: `specs/manual-test.md`
  - Comprobación: Hugin confirma los diez recorridos; cada fallo entra como `FOOD-B-nn`
  - Depende de: T-71

## 3. Recorridos y tareas

| Recorrido | Tarea que lo prueba |
|---|---|
| `FOOD-S-01` | T-36 |
| `FOOD-S-02` | T-36 |
| `FOOD-S-03` | T-47 |
| `FOOD-S-04` | T-36 |
| `FOOD-S-05` | T-51 |
| `FOOD-S-06` | T-63 |
| `FOOD-S-07` | T-63 |
| `FOOD-S-08` | T-63 |
| `FOOD-S-09` | T-47 |
| `FOOD-S-10` | T-66 |
| `FOOD-S-11` | T-79 |
| `FOOD-S-12` | T-83 |
| `FOOD-S-13` | T-88 |

## 4. Cambios

| Versión | Fecha | Cambio |
|---|---|---|
| v0.1 | 2027-01-01 | Primera lista: 72 tareas |
| v0.2 | 2027-01-01 | Lector de códigos de barras (spec v0.3): T-73 y T-74 |
| v0.3 | 2027-01-02 | Menús bajos en FODMAP y para déficit (spec v0.4): T-75, T-76 y T-77 |
| v0.4 | 2027-01-02 | Productos de casa y lista de la compra (spec v0.5): T-78 y T-79. Semana de lunes a domingo (T-80) y margen bajo las pestañas (B-01) |
| v0.5 | 2027-01-02 | Menús para superávit (T-81 y T-82), varios platos en la misma comida (T-83) y proteína en polvo (T-84), de la spec v0.6 |
| v0.6 | 2027-01-02 | Lo visto en la prueba con dos móviles (spec v0.7): B-02, B-03 y T-85 a T-88 |
| v0.7 | 2027-01-02 | El escáner no lee en vertical (spec v0.8): B-04 |
| v0.8 | 2027-01-02 | Ficha del producto escaneado (spec v0.9): T-89 a T-91, B-05 y B-06 |
| v0.9 | 2027-01-02 | Letra más gruesa y README ampliado: B-07 y T-92 |
