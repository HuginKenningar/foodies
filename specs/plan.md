# Foodies: plan técnico

- **Estado:** APROBADO por Hugin el 2027-01-01
- **Versión:** v0.10
- **Fecha:** 2027-01-02
- **Cumple:** `spec.md` v0.9

Este documento dice **cómo** se cumple la spec. No añade requisitos: si al construir aparece una necesidad nueva, primero se cambia la spec. La lista de tareas se escribe después de aprobar los dos documentos.

## 1. Resumen

Aplicación Android nativa en Kotlin con Jetpack Compose y una base de datos SQLite en el móvil. Las reglas (calorías, objetivos, menús, despensa) viven en módulos de Kotlin puro que no conocen Android. Así se prueban en milisegundos y admiten pruebas de mutación.

## 2. Decisiones

| ID | Decisión | Por qué | Alternativas descartadas |
|---|---|---|---|
| `FOOD-D-01` | Kotlin y Jetpack Compose | Es la vía nativa de Android: arranque y desplazamiento rápidos, sin motor ni navegador intermedio | Flutter y React Native aportan iPhone, que no se pide, y añaden un motor propio. Una web instalable puede perder los datos locales si se limpia el navegador |
| `FOOD-D-02` | SQLite con Room 3 | Consultas comprobadas al compilar, migraciones probadas y avisos de cambios para refrescar la pantalla | SQLite a mano da más código; guardar archivos JSON va lento con un año de diario |
| `FOOD-D-03` | Cinco módulos con dependencias en una sola dirección | Separa reglas, datos y pantallas, y es fácil de seguir para quien llegue al repositorio | Un solo módulo mezcla capas; un módulo por pantalla es demasiado para este tamaño |
| `FOOD-D-04` | Creación de objetos a mano en un único `AppContainer` | Menos magia y compilación más rápida | Hilt y Koin no compensan con este tamaño |
| `FOOD-D-05` | Compartir la asistencia por el wifi de casa, de móvil a móvil | Elegido por Hugin: automático, sin coste y sin cuentas | Ver §8 |
| `FOOD-D-06` | Nutrición de USDA FoodData Central | Es de dominio público (CC0) y se puede redistribuir | BEDCA, la base española, exige autorización expresa para usos no personales |
| `FOOD-D-07` | Precios de referencia por kg, litro o unidad, sin fotos ni marcas | Parten de la copia de precios de Comida en familia y funcionan sin conexión | Consultar el supermercado usa una API no oficial y envía datos fuera del móvil |
| `FOOD-D-08` | Tarjetas translúcidas con degradado y borde, sin desenfoque en vivo | Da el aspecto de la referencia sin gastar fotogramas | El desenfoque real cuesta en gama media y no existe en Android 8 a 11 |
| `FOOD-D-09` | Distribución por GitHub Releases | Es el acceso desde la web que se pide | Google Play queda como opción posterior |

**Versiones de partida.** Kotlin 2.5.0, KSP 2.3.16, Compose BOM 2026.08.00 (Compose 1.12, pide Android Gradle Plugin 9.1.1 y compileSdk 37), Room 3.0.3, kotlinx.serialization 1.13.0, Robolectric 4.18.1, Kover 0.9.11 y Pitest 1.31.1. Android mínimo: 8.0 (API 26). Son las últimas que pude consultar; la primera tarea comprobará que funcionan juntas y las fijará en `gradle/libs.versions.toml`.

## 3. Arquitectura

```
app ──► presentation ──► domain ◄── data
 └────► designsystem
```

`app` también conoce `data`, solo para crear los objetos al arrancar.

| Módulo | Tipo | Contiene | No puede |
|---|---|---|---|
| `domain` | Kotlin puro | Modelos, cálculos, casos de uso e interfaces de repositorio | Usar Android, Room o Compose |
| `presentation` | Kotlin puro | Un `ViewModel` y un estado inmutable por pantalla | Usar Android o textos en español |
| `data` | Android | Room, catálogo inicial, copia de seguridad y sincronización por wifi | Contener reglas de negocio |
| `designsystem` | Android | Colores, letra, formas, iconos y componentes | Conocer el dominio |
| `app` | Android | Pantallas, navegación, textos y arranque | Calcular |

