# Foodies: skills elegidas

Buscadas el 2027-01-01 siguiendo `find-skills`. El buscador de skills.sh no era accesible desde el entorno, así que la búsqueda se hizo por la web y las skills se revisaron en su repositorio. Hugin las aprobó ese mismo día.

| Skill | Origen | Para qué | Tareas |
|---|---|---|---|
| `testing-setup` | `android/skills` (Google) | Preparar Robolectric, Compose Test y emulador | T-01, T-04, T-36 |
| `jetpack-compose-performance` | `android/skills` | Evitar trabajo repetido al dibujar | T-08, T-18, T-41, T-68 |
| `navigation-3` | `android/skills` | Navegación con pestañas | T-09 |
| `edge-to-edge` | `android/skills` | Pantalla completa y teclado | T-08, T-09 |
| `camerax` | `android/skills` | Leer el QR | T-58 |
| `android-permissions-security` | `android/skills` | Permisos de red local y cámara | T-58, T-67 |
| `r8-analyzer` | `android/skills` | Reducir y acelerar el APK | T-68 |
| `tdd` | `mattpocock/skills` | Ciclo de prueba, código y limpieza | Todas |

- Versiones revisadas: `android/skills` en `c3391a1fd07434c7d4e4b34838cbca26e5f569d0` (Apache 2.0) y `mattpocock/skills` en `558baad362af1352fb24c7998d758ba15ed8d581` (MIT).
- `tdd` tiene 1,4 millones de instalaciones y `edge-to-edge` 5.500; las dos pasan las tres auditorías de skills.sh. No se consultaron las auditorías de las demás.
- Antes de añadirlas se leyeron sus instrucciones principales y se buscaron órdenes sospechosas en todos los archivos. Las guías de referencia que traen no se leyeron una a una.
- `r8-analyzer` trae scripts de Python y pide instalar `protobuf`.

**El plan manda sobre las skills.** `testing-setup` propone Hilt, JaCoCo y no probar las pantallas con pruebas unitarias: no se aplica, porque el plan fija `AppContainer`, Kover y 100 % de cobertura. `tdd` pide confirmar con el usuario dónde se prueba: ya lo fija el plan §9. `r8-analyzer` solo analiza y no cambia archivos. Los ejemplos de las skills llevan comentarios: el código de Foodies, no.

**Descartadas.** `mutation-testing` de Trail of Bits usa herramientas distintas de Pitest. `compose-expert` tiene 709 instalaciones y repite lo que cubren las oficiales.
