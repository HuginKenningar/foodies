# Foodies: prueba manual

- **Para:** versión candidata 0.1.0
- **Móvil:** uno de gama media con Android 8 o posterior. Para el recorrido 6 hacen falta dos en el mismo wifi.
- **Datos:** usa datos inventados, no los tuyos.

Marca cada línea con ✅ o ❌. Cada fallo se anota en `specs/tasks.md` como `FOOD-B-nn` antes de corregirlo.

## 1. Recorridos

| Recorrido | Qué haces | Qué tienes que ver | Resultado |
|---|---|---|---|
| `FOOD-S-01` | Abre la aplicación por primera vez, elige «Dieta y comidas», rellena los datos y crea un objetivo con fecha | «Hoy» con las calorías que te quedan | |
| `FOOD-S-02` | Apunta un alimento, un menú, un ejercicio y el peso | Las calorías restantes cambian con cada cosa | |
| `FOOD-S-03` | Guarda una comida del diario como menú y úsala otro día | Aparece en «Míos» y se registra con sus cantidades | |
| `FOOD-S-04` | Pide perder mucho peso en pocas semanas | La aplicación no lo acepta y propone una fecha segura | |
| `FOOD-S-05` | Apunta pesos de varios días y abre «Progreso» | La gráfica une los pesos y muestra la tendencia | |
| `FOOD-S-06` | Crea la familia en un móvil, únete desde otro con el QR y cambia quién come | El otro móvil lo muestra en menos de 10 segundos | |
| `FOOD-S-07` | Elige un plato de la semana, márcalo como cocinado y desmárcalo | La despensa baja y después vuelve a su cantidad | |
| `FOOD-S-08` | Cambia a «Solo comidas» en el perfil | No queda ninguna caloría ni peso en pantalla | |
| `FOOD-S-09` | Crea un alimento, apúntalo y después cambia sus calorías | Lo apuntado antes no cambia | |
| `FOOD-S-10` | Guarda una copia, borra todo y restaura la copia | Vuelven todos los datos | |
| `FOOD-S-11` | En «Despensa», marca un producto de droguería como acabado; ábrelo en «Compra», añade algo más y táchalo todo | Lo tachado aparece en la despensa, y al destacharlo vuelve a la lista | |
| `FOOD-S-12` | En «Semana», elige un plato de carne, añade otro de pescado y cambia a alguien de plato | Cada plato muestra quién lo come y sus raciones, y «Falta para la semana» suma los dos | |
| `FOOD-S-13` | Une dos móviles con cosas distintas en la despensa; pon nombre en los dos; añade, tacha y cocina en uno | Los dos ven lo de ambos y cada cambio, y los nombres salen en «Semana» | |

## 2. Criterios que solo se ven en un móvil

| Criterio | Qué haces | Qué tienes que ver | Resultado |
|---|---|---|---|
| `AC-41.7` | Niega el permiso de red local | Lo explica y puedes marcar la asistencia a mano | |
| `AC-52.2` | Pon en el segundo móvil el código de otra familia | No recibe ni envía nada | |
| `AC-53.1` | Escanea tres productos de tu cocina con la cámara | Propone el alimento y la cantidad del envase | |
| `AC-53.3` | Escanea un producto nuevo en modo avión | Lo explica y te deja elegir el alimento | |
| `AC-49.2` | Pon la letra del móvil al 200 % y recorre las cinco pestañas | Ningún texto ni botón se corta | |
| `AC-49.3` | Activa TalkBack y recorre «Hoy» y «Casa» | Cada control dice para qué sirve | |
| `AC-50.1` | Cierra y abre la aplicación 10 veces | «Hoy» sale en menos de 1 segundo | |
| `AC-50.2` | Recorre deprisa la lista de menús | Va fluida, sin saltos | |
| `AC-50.4` | Repite las dos anteriores con un año de diario | Las mismas cifras | |
| `AC-51.1` | Descarga la versión publicada | Hay un APK firmado, sus novedades y su suma SHA-256 | |
| `AC-51.2` | Instálala siguiendo solo el README | Lo consigues sin más ayuda | |