**Recorrido de un dato.** La pantalla envía una acción al `ViewModel`, este llama a un caso de uso, el repositorio guarda en Room y Room avisa del cambio. El estado nuevo llega a la pantalla por un `Flow`. Nadie refresca a mano.

```
foodies/
├── CLAUDE.md  README.md  LICENSE  NOTICE.md
├── specs/          spec.md  plan.md  tasks.md
├── gradle/         libs.versions.toml
├── build-logic/    configuración común y comprobación de reglas
├── domain/         profile/ goal/ diary/ exercise/ food/ menu/ pantry/ household/ backup/
├── presentation/   today/ diary/ menus/ home/ progress/ profile/ onboarding/
├── data/           database/ catalog/ backup/ sync/
├── designsystem/   theme/ component/ chart/ icon/
├── app/            las mismas carpetas que presentation, más navigation/
├── catalog/        foods/ menus/ exercises/ en JSON, y su validador
└── benchmark/      arranque y fluidez
```

Las carpetas van por función y no por tipo técnico: todo lo de un tema está junto.

## 4. Datos

| Tabla | Guarda |
|---|---|
| `profile` | Modo, sexo, nacimiento, altura, actividad, porcentaje de ejercicio y tema |
| `goal` | Tipo, peso y fecha deseados, calorías, macros y desde qué día vale |
| `weight_entry` | Fecha (única) y peso en gramos |
| `diary_entry` | Fecha, momento, origen, cantidad y **copia** de nombre, calorías y macros |
| `diary_day` | Fecha y si está completo |
| `exercise`, `exercise_entry` | Catálogo; y fecha, duración, MET, peso usado y calorías |
| `food` | Nutrición por 100 g o ml, precio, peso por pieza, origen, fuente y límites de FODMAP |
| `food_price` | Precio cambiado por la persona |
| `menu`, `menu_ingredient` | Plato, pasos, tiempo, momento, origen y cantidades por ración |
| `pantry_item` | Alimento, cantidad, lugar y caducidad |
| `supply` | Producto de droguería o perfumería, con su sección y si hay, queda poco o se ha acabado |
| `shopping_food`, `shopping_note` | Lo añadido a mano a la lista de la compra |
| `shopping_purchase` | Lo tachado, con lo necesario para deshacerlo |
| `shared_record` | Última versión conocida de cada cosa compartida: tipo, clave, contenido, contador y móvil |
| `member`, `attendance` | Familia con su costumbre semanal, y excepciones por día, con la versión de cada cambio |
| `family_group`, `sync_peer` | Identificador de la familia; y última sincronización con cada móvil |
| `planned_meal`, `pantry_deduction` | Platos por día y comida, con quién cambia de plato y los invitados de cada uno; y lo descontado, para poder deshacerlo |

- Los pesos y cantidades se guardan en enteros (gramos, miligramos, céntimos) para evitar errores de redondeo. Solo se redondea al mostrar.
- Las fechas son días locales, sin hora, para que un viaje no mueva el diario.
- Cada objetivo nuevo es una fila con su fecha de inicio, por lo que un día pasado se compara con el suyo (AC-13.1).
- Índices por fecha en el diario y por nombre normalizado en alimentos y menús.
- Los esquemas de Room se guardan en el repositorio y cada migración se prueba desde todas las versiones publicadas.

**Catálogo inicial.** Sale de los JSON de `catalog/`, versionados. En el primer arranque y tras una actualización se insertan o actualizan solo los elementos predefinidos, en una transacción. El validador comprueba en cada cambio cantidades, fuentes, recuentos y coherencia entre calorías y macros (AC-27.2, AC-30.1 a AC-30.4).

