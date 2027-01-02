# Avisos de terceros

## Skills de desarrollo

Están en `.claude/skills/`, sin cambios, y no forman parte de la aplicación. Cada carpeta incluye su licencia.

| Skills | Origen | Versión | Licencia |
|---|---|---|---|
| `testing-setup`, `jetpack-compose-performance`, `navigation-3`, `edge-to-edge`, `camerax`, `android-permissions-security`, `r8-analyzer` | [android/skills](https://github.com/android/skills) | `c3391a1fd07434c7d4e4b34838cbca26e5f569d0` | Apache 2.0 |
| `tdd` | [mattpocock/skills](https://github.com/mattpocock/skills) | `558baad362af1352fb24c7998d758ba15ed8d581` | MIT |

## Recursos de la aplicación

| Recurso | Origen | Licencia |
|---|---|---|
| Letra Plus Jakarta Sans | [google/fonts](https://github.com/google/fonts/tree/main/ofl/plusjakartasans), separada en un archivo por grosor (400, 600 y 700) | SIL Open Font License 1.1, copia en `designsystem/licenses/` |
| Datos nutricionales de `catalog/foods` | [USDA FoodData Central](https://fdc.nal.usda.gov); cada alimento guarda su identificador | Dominio público (CC0 1.0) |
| Límites de FODMAP de `catalog/foods` | Elaboración propia a partir de guías de [Veterans Affairs](https://www.nutrition.va.gov/docs/UpdatedPatientEd/MyLowFODMAPdietPersonalizedPlanMar2023.pdf) y [Alberta Health Services](https://www.albertahealthservices.ca/assets/info/nutrition/if-nfs-low-fodmap-eating-form.pdf); no se copian sus tablas | MIT, como el resto del proyecto |
| Intensidad de los ejercicios de `catalog/exercises` | [MET Values for Activities in the American Time Use Survey](https://epi.grants.cancer.gov/physical/met/), National Cancer Institute | Texto libre de derechos, con mención de la fuente ([condiciones](https://www.cancer.gov/policies/copyright-reuse)) |
| Iconos Material Symbols Rounded | [google/material-design-icons](https://github.com/google/material-design-icons) | Apache 2.0 |

## Bibliotecas de la cámara y los códigos

| Biblioteca | Origen | Licencia |
|---|---|---|
| ZXing core | [zxing/zxing](https://github.com/zxing/zxing) | Apache 2.0 |
| ONNX Runtime 1.23.2 | [microsoft/onnxruntime](https://github.com/microsoft/onnxruntime) | MIT |
| CameraX | [Android Jetpack](https://developer.android.com/jetpack/androidx/releases/camera) | Apache 2.0 |

## Modelos de lectura de texto

Están en `data/src/main/assets/label/`, sin cambios. Son de [PaddleOCR](https://github.com/PaddlePaddle/PaddleOCR), convertidos a ONNX por [RapidOCR](https://github.com/RapidAI/RapidOCR) (v3.10.0). Licencia Apache 2.0, copia en `data/licenses/`.

| Archivo | Modelo | SHA-256 |
|---|---|---|
| `find-text.onnx` | `PP-OCRv6_det_tiny` | `f42c0fbd294d95eac1a550e131b277dac97462c8025fa4b6c3cec1b7894bd3d5` |
| `read-text.onnx` | `latin_PP-OCRv5_rec_mobile` | `b20bd37c168a570f583afbc8cd7925603890efbcdc000a59e22c269d160b5f5a` |

## Datos consultados en internet

Al leer un código de barras, la aplicación consulta [Open Food Facts](https://world.openfoodfacts.org). Su base de datos se ofrece con licencia [ODbL](https://opendatacommons.org/licenses/odbl/1-0/) y su contenido con la [DbCL](https://opendatacommons.org/licenses/dbcl/1-0/). Este repositorio no incluye esos datos.
