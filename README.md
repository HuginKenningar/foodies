# Foodies

Aplicación Android para llevar tu dieta y organizar las comidas de la familia. Es gratuita, sin anuncios, sin cuentas y sin servidor.

## Qué hace

- **Diario.** Apunta comidas, peso y ejercicio, y ve las calorías y macros que te quedan.
- **Objetivo.** Calcula las calorías para perder, mantener o ganar peso, con una fecha y unos límites prudentes.
- **Despensa y compra.** Lo que hay en casa, también de droguería y perfumería, y una lista de la compra que se rellena sola con lo que falta.
- **Menús.** 290 platos con cantidades, pasos, coste aproximado y filtros, también por dieta: sin carne, vegetariano, bajo en FODMAP, para déficit o para superávit de calorías. También puedes crear los tuyos.
- **Progreso.** Gráfica de peso, medias y ajuste del gasto según tus datos reales.
- **Casa.** Quién come cada día, qué platos se cocinan y para quién, qué falta y qué hay en la despensa. Los móviles de la familia comparten por el wifi de casa quién come, la despensa, la lista de la compra y los platos de la semana.
- **Escáner.** Lee el código de barras de un producto para añadirlo a la despensa.

También se puede usar solo para las comidas de casa, sin calorías ni peso.

> Foodies no es un producto sanitario. Sus cálculos son estimaciones y no sustituyen a un profesional.

## Cómo instalarla

Necesitas Android 8 o posterior.

1. Abre [la última versión](https://github.com/HuginKenningar/foodies/releases/latest) desde el móvil.
2. Descarga el archivo que termina en `.apk`.
3. Ábrelo. Android te pedirá permiso para instalar aplicaciones desde tu navegador: acéptalo.
4. Pulsa «Instalar».

Para actualizar, repite los pasos. Tus datos se conservan.

Si quieres comprobar que la descarga es correcta, compara su suma SHA-256 con la del archivo `.sha256`:

```
sha256sum foodies-v0.1.0.apk
```

## Qué datos guarda

Todo se guarda solo en tu móvil: perfil, pesos, diario, menús propios, despensa y familia.

| Cuándo sale algo del móvil | Qué sale | A dónde |
|---|---|---|
| Compartes la familia | Nombres, dietas, quién come en casa, despensa, lista de la compra y platos con su tamaño de ración, cifrados. Nunca peso, diario ni objetivo | A los móviles de tu familia en el mismo wifi |
| Escaneas un producto nuevo | Solo el número del código de barras | A [Open Food Facts](https://world.openfoodfacts.org), que también ve tu dirección IP, como cualquier web |
| Guardas una copia | Todos tus datos, sin cifrar | Al archivo que tú elijas |

Permisos: red y red local para compartir y consultar productos, y cámara para leer códigos. La cámara y la red local se piden solo al usarlas.

Desde «Perfil» puedes guardar una copia, restaurarla o borrar todos los datos. Si pierdes el móvil sin una copia, los datos se pierden.

## Para desarrollar

Kotlin, Jetpack Compose y Room. Hace falta JDK 21 y el SDK de Android.

```
./gradlew assembleDebug
./gradlew rulesCheck criteriaCheck coverageCheck mutationCheck lintDebug packageCheck
```

El proyecto sigue una especificación: [qué hace](specs/spec.md), [cómo se construye](specs/plan.md) y [tareas](specs/tasks.md). Las reglas están en [CLAUDE.md](CLAUDE.md).

### Publicar una versión

1. Cambia `versionCode` y `versionName` en `app/build.gradle.kts` y escribe `novedades/vX.Y.Z.md`.
2. Con todo en verde en `main`, sube la etiqueta `vX.Y.Z`.

El repositorio necesita estos secretos: `FOODIES_KEYSTORE_BASE64`, `FOODIES_KEYSTORE_PASSWORD`, `FOODIES_KEY_ALIAS` y `FOODIES_KEY_PASSWORD`. Guarda la clave en un sitio seguro: sin ella nadie podrá actualizar la aplicación.

## Licencia

Código con licencia [MIT](LICENSE). Los datos, la letra y los iconos de terceros están en [NOTICE.md](NOTICE.md).