**Lista de la compra.** Lo que falta para la semana y los productos de casa que escasean no se guardan en la lista: se calculan cada vez, así que nunca se desactualizan. Solo se guarda lo añadido a mano y lo tachado. Tachar y destachar son una sola transacción con el cambio en la despensa.

**Varios platos por comida.** `planned_meal` conserva su clave de día y comida y su plato, que pasa a ser el primero. Los demás platos y los cambios hechos a mano van en dos columnas nuevas, vacías al actualizar, así que lo ya planificado no cambia. El reparto propuesto no se guarda: se calcula, y se ajusta solo si cambia quién come. «Cocinado» vale para toda la comida.

**Productos de casa.** Las propuestas salen de `catalog/supplies`, son nombres genéricos escritos para el proyecto y no se copian a la base hasta que se eligen.

**Límites de FODMAP.** Cada alimento apto lleva en `catalog/foods` el campo `fodmapLimits`, con los gramos por ración y grupo. Si está vacío, no tiene límite; si falta, el alimento no es apto o no hay dato. Los alimentos sin límite son los que la guía del Departamento de Veteranos de Estados Unidos da por libres, y las carnes y pescados sin elaborar. Los demás llevan un límite propio, igual o más bajo que la ración de la guía de los servicios de salud de Alberta. No se copian las tablas de la Universidad Monash, que son de pago. Los límites son por grupo porque cada uno se tolera por separado, y se suman porque varios ingredientes del mismo grupo se acumulan en una comida.

Las recetas de Comida en familia tienen el aceite sin cantidad y solo cubren la comida principal. Hay que completarlas: es la razón de que los menús nuevos prioricen desayunos, meriendas y cenas.

## 5. Cálculos

Todos están en `domain`, son funciones puras y reciben la fecha de hoy como dato.

| Cálculo | Fórmula |
|---|---|
| Gasto en reposo | `10 × kg + 6,25 × cm − 5 × edad`, más 5 en hombres o menos 161 en mujeres (Mifflin-St Jeor) |
| Gasto diario | Reposo × actividad: 1,30 sedentaria, 1,45 ligera, 1,60 activa, 1,80 muy activa. No incluye el ejercicio registrado |
| Plan con fecha | Simula día a día: el peso cambia en `(ingesta − gasto) ÷ 7.700` y el gasto se recalcula con el nuevo peso. Busca por bisección la ingesta que llega al peso deseado |
| Alternativa segura | La primera fecha que cumple todos los límites, y el peso alcanzable en la fecha pedida con la ingesta más baja permitida, o la más alta si se quiere ganar |
| Ejercicio | `(MET − 1) × kg × horas × porcentaje devuelto`. Se resta 1 porque el reposo ya cuenta en el gasto diario |
| Restante | `objetivo − consumido + devuelto` |
| Tendencia | Media móvil de 7 días con registro |
| Bajo en FODMAP | Para cada grupo, `suma de (cantidad ÷ límite del alimento)` no pasa de 1. Un alimento sin dato de límites descarta el menú |
| Para déficit | `kcal ≤ tope del momento`, `proteína × 4 ≥ 20 % de las kcal` y `fibra ≥ 1,5 g por 100 kcal` |
| Para superávit | `kcal ≥ mínimo del momento`, `proteína × 4 ≥ 15 % de las kcal` y `fibra ≥ 1 g por 100 kcal` |
| Reparto entre platos | Cada persona va al plato elegido a mano; si no hay, al de dieta más cercana a la suya entre los que puede comer; si no puede ninguno, al primero. Los invitados sin plato indicado van al primero |
| Raciones de un plato | Suma de los tamaños de quienes lo comen, más `invitados × su tamaño` |
| Gasto observado | `media tomada − media de ejercicio − pendiente del peso × 7.700`, con regresión lineal de 28 días |

El valor de 7.700 kcal por kg es una aproximación conocida. Por eso `FOOD-R-11` corrige el plan con los datos reales de cada persona. La precisión individual de estas ecuaciones es limitada y la aplicación lo dice.

