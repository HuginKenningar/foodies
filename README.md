# Foodies

Aplicación Android para llevar tu dieta y organizar las comidas de la familia. Es gratuita y de código abierto, sin anuncios, sin cuentas y sin servidor.

| Hoy | Menús | Progreso |
|---|---|---|
| ![Calorías, macros y comidas del día](docs/capturas/hoy.png) | ![Lista de menús con su tiempo, tipo y calorías](docs/capturas/menus.png) | ![Gráfica de peso con la tendencia y lo previsto](docs/capturas/progreso.png) |

| Casa | Despensa | Producto escaneado |
|---|---|---|
| ![Quién come y quién cena cada día](docs/capturas/casa.png) | ![Lo que hay en casa y cuándo caduca](docs/capturas/despensa.png) | ![Calorías y macros de un producto](docs/capturas/producto.png) |

Los datos de las capturas son inventados.

[Objetivos](#objetivos) · [Instalación](#instalación) · [Cómo se usa](#cómo-se-usa) · [Tus datos](#tus-datos) · [Cómo está construida](#cómo-está-construida) · [Trabajar con SDD](#trabajar-con-sdd) · [Créditos](#créditos)

## Objetivos

Foodies une dos cosas que suelen ir separadas: decidir qué se come en casa y llevar la cuenta de lo que come cada uno.

- **Apuntar poco.** Los menús ya llevan cantidades, calorías y macros: registrar una comida de casa cuesta un par de toques.
- **Un plan prudente.** Calcula las calorías para perder, mantener o ganar peso, y avisa si la fecha que quieres no es segura.
- **Una casa organizada.** Quién come, qué se cocina, qué hay en la despensa y qué falta por comprar.
- **Tus datos son tuyos.** Se guardan en tu móvil. No hay cuentas ni servidor.
- **Para todo el mundo.** Cualquiera puede instalarla, leer su código y cambiarla.

> Foodies no es un producto sanitario. Sus cálculos son estimaciones y no sustituyen a un profesional. La clasificación de los menús no sirve para alergias.

## Instalación

Necesitas un móvil con Android 8 o posterior. No hay versión para iPhone.

1. Abre [la última versión](https://github.com/HuginKenningar/foodies/releases/latest) desde el móvil.
2. Descarga el archivo que termina en `.apk`.
3. Ábrelo. Android te pedirá permiso para instalar aplicaciones desde tu navegador: acéptalo.
4. Pulsa «Instalar».

Para actualizar, repite los pasos. Tus datos se conservan.

Si quieres comprobar la descarga, compara su suma SHA-256 con la del archivo `.sha256` que la acompaña:

```
sha256sum foodies-v0.1.0.apk
```

## Cómo se usa

**La primera vez.** Elige «Dieta y comidas», o «Solo comidas» si no quieres contar calorías ni dar tu peso. Con la dieta, rellena tu perfil y crea tu objetivo.

| Pestaña | Para qué |
|---|---|
| **Hoy** | Apuntar comidas, peso y ejercicio, y ver las calorías y macros que te quedan. Marca «Día completo» al terminar |
| **Menús** | Elegir entre 290 platos con ingredientes, pasos y coste aproximado, o crear los tuyos. Hay filtros: vegetariano, bajo en FODMAP, para déficit, para superávit… |
| **Casa** | Organizar la semana, la compra, la despensa y la familia. «Cocinar» enseña lo que puedes hacer con lo que tienes |
| **Progreso** | Ver la gráfica de peso y las medias. Con suficientes datos, propone ajustar tus calorías a tu gasto real |
| **Perfil** | Cambiar tus datos, el objetivo y los precios, y guardar o restaurar una copia |

**Escanear un producto.** En «Casa», «Despensa», pulsa «Escanear un producto» y apunta al código de barras. Sale su ficha con calorías y macros. Si falta algo o no cuadra, pulsa «Leer la tabla del envase» y haz una foto a la tabla nutricional, o corrige los datos a mano.

**Planificar la semana.** En «Casa», «Semana», toca una comida para elegir uno o varios platos, decir quién come y ajustar la ración de cada persona. Lo que falte en la despensa aparece en «Compra».

**Compartir con la familia.** Todos los móviles tienen que estar en el mismo wifi y llevar la misma versión.

1. En el primero: «Casa», «Familia», «Compartir con otros móviles», «Crear familia».
2. En los demás: «Unirme a una familia», y lee el código QR del primero.

## Tus datos

Todo se guarda solo en tu móvil: perfil, pesos, diario, menús propios, despensa y familia.

| Cuándo sale algo del móvil | Qué sale | A dónde |
|---|---|---|
| Compartes la familia | Nombres, dietas, quién come en casa, despensa, lista de la compra y platos con su tamaño de ración, cifrados. Nunca peso, diario ni objetivo | A los móviles de tu familia en el mismo wifi |
| Escaneas un producto nuevo | Solo el número del código de barras | A [Open Food Facts](https://world.openfoodfacts.org), que también ve tu dirección IP, como cualquier web |
| Guardas una copia | Todos tus datos, sin cifrar | Al archivo que tú elijas |

La foto de la tabla nutricional se lee en el propio móvil: ni se envía ni se guarda.

Permisos: red y red local para compartir y consultar productos, y cámara para leer códigos y tablas. La cámara y la red local se piden solo al usarlas.

Desde «Perfil» puedes guardar una copia, restaurarla o borrar todos los datos. Si pierdes el móvil sin una copia, los datos se pierden.

## Cómo está construida

Kotlin, Jetpack Compose para las pantallas y Room para la base de datos del móvil. Cinco módulos, y las carpetas van por función: todo lo de un tema está junto.

```
app ──► presentation ──► domain ◄── data
 └────► designsystem
```

| Módulo | Contiene | No puede |
|---|---|---|
| [`domain`](domain) | Modelos, cálculos y reglas, en Kotlin puro | Conocer Android |
| [`presentation`](presentation) | El estado de cada pantalla y sus acciones, en Kotlin puro | Conocer Android ni llevar textos |
| [`data`](data) | Base de datos, catálogo, copias, wifi familiar, Open Food Facts y lectura de tablas | Contener reglas de negocio |
| [`designsystem`](designsystem) | Colores, letra, iconos y componentes | Conocer el dominio |
| [`app`](app) | Pantallas, navegación y textos | Calcular |

La pantalla envía una acción, `domain` decide, `data` guarda y el cambio vuelve solo a la pantalla. Los alimentos, menús y ejercicios incluidos están en [`catalog`](catalog), en JSON.

El código está en inglés, sin comentarios y con 200 líneas por archivo como máximo. Los textos y la documentación, en español.

### Compilarla

Hace falta JDK 21 y el SDK de Android.

```
git clone https://github.com/HuginKenningar/foodies.git
cd foodies
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`. También puedes abrir la carpeta con Android Studio.

### Comprobaciones

| Orden | Comprueba |
|---|---|
| `./gradlew rulesCheck` | Las reglas del código: longitud, comentarios, textos y dependencias entre módulos |
| `./gradlew criteriaCheck` | Que cada prueba cita un criterio que existe en la especificación |
| `./gradlew coverageCheck` | Las pruebas y el 100 % de cobertura |
| `./gradlew mutationCheck` | Que las pruebas detectan errores metidos a propósito, al menos el 90 % |
| `./gradlew lintDebug packageCheck` | Los avisos de Android y el contenido del APK |

GitHub las ejecuta en cada pull request. Para sacar una versión, sigue [Publicar una versión](docs/publicar.md).

## Trabajar con SDD

El proyecto usa desarrollo guiado por especificaciones (SDD): primero se escribe qué debe hacer la aplicación y después el código. La especificación está **anclada**, es decir, se mantiene al día. Si no coincide con el código, se para y se aclara cuál de los dos está mal.

| Documento | Responde a |
|---|---|
| [`specs/spec.md`](specs/spec.md) | Qué hace la aplicación: requisitos, criterios y recorridos |
| [`specs/plan.md`](specs/plan.md) | Cómo se construye: decisiones, datos, cálculos y pruebas |
| [`specs/tasks.md`](specs/tasks.md) | Qué se ha hecho y qué falta |
| [`CLAUDE.md`](CLAUDE.md) | Las reglas, para personas y para asistentes de IA |

Los criterios se escriben en EARS, frases con una forma fija que se pueden probar:

> **AC-12.1** CUANDO el objetivo sea 1.800 kcal, se hayan consumido 1.200 y el ejercicio devuelva 245, el sistema DEBERÁ mostrar que quedan 845 kcal.

Cada criterio se sigue por su número hasta la prueba, que lo lleva en el nombre:

```kotlin
fun `AC-12-1 shows what is left after exercise`()
```

### Hacer un cambio

1. **Especificación.** Añade o cambia el requisito y sus criterios en `spec.md`, y espera a que se apruebe.
2. **Plan.** Si cambia la forma de construirlo, anótalo en `plan.md`.
3. **Tarea.** Añádela a `tasks.md` con el siguiente número libre y los criterios que cumple: `FOOD-T-nn`, o `FOOD-B-nn` si es un error.
4. **Prueba.** Escribe una prueba que falle y que lleve el número del criterio en el nombre.
5. **Código.** Escribe lo mínimo para que pase y después límpialo.
6. **Comprobaciones.** Ejecuta las de la tabla anterior.
7. **Pull request.** Una por tarea, con el número de la tarea en el commit. Se fusiona con todo en verde.

Los tres documentos terminan con una tabla de cambios: añade una fila en cada uno que toques.

### Con un asistente de IA

Claude Code lee `CLAUDE.md` al abrir la carpeta, y las guías de [`.claude/skills`](.claude/skills) lo ayudan con Android y las pruebas. Pídele el cambio así:

```
Quiero que la despensa avise de lo que caduca mañana.
Propón primero el cambio en specs/spec.md y espera mi aprobación.
Después actualiza el plan y las tareas, y hazlo con la prueba por delante.
```

## Créditos

Idea y dirección: [HuginKenningar](https://github.com/HuginKenningar). Desarrollada con [Claude Code](https://claude.com/claude-code).

Foodies existe gracias a:

- **Datos nutricionales:** [USDA FoodData Central](https://fdc.nal.usda.gov).
- **Productos por código de barras:** [Open Food Facts](https://world.openfoodfacts.org) y las personas voluntarias que lo mantienen.
- **Intensidad de los ejercicios:** tabla de valores MET del [National Cancer Institute](https://epi.grants.cancer.gov/physical/met/).
- **Orientación sobre FODMAP:** guías de Veterans Affairs y de Alberta Health Services.
- **Letra:** [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans). **Iconos:** [Material Symbols](https://github.com/google/material-design-icons).
- **Lectura de códigos y tablas:** [ZXing](https://github.com/zxing/zxing), [PaddleOCR](https://github.com/PaddlePaddle/PaddleOCR), [RapidOCR](https://github.com/RapidAI/RapidOCR) y [ONNX Runtime](https://github.com/microsoft/onnxruntime).
- **Base de la aplicación:** [Kotlin](https://kotlinlang.org) y [Android Jetpack](https://developer.android.com/jetpack).
- **Guías de desarrollo:** [android/skills](https://github.com/android/skills) y [mattpocock/skills](https://github.com/mattpocock/skills).

Ninguno de ellos participa en Foodies ni la respalda. Las licencias y versiones están en [NOTICE.md](NOTICE.md).

## Licencia

El código tiene licencia [MIT](LICENSE): puedes usarlo, cambiarlo y compartirlo si conservas el aviso de copyright. Los recursos de terceros mantienen la suya.
