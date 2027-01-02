# Foodies: reglas del proyecto

Aplicación Android de dietas y comidas en familia. Kotlin, Jetpack Compose y Room. Sin servidor.

## Fuente de verdad

1. `specs/spec.md`: qué hace la aplicación (requisitos y criterios en EARS).
2. `specs/plan.md`: cómo se construye.
3. `specs/tasks.md`: qué se hace ahora.

Las skills de `.claude/skills/` ayudan, pero la spec y el plan mandan sobre ellas (`specs/skills.md`).

Spec anclada: si código y spec no coinciden, se para y se aclara cuál está mal. Un comportamiento nuevo cambia primero la spec, con aprobación de Hugin, y después el código. Ninguna tarea sin requisito y ningún cambio de código sin tarea. Un error se anota como tarea antes de corregirlo.

## Código

- Código en inglés. Textos de la aplicación y documentación en español.
- Sin comentarios. Si algo necesita explicación, se cambia el nombre o se divide.
- Máximo 200 líneas por archivo de código.
- Textos visibles solo en los recursos, nunca en `domain` ni `presentation`.
- `domain` y `presentation` no conocen Android. Las pantallas no calculan.
- Lo más simple que cumpla la spec. Sin abstracciones para necesidades futuras.

## Pruebas

- TDD: primero la prueba que falla, después el código mínimo, después la limpieza.
- El nombre de la prueba lleva el ID del criterio que cubre.
- 100 % de cobertura unitaria, con las condiciones del plan §9. Mutación: 90 % o más.
- Cada recorrido `FOOD-S-nn` tiene una prueba de integración.
- No se desactiva ni se rebaja una prueba para que pase.

## Privacidad

- Ningún dato personal o de salud real en código, pruebas, ejemplos, capturas, commits ni pull requests.
- La red solo se usa en dos sitios: `data/sync`, para hablar con móviles de la misma familia dentro del wifi de casa, y `data/products`, para consultar un código de barras en Open Food Facts. A internet solo sale el código, nunca datos personales.
- Solo se incluyen datos, letras e iconos con licencia para redistribuir, anotada en `NOTICE.md`.

## Git

- Una rama y una pull request por tarea. Nunca se sube directamente a `main`.
- El commit cita la tarea, por ejemplo `FOOD-T-12`.
- Solo se fusiona con todas las comprobaciones en verde.