## 6. Pantallas

Barra inferior con cinco destinos y un botón «Añadir» siempre a mano en «Hoy».

| Destino | Contenido | Requisitos |
|---|---|---|
| **Hoy** | Anillo de calorías, tres barras de macros, comidas del día, ejercicio y peso. Flechas para cambiar de día | R-12 a R-21, R-24 |
| **Menús** | Búsqueda, filtros, detalle con raciones, editor | R-30 a R-34, R-54, R-55, R-58 |
| **Casa** | Semana con quién come y qué se cocina, qué falta, lista de la compra, despensa de alimentos y de productos de casa, familia y unión de móviles | R-35 a R-42, R-52, R-53, R-56, R-57, R-59 a R-61 |
| **Progreso** | Gráfica de peso, medias y ajuste propuesto | R-03, R-11, R-22, R-23 |
| **Perfil** | Datos, objetivo, modo, tema, catálogos propios, copia y borrado | R-01, R-02, R-04 a R-10, R-25 a R-29, R-43 a R-46, R-48 |

En «Solo comidas» la barra muestra Menús, Casa y Perfil.

**Registro rápido.** «Añadir» abre un panel con los recientes y su última cantidad ya puesta. Camino habitual: Añadir, momento (propuesto según la hora), alimento, Guardar.

## 7. Aspecto

Estilo definido dentro del propio proyecto, sin importar ningún paquete.

| Elemento | Oscuro | Claro |
|---|---|---|
| Fondo | `#070D14` con tres halos: azul arriba a la derecha (28 %), azul grisáceo arriba a la izquierda (14 %) y ámbar abajo (12 %) | `#F0F5FB` con los mismos halos al 16, 15 y 20 % |
| Tarjeta | `#222D3A` al 62 %, borde claro al 10 % y brillo blanco en diagonal desde la esquina (8 %) | `#FFFFFF` al 62 %, borde oscuro al 10 % y el mismo brillo (55 %) |
| Botones principales y filtros elegidos | Degradado del color principal al secundario, con brillo blanco arriba (20 %) | Igual, con brillo al 12 % |
| Texto | `#F0F5FB`, secundario `#9AAABC` | `#121B25`, secundario `#404E5E` |
| Principal | `#59A2FC`, texto encima `#04070B` | `#0F64BF`, texto encima `#FFFFFF` |
| Secundario y acento | `#6EA9C7` y `#ECC06E` | `#2F6E8C` y `#845F00` |
| Éxito, aviso y error | `#40FD88`, `#FFD95D`, `#FF7C81` | `#006E33`, `#725B00`, `#B7002F` |

- Los halos y los brillos llegan hasta donde el texto sigue siendo legible. La prueba de contraste los incluye.
- Letra Plus Jakarta Sans (licencia OFL), incluida en la aplicación. Títulos y botones en 700, etiquetas pequeñas en 600 y texto en 400. Cada grosor es un archivo fijo, porque hay móviles que no aplican los grosores de una letra variable.
- Esquinas: 10 dp en botones, 16 dp en tarjetas y 8 dp en el resto.
- Iconos Material Symbols Rounded (licencia Apache 2.0), solo los que se usan.
- Una prueba recorre todas las parejas de texto y fondo y falla si alguna baja de 4,5:1.
- Las macros se distinguen por color, nombre y posición.

## 8. Quién come en casa

Los móviles se buscan y se hablan directamente por el wifi, sin pasar por internet.

1. **Unirse.** Crear la familia genera una clave aleatoria de 128 bits. Se enseña como QR y como código para escribir o pegar. La clave se guarda protegida por el almacén de claves de Android y no entra en la copia de seguridad.
2. **Encontrarse.** Con la aplicación abierta, cada móvil se anuncia en la red con el descubrimiento de servicios de Android (NSD). El anuncio lleva un identificador aleatorio, nunca nombres.
3. **Comprobarse y cifrar.** Los mensajes van cifrados y autenticados con AES-GCM, con claves derivadas de la clave familiar. Quien no la tiene no puede leerlos ni crearlos.
4. **Intercambiar.** Cada móvil envía lo que el otro no tiene. Cada cambio lleva un contador que crece; gana el mayor y, si empatan, decide el identificador del móvil. Así no importa que un reloj vaya mal y todos acaban igual.
5. **Parar.** Al cerrar la aplicación se deja de anunciar y de escuchar. No hay nada en segundo plano ni gasto de batería.

La mezcla de cambios y el formato de los mensajes viven en `domain/household`, con cobertura y mutación completas. `data/sync` solo mueve bytes.

**Despensa, compra y platos.** Las pantallas siguen leyendo sus tablas de siempre. Antes de cada intercambio, y al cambiar cualquiera de ellas, se comparan con `shared_record`: lo distinto recibe una versión nueva y lo que ya no está se anota como borrado. Lo que llega se guarda y se copia a su tabla, todo en la misma transacción.

- Las claves unen la fecha y un número aleatorio, para que dos móviles no usen la misma. Las que ya existían se cambian al actualizar. La de un producto de casa sale de su nombre, y así no se duplica.
- Los alimentos y menús propios se envían solo si algo compartido los usa, y nunca se borran en el otro móvil.
- El plato lleva lo descontado de la despensa, para poder deshacerlo desde cualquier móvil.
- Si dos móviles cambian el mismo artículo sin verse, queda el último cambio entero, no la suma.
- Lo compartido lleva su propia cuenta de versiones, al final de cada mensaje. Las versiones anteriores de la aplicación ignoran esa parte y la reciben completa al actualizarse.
- Un contenido que no se entiende se descarta.

**Permisos.** Android obliga a declarar el permiso de internet para cualquier conexión, también la del wifi de casa. Desde Android 17 se pide además el de red local, que se solicita al unirse a una familia. La cámara se pide solo al leer el QR o un código de barras. Quien no use esta función no verá ninguna pregunta.

**Descartado.** Enlace por WhatsApp (hay que acordarse de enviarlo), que solo lo marque quien cocina (sigue disponible a mano) y un servidor (coste y datos fuera del móvil).

## 8 bis. Códigos de barras

La cámara lee el código en el propio móvil con CameraX y ZXing, sin guardar ni enviar imágenes. Se amplía al doble, porque muchas cámaras no enfocan a menos de 10 cm, se analiza a 1920 × 1080, tal como llega y girada 90°, porque con el móvil en vertical las barras llegan tumbadas, y se vuelve a enfocar el centro cada dos segundos. Se comprueba el dígito de control antes de buscar.

1. Si el código ya está en `scanned_product`, se abre la ficha guardada, sin red.
2. Si no, `data/products` pide el producto a la API pública de Open Food Facts por HTTPS. Solo viajan el código y el nombre de la aplicación. La dirección IP la ve el servidor, como en cualquier conexión.
3. Se abre la ficha del producto con los datos de la etiqueta. No se pregunta qué alimento es.
4. La aplicación lo relaciona sola con un alimento del catálogo si empieza por la misma palabra, usa la misma unidad y sus proteínas, hidratos y grasas se diferencian en 30 g o menos en total. Gana el que comparte más palabras y, si empatan, el de macros más cercanas. Sin macros, hace falta que el nombre del alimento esté entero. Si no hay ninguno, es un alimento propio. Se puede cambiar en la ficha.
5. Las calorías cuadran si se diferencian de las que suman las macros en 25 kcal o en un 20 %, lo que sea mayor. Se prueban las kcal y después los kJ. Si nada cuadra, se avisa.
6. Lo que falta en la etiqueta, o no es posible, se pide en la misma ficha. No se guarda un cero que nadie ha escrito.
7. Si el producto no aparece o no hay conexión, se elige el alimento a mano.
8. Al guardar se recuerda el código con su alimento, su cantidad y sus datos. Si se corrigen más tarde desde la despensa, también cambian los del código.

Los datos de Open Food Facts no se incluyen en el repositorio. Se usan con licencia ODbL y se citan en la pantalla.

### Tabla nutricional del envase

`data/label` lee la foto en el móvil con dos modelos abiertos de PaddleOCR (Apache 2.0) y ONNX Runtime (MIT): uno encuentra los renglones y otro lee sus letras. Ocupan unos 10 MB, más el motor. `domain/label` busca en los renglones, ya enderezados, las filas de grasas, hidratos, proteínas y fibra, y la columna de 100 g. Hacen falta al menos tres datos para darla por leída.

- ML Kit se descarta porque envía estadísticas de uso a Google.
- ONNX Runtime se queda en la 1.23.2. Las versiones 1.30 a 1.32 para Android incluyen telemetría. `packageCheck` solo admite esta.
- El APK incluye solo móviles ARM (`arm64-v8a` y `armeabi-v7a`), con las bibliotecas comprimidas, para que ocupe menos.
- Las pruebas usan el motor y los modelos reales en el ordenador, con una tabla dibujada.

## 9. Pruebas

Ciclo de trabajo: prueba que falla, código mínimo, limpieza. Cada prueba de un criterio lleva su ID en el nombre y un control automático avisa si algún criterio de la spec se queda sin prueba.

| Nivel | Qué cubre | Herramienta | Exigencia |
|---|---|---|---|
| Unitarias | `domain` y `presentation` | JUnit y kotlin-test | 100 % de líneas y ramas |
| Unitarias | `data`, `designsystem` y `app` | Robolectric y Compose Test | 100 % de líneas |
| Mutación | `domain` y `presentation` | Pitest | 90 % o más; cada mutante vivo de `domain` se mata o se justifica en la pull request |
| Integración | Room real, casos de uso y `ViewModel` juntos | JUnit con SQLite | Todas las consultas, migraciones y copia de seguridad |
| De principio a fin | Recorridos `FOOD-S-01` a `FOOD-S-13` | Compose Test en emulador | Todos en verde antes de publicar |
| Manual | Sincronización en un wifi real | Dos móviles | AC-41.1, AC-41.7 y AC-52.2 antes de publicar |
| Rendimiento | AC-50.1 a AC-50.4 | Macrobenchmark en un móvil real | Cifras de la spec |
| Manual | AC-49.2, AC-49.3 y uso real | TalkBack y letra al 200 % | Una pasada por versión |

**Qué significa aquí el 100 %.** Se excluye solo el código que escriben las herramientas (Room, serialización, recursos). En las pantallas se exige el 100 % de líneas y no de ramas, porque Compose genera ramas internas que ninguna prueba puede alcanzar. Por eso las decisiones se toman en `presentation`, donde sí se exigen ambas.

**Por qué no un 100 % de mutación.** Algunos mutantes se comportan igual que el original y es imposible detectarlos. Pitest tampoco admite módulos Android directamente, y es otra razón para dejar las reglas en Kotlin puro.

## 10. Calidad y publicación

- **Reglas automáticas.** Una comprobación propia falla si hay comentarios, archivos de código de más de 200 líneas, textos en español fuera de los recursos o dependencias prohibidas entre módulos.
- **En cada pull request.** Reglas, compilación, pruebas unitarias, cobertura, integración y mutación de lo cambiado. Los recorridos en emulador y la mutación completa corren antes de publicar. GitHub Actions es gratuito en repositorios públicos.
- **Rapidez.** R8, Baseline Profile, listas con claves estables, consultas fuera del hilo principal y arranque sin esperar al catálogo completo.
- **Privacidad.** Una prueba falla si se usa la red fuera de `data/sync` y `data/products`, si `data/sync` acepta una dirección que no sea local o si `data/products` llama a algo que no sea Open Food Facts. Otra revisa que el manifiesto solo tenga los permisos previstos. La copia automática en la nube de Android queda desactivada; el paso de un móvil a otro, permitido.
- **Publicación.** Una etiqueta `vX.Y.Z` compila, firma y publica el APK con sus novedades y su SHA-256. La clave de firma la crea y guarda Hugin en los secretos del repositorio. Si se pierde, los usuarios no pueden actualizar.
- **Skills.** Tras aprobar este plan se usará `find-skills` para buscar las de Compose, Room, pruebas y accesibilidad. Se leerá cada una antes de instalarla.

## 11. Orden de construcción

Cada entrega termina en algo que se puede abrir y probar en el móvil.

| Entrega | Resultado | Recorridos |
|---|---|---|
| 1. Base | Proyecto, módulos, reglas, pruebas, estilo y navegación | Ninguno |
| 2. Diario | Alimentos, registro de comidas y «Hoy» | S-09 en parte |
| 3. Objetivo | Perfil, plan con fecha, límites, macros, peso y ejercicio | S-01, S-02, S-04 |
| 4. Menús | 69 menús completados, editor y filtros; después, los 138 nuevos los 43 bajos en FODMAP o para déficit y los 40 para superávit | S-03, S-09 |
| 5. Progreso | Gráfica, medias y ajuste del gasto | S-05 |
| 6. Casa | Familia, sincronización, semana, despensa y «Solo comidas» | S-06, S-07, S-08, S-11, S-12, S-13 |
| 7. Publicación | Copias, rendimiento, accesibilidad, README y primera versión | S-10 |

## 12. Riesgos

| Riesgo | Efecto | Respuesta |
|---|---|---|
| Google exigirá verificar a los desarrolladores. Ya ocurre en algunos países y la extensión mundial está anunciada para 2027 | Sin verificación, instalar el APK exigirá a los usuarios un proceso avanzado | Antes de la entrega 7, Hugin decide: cuenta completa (25 $ y verificar identidad), cuenta gratuita limitada a 50 dispositivos o no registrarse |
| Pitest puede generar mutantes sin sentido con Kotlin 2.5 | Ruido en los resultados | Prueba en la entrega 1, antes de fijar el 90 % |
| Los datos de USDA son de alimentos de Estados Unidos | Diferencias con productos españoles | Elegir equivalentes básicos, anotar la fuente y permitir corregirlos con la etiqueta |
| Completar 290 menús es mucho contenido | Errores de cantidades | Validador automático y revisión por tandas |
| Algunos routers aíslan los móviles entre sí, sobre todo en redes de invitados | No se encuentran | Explicarlo en pantalla y permitir marcar a mano |
| El emulador no reproduce bien el descubrimiento entre móviles | Un fallo real podría pasar las pruebas | Integración con dos instancias conectadas en la misma máquina y prueba manual con dos móviles |
| La base es local | Perder el móvil supone perder los datos | Copia exportable y recordatorio visible de la última copia en el perfil |
| El entorno de desarrollo en la nube no llega hoy a los servidores de Google para Android | No se puede compilar ahí | Permitir `dl.google.com` en el entorno antes de la entrega 1 |

## 13. Cobertura de la spec

| Requisitos | Módulos | Nivel de prueba principal |
|---|---|---|
| R-01 a R-03 | `domain/profile`, `presentation/onboarding`, `presentation/profile` | Unitario y S-01, S-08 |
| R-04 a R-11 | `domain/goal` | Unitario, mutación y S-01, S-04, S-05 |
| R-12, R-13 | `domain/diary`, `presentation/today` | Unitario y S-02, S-05 |
| R-14 a R-20 | `domain/diary`, `data/database` | Unitario, integración y S-02, S-03, S-09 |
| R-21 a R-23 | `domain/diary`, `designsystem/chart`, `presentation/progress` | Unitario y S-05 |
| R-24 a R-26 | `domain/exercise`, `catalog/exercises` | Unitario, mutación y S-02, S-09 |
| R-27 a R-29 | `domain/food`, `catalog/foods` | Validador, unitario y S-09 |
| R-30 a R-34, R-54, R-55, R-58 | `domain/menu`, `catalog/menus` | Validador, unitario y S-03, S-08 |
| R-35 a R-38 | `domain/pantry` | Unitario, integración y S-07 |
| R-56, R-57 | `domain/supply`, `domain/shopping`, `catalog/supplies` | Unitario, integración y S-11 |
| R-39 a R-42, R-52, R-59 a R-61 | `domain/household`, `data/sync`, `data/shared` | Unitario, integración y S-06, S-07, S-12, S-13 |
| R-43 a R-46 | `domain/backup`, `data/backup`, `data/database` | Integración y S-10 |
| R-47 a R-49 | `designsystem`, `app` | Unitario de interfaz y manual |
| R-50 | `benchmark` | Rendimiento en móvil real |
| R-51 | Publicación en GitHub | Comprobación de la versión publicada |

## 14. Fuentes

- [Versión de Compose de agosto de 2026](https://android-developers.googleblog.com/2026/08/jetpack-compose-august-2026-release.html) y [Room 3](https://developer.android.com/jetpack/androidx/releases/room3)
- [Plugin de Pitest para Gradle](https://github.com/szpak/gradle-pitest-plugin/blob/master/README.md)
- [USDA FoodData Central](https://fdc.nal.usda.gov/) y [condiciones de uso de BEDCA](https://www.bedca.net/bdpub/UsoBD.pdf)
- [Ecuaciones de gasto en reposo](https://www.ncbi.nlm.nih.gov/books/NBK278991/table/diet-treatment-obes.table12est/) y [precisión de las ecuaciones de gasto](https://pmc.ncbi.nlm.nih.gov/articles/PMC11231257)
- [Compendio de actividades físicas](https://pacompendium.com/), referencia para los MET; falta comprobar sus condiciones de uso antes de copiar valores
- [Permiso de red local de Android](https://developer.android.com/privacy-and-security/local-network-permission)
- [Verificación de desarrolladores de Android](https://developer.android.com/developer-verification/guides) y [tipos de cuenta](https://support.google.com/android-developer-console/answer/16561738)
- Dieta baja en FODMAP: [alimentos libres y grupos, Departamento de Veteranos](https://www.nutrition.va.gov/docs/UpdatedPatientEd/MyLowFODMAPdietPersonalizedPlanMar2023.pdf) y [raciones, Alberta Health Services](https://www.albertahealthservices.ca/assets/info/nutrition/if-nfs-low-fodmap-eating-form.pdf)
- [Declaraciones nutricionales de la UE](https://food.ec.europa.eu/food-safety/labelling-and-nutrition/nutrition-and-health-claims/nutrition-claims_en), para las proporciones de proteína y fibra

## 15. Cambios

| Versión | Fecha | Cambio |
|---|---|---|
| v0.1 | 2027-01-01 | Primera propuesta |
| v0.2 | 2027-01-01 | Asistencia por el wifi de casa en lugar de un enlace |
| v0.4 | 2027-01-02 | Límites de FODMAP por alimento y cálculo de las dos categorías de menús |
| v0.5 | 2027-01-02 | Lista de la compra y productos de casa |
| v0.6 | 2027-01-02 | Menús para superávit, reparto entre varios platos y proteína en polvo |
| v0.7 | 2027-01-02 | Despensa, compra y platos compartidos, tamaño de ración, datos de la etiqueta y enfoque |
| v0.8 | 2027-01-02 | El escáner prueba la imagen girada y con más resolución |
| v0.9 | 2027-01-02 | Ficha del producto escaneado, comprobación de las calorías y lectura de la tabla del envase (§8 bis). Degradados de la referencia visual (§7) |
| v0.10 | 2027-01-02 | Letra más gruesa, con un archivo por grosor (§7) |
