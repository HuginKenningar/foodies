# Foodies: especificación

- **Estado:** APROBADO por Hugin el 2027-01-01
- **Versión:** v0.10
- **Fecha:** 2027-01-02
- **Prefijo:** `FOOD`

Este documento dice **qué** hace la aplicación y **por qué**. El **cómo** está en `plan.md`. Si el código y la spec no coinciden, uno de los dos está mal: primero se corrige la spec y después el código.

## 1. Propósito

Foodies une dos cosas que suelen ir separadas: decidir qué se come en casa y llevar la cuenta de lo que come cada uno. Los menús y los alimentos llevan precio e información nutricional, así que registrar una comida ya cocinada cuesta un par de toques.

La aplicación es gratuita, de código abierto y cualquiera puede instalarla. Todo se guarda en el móvil de cada persona y no hay servidor.

## 2. Alcance

**Dentro**

- Diario de comidas, peso y ejercicio.
- Objetivo de déficit, mantenimiento o superávit, con un plan calculado para llegar a un peso en una fecha.
- Catálogo de alimentos, menús y ejercicios, con elementos predefinidos y propios.
- Despensa de alimentos y de productos de droguería y perfumería.
- Lista de la compra.
- Familia: quién come en casa, qué se cocina y para cuántos.
- Copia de seguridad en un archivo.

**Fuera de esta versión**

- Cuentas de usuario, servidor propio y sincronización fuera del wifi de casa.
- Búsqueda de alimentos por nombre en internet. Sí se consulta el código de barras de un producto (`FOOD-R-53`).
- Precios de los productos de droguería y perfumería.
- Precios actualizados desde un supermercado. Los precios son de referencia y se pueden editar.
- Conexión con pulseras, relojes o Health Connect.
- iPhone y versión web.

**No es** un producto sanitario. Sus cálculos son estimaciones y no sustituyen a un profesional.

## 3. Personas

| Persona | Qué hace |
|---|---|
| Quien sigue una dieta | Registra comidas, peso y ejercicio, y sigue un objetivo |
| Quien solo quiere las comidas | Usa menús, familia y despensa sin ver calorías |
| Quien cocina | Mira quién come, qué se cocina, cuánto hace falta y qué falta |

Cada móvil tiene **un solo perfil personal**. Los demás miembros de la familia aparecen como personas que comen o no en casa, nunca con su peso ni su objetivo.

## 4. Vocabulario

| Término | Significado |
|---|---|
| Alimento | Producto con nutrición por 100 g o 100 ml, precio y, si procede, peso por pieza |
| Menú | Plato con ingredientes y cantidades por ración, pasos y tiempo |
| Ración | Cantidad de un menú para una persona. Admite fracciones |
| Macros | Proteínas, hidratos de carbono y grasas |
| FODMAP | Hidratos de carbono que fermentan en el intestino y que algunas personas digieren mal |
| Producto de casa | Producto de droguería o perfumería. No tiene calorías ni aparece en menús ni en el diario |
| Gasto diario | Calorías que se gastan en un día normal, sin contar el ejercicio registrado |
| Objetivo diario | Calorías y macros que conviene tomar ese día, sin contar el ejercicio |
| Calorías devueltas | Calorías que el ejercicio registrado añade a lo que se puede comer ese día |
| Tendencia | Media del peso de los últimos 7 días con registro |

**Reglas que siempre se cumplen**

1. Lo apuntado en el diario conserva los valores nutricionales del momento en que se registró.
2. Los elementos predefinidos no se modifican: editarlos crea una copia propia.
3. El peso, el diario, el ejercicio y el objetivo nunca se comparten con otra persona.
4. Las cantidades de los alimentos son en crudo, salvo que el nombre diga lo contrario.

## 5. Requisitos y criterios de aceptación

Los requisitos (`R`) y los criterios de aceptación (`AC`) están escritos en EARS: CUANDO (evento), MIENTRAS (estado), SI… ENTONCES (caso no deseado), DONDE (opción). Los que no llevan palabra clave se cumplen siempre. Los ejemplos usan personas y datos ficticios.

### 5.1 Perfil y primer uso

**FOOD-R-01.** CUANDO la aplicación se abra por primera vez, el sistema DEBERÁ preguntar si se quiere «Dieta y comidas» o «Solo comidas».
- **AC-01.1** CUANDO se elija «Dieta y comidas», el sistema DEBERÁ pedir sexo, fecha de nacimiento, altura, peso y actividad diaria.
- **AC-01.2** CUANDO se elija «Solo comidas», el sistema DEBERÁ abrir la aplicación sin pedir ningún dato corporal.
- **AC-01.3** MIENTRAS esté activo «Solo comidas», el sistema DEBERÁ ocultar calorías, macros, peso y objetivo en todas las pantallas.
- **AC-01.4** CUANDO se cambie de modo en el perfil, el sistema DEBERÁ conservar todos los datos guardados.

**FOOD-R-02.** El sistema DEBERÁ permitir consultar y editar en el perfil el sexo (hombre o mujer), la fecha de nacimiento, la altura y la actividad diaria.
- **AC-02.1** SI la altura está fuera de 100 a 230 cm, ENTONCES el sistema DEBERÁ rechazarla y decir el intervalo válido.
- **AC-02.2** CUANDO cambie un dato del perfil, el sistema DEBERÁ recalcular el gasto diario y proponer el nuevo objetivo sin aplicarlo por su cuenta.
- **AC-02.3** El sistema DEBERÁ explicar que la actividad diaria no incluye el ejercicio, porque este se registra aparte.

**FOOD-R-03.** El sistema DEBERÁ mostrar como peso actual el del registro más reciente del diario.
- **AC-03.1** CUANDO existan registros de 70,4 kg el día 1 y 70,0 kg el día 3, el sistema DEBERÁ mostrar 70,0 kg como peso actual.
- **AC-03.2** CUANDO se borre el registro más reciente, el sistema DEBERÁ mostrar el anterior.

### 5.2 Objetivo y plan

**FOOD-R-04.** El sistema DEBERÁ estimar el gasto diario con la ecuación de Mifflin-St Jeor multiplicada por el factor de actividad diaria.
- **AC-04.1** CUANDO el perfil sea mujer, 40 años, 165 cm y 70 kg, el sistema DEBERÁ calcular un gasto en reposo de 1.370 kcal.
- **AC-04.2** CUANDO a ese perfil se le aplique la actividad ligera (1,45), el sistema DEBERÁ calcular un gasto diario de 1.987 kcal.

**FOOD-R-05.** El sistema DEBERÁ permitir elegir entre déficit, mantenimiento y superávit.
- **AC-05.1** CUANDO se elija mantenimiento, el sistema DEBERÁ fijar el objetivo diario en el gasto diario.
- **AC-05.2** CUANDO se elija déficit o superávit, el sistema DEBERÁ ofrecer dos caminos: peso y fecha deseados, o un porcentaje sobre el gasto diario.
- **AC-05.3** SI el peso deseado contradice la opción elegida, ENTONCES el sistema DEBERÁ explicarlo y no guardar el objetivo.

**FOOD-R-06.** CUANDO se indiquen un peso y una fecha, el sistema DEBERÁ calcular las calorías diarias necesarias teniendo en cuenta que el gasto cambia con el peso.
- **AC-06.1** CUANDO la persona de AC-04.2 quiera llegar a 64 kg en 168 días, el sistema DEBERÁ proponer 1.666 kcal diarias, con un margen de 5 kcal.
- **AC-06.2** El sistema DEBERÁ mostrar junto a la propuesta el déficit o superávit diario, el ritmo semanal y la curva de peso prevista.

**FOOD-R-07.** SI el plan pedido supera un límite de seguridad, ENTONCES el sistema DEBERÁ decir cuál y ofrecer alternativas que lo respeten.
- **AC-07.1** El sistema DEBERÁ aplicar estos límites: perder como máximo un 1 % del peso por semana, déficit máximo del 25 %, mínimo de 1.200 kcal para mujeres y 1.500 kcal para hombres, ganar como máximo un 0,5 % del peso por semana y superávit máximo del 15 %.
- **AC-07.2** CUANDO la persona de AC-04.2 quiera llegar a 64 kg en 60 días, el sistema DEBERÁ ofrecer la primera fecha segura (103 días) y el peso alcanzable en 60 días (66,3 kg), con un margen de 1 día y 0,1 kg.
- **AC-07.3** SI el peso deseado da un índice de masa corporal menor de 18,5, ENTONCES el sistema DEBERÁ rechazarlo y explicar el motivo.

**FOOD-R-08.** SI la persona tiene menos de 18 años, o indica embarazo o lactancia, ENTONCES el sistema NO DEBERÁ proponer déficit, superávit ni plan de peso.
- **AC-08.1** CUANDO una persona de 16 años abra el objetivo, el sistema DEBERÁ mostrar solo el registro, sin objetivo calórico, y recomendar consultar a un profesional.

**FOOD-R-09.** CUANDO se vaya a guardar el primer objetivo de déficit o superávit, el sistema DEBERÁ avisar de que es una estimación y de que conviene consultar a un médico si hay una enfermedad o medicación.
- **AC-09.1** El sistema NO DEBERÁ guardar el objetivo hasta que se acepte el aviso.

**FOOD-R-10.** El sistema DEBERÁ proponer un reparto de macros para el objetivo diario y permitir cambiarlo.
- **AC-10.1** El sistema DEBERÁ proponer 1,8 g de proteína por kg en déficit y 1,6 g en los demás casos, un 30 % de las calorías en grasas y el resto en hidratos. Para la proteína usa el menor entre el peso actual y el peso con índice de masa corporal 25.
- **AC-10.2** CUANDO la persona de AC-06.1 acepte 1.666 kcal, el sistema DEBERÁ proponer 123 g de proteína, 56 g de grasa y 169 g de hidratos, con un margen de 1 g.
- **AC-10.3** SI las macros editadas suman más calorías que el objetivo, ENTONCES el sistema DEBERÁ mostrar la diferencia y no guardarlas.

**FOOD-R-11.** CUANDO haya datos suficientes, el sistema DEBERÁ comparar el gasto estimado con el que muestran los registros y proponer un ajuste.
- **AC-11.1** El sistema DEBERÁ considerar suficientes los últimos 28 días con al menos 21 días de comidas marcados como completos y 10 registros de peso.
- **AC-11.2** CUANDO en esos 28 días la media sea de 1.800 kcal tomadas y 100 kcal de ejercicio, y la tendencia baje 0,05 kg al día, el sistema DEBERÁ estimar un gasto diario de 2.085 kcal.
- **AC-11.3** El sistema NO DEBERÁ cambiar el objetivo hasta que la persona acepte la propuesta.

### 5.3 Pantalla principal

**FOOD-R-12.** El sistema DEBERÁ mostrar en la pantalla «Hoy» las calorías y macros consumidas, las que quedan y las calorías devueltas por el ejercicio.
- **AC-12.1** CUANDO el objetivo sea 1.800 kcal, se hayan consumido 1.200 y el ejercicio devuelva 245, el sistema DEBERÁ mostrar que quedan 845 kcal.
- **AC-12.2** SI se han consumido 2.100 kcal con el mismo objetivo y ejercicio, ENTONCES el sistema DEBERÁ mostrar un exceso de 55 kcal con texto, no solo con color.
- **AC-12.3** CUANDO se guarde, edite o borre una entrada, el sistema DEBERÁ actualizar los totales sin recargar la pantalla.
- **AC-12.4** MIENTRAS no haya objetivo, el sistema DEBERÁ mostrar lo consumido y una invitación a crear uno.

**FOOD-R-13.** El sistema DEBERÁ permitir consultar y editar cualquier día pasado desde «Hoy».
- **AC-13.1** CUANDO se elija un día pasado, el sistema DEBERÁ compararlo con el objetivo que estaba vigente ese día.
- **AC-13.2** SI se intenta registrar peso, comida o ejercicio en un día futuro, ENTONCES el sistema DEBERÁ impedirlo.

### 5.4 Diario de comidas

**FOOD-R-14.** El sistema DEBERÁ permitir registrar comidas en desayuno, comida, merienda, cena u otros.
- **AC-14.1** CUANDO se añadan 150 g de un alimento con 200 kcal por 100 g, el sistema DEBERÁ sumar 300 kcal a esa comida y al día.
- **AC-14.2** CUANDO se añadan 1,5 raciones de un menú de 500 kcal por ración, el sistema DEBERÁ sumar 750 kcal.
- **AC-14.3** DONDE un alimento tenga peso por pieza, el sistema DEBERÁ permitir indicar la cantidad en piezas.
- **AC-14.4** SI la cantidad es cero, negativa o no es un número, ENTONCES el sistema NO DEBERÁ guardar la entrada.

**FOOD-R-15.** El sistema DEBERÁ permitir buscar a la vez en alimentos y menús, con los usados recientemente al principio.
- **AC-15.1** CUANDO se escriba «platano», el sistema DEBERÁ encontrar «Plátano».
- **AC-15.2** CUANDO se abra el buscador sin escribir, el sistema DEBERÁ mostrar los 20 elementos más recientes.
- **AC-15.3** SI no hay resultados, ENTONCES el sistema DEBERÁ ofrecer crear el alimento con el texto escrito.

**FOOD-R-16.** CUANDO una comida del diario tenga varios alimentos, el sistema DEBERÁ permitir guardarla como menú propio.
- **AC-16.1** CUANDO se guarde como menú una comida de 620 kcal, el sistema DEBERÁ crear un menú de una ración con los mismos ingredientes, cantidades y calorías.

**FOOD-R-17.** El sistema DEBERÁ permitir copiar una comida a otro día en no más de tres toques.
- **AC-17.1** CUANDO se copie el desayuno de ayer a hoy, el sistema DEBERÁ crear entradas nuevas e independientes de las originales.

**FOOD-R-18.** CUANDO se edite o borre un alimento o un menú, el sistema DEBERÁ dejar intactas las entradas anteriores del diario.
- **AC-18.1** CUANDO un alimento registrado con 300 kcal pase a tener el doble de calorías, el sistema DEBERÁ seguir mostrando 300 kcal en la entrada antigua.

**FOOD-R-19.** El sistema DEBERÁ permitir marcar un día como completo.
- **AC-19.1** CUANDO un día no esté marcado como completo, el sistema DEBERÁ excluirlo del ajuste de `FOOD-R-11`.

**FOOD-R-20.** CUANDO se borre una entrada, el sistema DEBERÁ ofrecer deshacerlo durante al menos 5 segundos.
- **AC-20.1** CUANDO se pulse «Deshacer», el sistema DEBERÁ restaurar la entrada con los mismos valores.

### 5.5 Peso y evolución

**FOOD-R-21.** El sistema DEBERÁ permitir registrar un peso por día, con un decimal.
- **AC-21.1** CUANDO ya exista un peso ese día, el sistema DEBERÁ sustituirlo.
- **AC-21.2** SI el peso está fuera de 20 a 400 kg, ENTONCES el sistema DEBERÁ rechazarlo.
- **AC-21.3** SI el peso difiere más de un 5 % del registro anterior y este tiene menos de 7 días, ENTONCES el sistema DEBERÁ pedir confirmación.

**FOOD-R-22.** El sistema DEBERÁ mostrar una gráfica con el peso diario, la tendencia y la curva prevista del objetivo.
- **AC-22.1** El sistema DEBERÁ ofrecer los periodos de 30 días, 90 días, 1 año y todo.
- **AC-22.2** CUANDO falten días, el sistema DEBERÁ colocar los puntos en su fecha real y no a distancias iguales.
- **AC-22.3** CUANDO haya menos de dos pesos, el sistema DEBERÁ explicar que faltan datos en lugar de mostrar una gráfica vacía.
- **AC-22.4** El sistema DEBERÁ ofrecer los mismos datos en una lista accesible para lectores de pantalla.

**FOOD-R-23.** El sistema DEBERÁ mostrar la media diaria de calorías y macros de los últimos 7 y 30 días con registro.
- **AC-23.1** CUANDO haya registros de 1.700, 1.800 y 1.900 kcal en los últimos 7 días, el sistema DEBERÁ mostrar una media de 1.800 kcal en 3 días.

### 5.6 Ejercicio

**FOOD-R-24.** El sistema DEBERÁ permitir registrar un ejercicio con su duración y estimar las calorías que devuelve, descontando lo que se habría gastado en reposo.
- **AC-24.1** CUANDO una persona de 70 kg registre 30 minutos de un ejercicio de intensidad 8 MET, el sistema DEBERÁ calcular 245 kcal.
- **AC-24.2** El sistema DEBERÁ permitir corregir a mano las calorías estimadas.
- **AC-24.3** SI no hay ningún peso registrado, ENTONCES el sistema DEBERÁ pedirlo antes de estimar.

**FOOD-R-25.** El sistema DEBERÁ incluir un catálogo de al menos 40 ejercicios y permitir añadir, editar y borrar ejercicios propios.
- **AC-25.1** CUANDO se cree un ejercicio propio, el sistema DEBERÁ aceptar su intensidad como suave, moderada, intensa o un valor MET entre 1,1 y 20.
- **AC-25.2** CUANDO se guarde un ejercicio propio, el sistema DEBERÁ ofrecerlo en el siguiente registro.

**FOOD-R-26.** El sistema DEBERÁ permitir elegir qué parte de las calorías del ejercicio se devuelve: 100 %, 50 % o nada, con 100 % al principio.
- **AC-26.1** CUANDO esté en 50 % y el ejercicio se estime en 300 kcal, el sistema DEBERÁ devolver 150 kcal.

### 5.7 Alimentos

**FOOD-R-27.** El sistema DEBERÁ incluir al menos 300 alimentos con calorías, proteínas, hidratos, grasas, fibra y precio de referencia.
- **AC-27.1** El sistema DEBERÁ guardar para cada alimento predefinido la fuente de sus datos nutricionales.
- **AC-27.2** SI las calorías de un alimento predefinido se alejan más de un 20 % y de 20 kcal de las que dan sus macros y su fibra, ENTONCES la comprobación del catálogo DEBERÁ fallar, salvo que conste el motivo.
- **AC-27.3** El sistema DEBERÁ incluir, sin marcas, proteína en polvo de suero y de soja, con el cacito de 30 g como pieza.

**FOOD-R-28.** El sistema DEBERÁ permitir crear, editar y borrar alimentos propios.
- **AC-28.1** SI faltan el nombre, las calorías o una macro, ENTONCES el sistema NO DEBERÁ guardar el alimento y DEBERÁ señalar el campo.
- **AC-28.2** SI proteínas, hidratos, grasas y fibra suman más de 100 g por cada 100 g, ENTONCES el sistema DEBERÁ rechazar el alimento.
- **AC-28.3** DONDE no se indique precio, el sistema DEBERÁ guardar el alimento y marcar como incompleto el coste de los menús que lo usen.

**FOOD-R-29.** CUANDO se cambie el precio de un alimento predefinido, el sistema DEBERÁ usar ese precio en todos los menús.
- **AC-29.1** CUANDO se restablezca el precio, el sistema DEBERÁ volver al de referencia.

### 5.8 Menús

**FOOD-R-30.** El sistema DEBERÁ incluir 290 menús predefinidos: los 69 de Comida en familia y 221 nuevos.
- **AC-30.1** El sistema DEBERÁ incluir al menos 30 desayunos, 20 meriendas y 50 cenas entre los menús.
- **AC-30.2** El sistema DEBERÁ indicar en todos los menús las cantidades de todo ingrediente que aporte calorías, incluido el aceite.
- **AC-30.3** El sistema DEBERÁ incluir al menos 30 menús bajos en FODMAP, 55 para déficit y 18 que cumplan las dos cosas. Entre estos últimos habrá al menos 4 desayunos, 4 meriendas y 10 cenas.
- **AC-30.4** El sistema DEBERÁ incluir al menos 40 menús para superávit, con al menos 8 desayunos, 7 meriendas y 20 cenas, y entre ellos al menos 12 bajos en FODMAP.

**FOOD-R-31.** El sistema DEBERÁ calcular las calorías, macros y coste de cada menú por ración a partir de sus ingredientes.
- **AC-31.1** CUANDO una ración tenga 100 g de un alimento de 350 kcal y 10 g de otro de 900 kcal por 100 g, el sistema DEBERÁ mostrar 440 kcal.
- **AC-31.2** CUANDO se cambie el número de raciones, el sistema DEBERÁ actualizar cantidades, calorías, macros y coste.

**FOOD-R-32.** El sistema DEBERÁ permitir crear, editar, duplicar y borrar menús propios.
- **AC-32.1** CUANDO se edite un menú predefinido, el sistema DEBERÁ guardar una copia propia y conservar el original.
- **AC-32.2** SI un menú no tiene nombre o ingredientes, ENTONCES el sistema NO DEBERÁ guardarlo.

**FOOD-R-33.** El sistema DEBERÁ permitir filtrar los menús por «Todos», «Predefinidos» y «Míos».
- **AC-33.1** CUANDO haya 290 predefinidos y 3 propios, el sistema DEBERÁ mostrar 293, 290 y 3 en cada filtro.
- **AC-33.2** El sistema DEBERÁ permitir combinar ese filtro con búsqueda, momento del día, tiempo, dieta y calorías máximas.
- **AC-33.3** DONDE haya un objetivo, el sistema DEBERÁ permitir filtrar los menús que caben en las calorías que quedan hoy.
- **AC-33.4** El sistema DEBERÁ permitir filtrar por «Bajo en FODMAP», «Para déficit» y «Para superávit», y combinarlos con los demás filtros. Con varios activos solo se muestran los menús que los cumplen todos.
- **AC-33.5** CUANDO se filtre por «Sin carne», el sistema DEBERÁ mostrar los menús con pescado, vegetarianos y veganos. CUANDO se filtre por «Vegetariano», DEBERÁ mostrar también los veganos.
- **AC-33.6** MIENTRAS se use «Solo comidas», el sistema NO DEBERÁ mostrar los filtros ni las etiquetas «Para déficit» y «Para superávit».
- **AC-33.7** CUANDO se active «Para déficit» o «Para superávit» con el otro activo, el sistema DEBERÁ quitar el anterior, porque ningún menú cumple los dos.

**FOOD-R-34.** El sistema DEBERÁ clasificar cada menú como con carne, con pescado, vegetariano o vegano a partir de sus ingredientes.
- **AC-34.1** CUANDO un menú lleve atún y ninguna carne, el sistema DEBERÁ clasificarlo como pescado.
- **AC-34.2** El sistema DEBERÁ avisar de que la clasificación no sirve para alergias.

**FOOD-R-54.** El sistema DEBERÁ marcar como «Bajo en FODMAP» los menús, predefinidos o propios, cuya ración no pase de los límites de sus ingredientes.
- **AC-54.1** El sistema DEBERÁ sumar, para cada grupo de FODMAP (fructanos y galactanos, fructosa, lactosa y polioles), la parte del límite que ocupa cada ingrediente, y marcar el menú solo si ningún grupo pasa del límite completo.
- **AC-54.2** SI un menú lleva un alimento sin límite conocido, incluidos los creados por la persona, ENTONCES el sistema NO DEBERÁ marcarlo.
- **AC-54.3** El sistema DEBERÁ avisar, en los filtros y en los menús marcados, de que es una orientación y de que esta dieta se sigue con un profesional.

**FOOD-R-55.** El sistema DEBERÁ marcar como «Para déficit» los menús, predefinidos o propios, moderados en calorías y saciantes.
- **AC-55.1** El sistema DEBERÁ marcar un menú si su ración cumple las tres condiciones: no pasa de 350 kcal en el desayuno, 200 en la merienda y 500 en la comida o la cena; al menos el 20 % de sus calorías viene de las proteínas; y tiene al menos 1,5 g de fibra por cada 100 kcal.
- **AC-55.2** CUANDO un menú sirva para varios momentos, el sistema DEBERÁ aplicar el límite de calorías más bajo.
- **AC-55.3** SI un menú no tiene momento o lleva un alimento propio sin calorías, ENTONCES el sistema NO DEBERÁ marcarlo.

**FOOD-R-58.** El sistema DEBERÁ marcar como «Para superávit» los menús, predefinidos o propios, que ayudan a comer más calorías sin perder calidad.
- **AC-58.1** El sistema DEBERÁ marcar un menú si su ración cumple las tres condiciones: llega a 500 kcal en el desayuno, 300 en la merienda y 700 en la comida o la cena; al menos el 15 % de sus calorías viene de las proteínas; y tiene al menos 1 g de fibra por cada 100 kcal.
- **AC-58.2** CUANDO un menú sirva para varios momentos, el sistema DEBERÁ aplicar el mínimo de calorías más alto.
- **AC-58.3** SI un menú no tiene momento, ENTONCES el sistema NO DEBERÁ marcarlo.

### 5.9 Despensa

**FOOD-R-35.** El sistema DEBERÁ permitir anotar qué alimentos hay, en qué cantidad, dónde (nevera, congelador o despensa) y su caducidad opcional.
- **AC-35.1** CUANDO un alimento caduque en 3 días o menos, el sistema DEBERÁ mostrarlo primero y avisar con texto.
- **AC-35.2** MIENTRAS se use la dieta, el sistema DEBERÁ mostrar en la ficha de cada alimento de la despensa sus calorías y macros por 100 g o 100 ml, y las de la cantidad guardada.

**FOOD-R-53.** El sistema DEBERÁ permitir añadir productos a la despensa leyendo su código de barras con la cámara.
- **AC-53.1** CUANDO se lea un código que el móvil no conoce, el sistema DEBERÁ buscarlo en Open Food Facts y abrir directamente la ficha del producto, con su nombre, calorías, macros y cantidad del envase, para confirmar antes de guardar.
- **AC-53.2** CUANDO se lea un código ya guardado, el sistema DEBERÁ abrir la misma ficha, con sus datos corregidos y su cantidad, sin usar internet. Solo vuelve a consultarlo si faltan los datos de la etiqueta, y si no hay respuesta sigue igual.
- **AC-53.3** SI no hay conexión o el producto no aparece, ENTONCES el sistema DEBERÁ explicarlo, permitir elegir el alimento a mano y recordarlo para ese código.
- **AC-53.4** CUANDO el producto no corresponda a ningún alimento de la aplicación, el sistema DEBERÁ guardarlo como alimento nuevo con los datos de su etiqueta, sin pedir que se busque.
- **AC-53.5** El sistema DEBERÁ enviar a Open Food Facts solo el código de barras, y solo al leerlo, y decirlo en la pantalla.
- **AC-53.6** SI no se da permiso de cámara, ENTONCES el sistema DEBERÁ permitir escribir el número del código.
- **AC-53.7** SI el número leído o escrito no es un código válido, ENTONCES el sistema NO DEBERÁ buscarlo.
- **AC-53.9** CUANDO la etiqueta del producto leído tenga calorías y macros, el sistema DEBERÁ guardarlas con él en la despensa y mostrarlas en lugar de las del alimento genérico, diciendo de dónde salen. El producto sigue contando como ese alimento en los menús y en la compra.
- **AC-53.10** El sistema DEBERÁ enfocar el código de forma continua, ampliar la imagen para leerlo desde una distancia que la cámara pueda enfocar, y explicar cómo colocarlo.
- **AC-53.11** El sistema DEBERÁ leer el código con el móvil en vertical o en horizontal, y con el producto derecho, tumbado o del revés.
- **AC-53.12** SI a la etiqueta le faltan calorías, macros o cantidad, ENTONCES el sistema DEBERÁ abrir igualmente la ficha, decir qué falta y permitir escribirlo.
- **AC-53.13** CUANDO el producto empiece por el mismo nombre que un alimento de la aplicación y sus macros se parezcan, el sistema DEBERÁ contarlo por sí solo como ese alimento en los menús y en la compra, decirlo en la ficha y permitir cambiarlo.
- **AC-53.14** SI las calorías de la etiqueta no cuadran con sus macros, ENTONCES el sistema DEBERÁ usar los kilojulios cuando estos sí cuadren, y si no, avisar y ofrecer las calorías que suman las macros.
- **AC-53.15** El sistema DEBERÁ permitir corregir las calorías y las macros en la ficha, también después de guardarla, y recordarlas para ese código.
- **AC-53.8** El sistema DEBERÁ citar Open Food Facts, con enlace y licencia, junto a sus datos.

**FOOD-R-62.** El sistema DEBERÁ permitir rellenar la ficha de un producto con una foto de la tabla nutricional de su envase.
- **AC-62.1** CUANDO se haga una foto de la tabla, el sistema DEBERÁ leer sus calorías y macros y ponerlas en la ficha, para revisarlas antes de guardar.
- **AC-62.2** CUANDO la tabla tenga varias columnas, el sistema DEBERÁ usar la de 100 g o 100 ml.
- **AC-62.3** El sistema DEBERÁ leer la foto en el propio móvil, sin enviarla ni guardarla, y decirlo en la pantalla.
- **AC-62.4** SI no se encuentra la tabla en la foto, ENTONCES el sistema DEBERÁ decirlo, conservar los datos de la ficha y permitir repetirla.
- **AC-62.5** SI no se da permiso de cámara, ENTONCES el sistema DEBERÁ permitir escribir los datos.

**FOOD-R-36.** El sistema DEBERÁ mostrar qué menús se pueden cocinar con lo que hay y cuáles casi, con lo que les falta.
- **AC-36.1** CUANDO falten como máximo dos ingredientes, el sistema DEBERÁ mostrar el menú como «Casi» y nombrarlos.

**FOOD-R-37.** CUANDO se marque un plato como cocinado, el sistema DEBERÁ descontar sus ingredientes de la despensa.
- **AC-37.1** CUANDO se cocinen 4 raciones de 90 g y haya 500 g, el sistema DEBERÁ dejar 140 g.
- **AC-37.2** SI hay menos de lo necesario, ENTONCES el sistema DEBERÁ dejar la cantidad en cero, nunca en negativo.
- **AC-37.3** CUANDO se desmarque, el sistema DEBERÁ devolver exactamente lo descontado.

**FOOD-R-38.** El sistema DEBERÁ mostrar qué falta para los platos de la semana y su coste aproximado.
- **AC-38.1** CUANDO dos platos usen el mismo alimento, el sistema DEBERÁ sumar las cantidades antes de descontar la despensa.

**FOOD-R-56.** El sistema DEBERÁ permitir llevar en la despensa, aparte de los alimentos, los productos de droguería y perfumería.
- **AC-56.1** El sistema DEBERÁ guardar de cada producto su nombre, si es de droguería o de perfumería y si hay, queda poco o se ha acabado, sin pedir calorías ni cantidades.
- **AC-56.2** El sistema DEBERÁ proponer productos habituales, sin marcas, y permitir crear otros.
- **AC-56.3** El sistema DEBERÁ mostrar primero los que se han acabado y después los que quedan poco.
- **AC-56.4** El sistema NO DEBERÁ usar estos productos en los menús, en «Cocinar» ni en el diario.

**FOOD-R-57.** El sistema DEBERÁ ofrecer una lista de la compra con lo que hace falta en casa.
- **AC-57.1** El sistema DEBERÁ incluir, sin tener que apuntarlo, lo que falta para los platos de los próximos 7 días y los productos de casa que quedan poco o se han acabado.
- **AC-57.2** El sistema DEBERÁ permitir añadir a mano alimentos con su cantidad, productos de casa y cualquier otra cosa escrita.
- **AC-57.3** CUANDO un alimento falte para la semana y además se haya añadido a mano, el sistema DEBERÁ mostrarlo una sola vez, con la suma de las dos cantidades.
- **AC-57.4** CUANDO se tache un alimento, el sistema DEBERÁ añadirlo a la despensa con la cantidad de la lista, o con la que se indique si se compra otra.
- **AC-57.5** CUANDO se tache un producto de casa, el sistema DEBERÁ marcar que hay.
- **AC-57.6** CUANDO se destache algo, el sistema DEBERÁ deshacer lo que hizo al tacharlo y devolverlo a la lista.
- **AC-57.7** SI se compra menos de lo que falta para la semana, ENTONCES el sistema DEBERÁ mantener en la lista lo que siga faltando.
- **AC-57.8** El sistema DEBERÁ mostrar el coste aproximado de los alimentos pendientes y permitir quitar lo ya comprado de la lista sin cambiar la despensa.

### 5.10 Familia y quién come en casa

**FOOD-R-39.** El sistema DEBERÁ permitir añadir miembros de la familia con nombre, dieta y días en los que suelen comer o cenar en casa.
- **AC-39.1** CUANDO se añada un miembro, el sistema NO DEBERÁ pedir ningún dato corporal.

**FOOD-R-40.** El sistema DEBERÁ mostrar para la comida y la cena de cada día quién está en casa y qué se cocina.
- **AC-40.1** CUANDO Ana suela comer en casa los lunes y cambie un lunes concreto a «No», el sistema DEBERÁ cambiar solo ese lunes.
- **AC-40.2** CUANDO coman 3 miembros y 2 invitados, el sistema DEBERÁ calcular el plato para 5 raciones.
- **AC-40.3** SI el plato no encaja con la dieta de alguien que come, ENTONCES el sistema DEBERÁ avisar y nombrar a esa persona.
- **AC-40.4** El sistema DEBERÁ mostrar semanas completas de lunes a domingo, abrir la actual y situarse en el día de hoy.

**FOOD-R-59.** El sistema DEBERÁ permitir preparar varios platos en la misma comida o cena y repartir a las personas entre ellos.
- **AC-59.1** CUANDO haya un plato de carne y otro de pescado, y coman tres personas que comen de todo y una que solo come pescado, el sistema DEBERÁ proponer 3 raciones del primero y 1 del segundo.
- **AC-59.2** El sistema DEBERÁ proponer a cada persona, entre los platos que puede comer, el más cercano a su dieta. Si no puede comer ninguno, va al primero y se aplica AC-40.3.
- **AC-59.3** El sistema DEBERÁ permitir cambiar a una persona de plato y mantener ese cambio, solo en esa comida, mientras el plato siga en ella.
- **AC-59.4** El sistema DEBERÁ dar a los invitados el primer plato y permitir indicar cuántos toman cada uno de los demás.
- **AC-59.5** El sistema DEBERÁ calcular las raciones de cada plato por separado, y sumar los ingredientes de todos al descontar la despensa y al mostrar lo que falta.
- **AC-59.6** CUANDO se quite un plato, el sistema DEBERÁ repartir a quienes lo comían entre los que queden.
- **AC-59.7** CUANDO la comida esté cocinada, el sistema DEBERÁ ofrecer la ración propia de cualquiera de sus platos.

**FOOD-R-61.** El sistema DEBERÁ permitir elegir el tamaño de la ración de cada persona en cada comida de la semana.
- **AC-61.1** El sistema DEBERÁ ofrecer tamaños entre media ración y dos raciones, de cuarto en cuarto, con una ración al principio, y mostrar las calorías de cada una MIENTRAS se use la dieta.
- **AC-61.2** CUANDO una persona tome 1,5 raciones y otra 0,75, el sistema DEBERÁ calcular el plato para 2,25 raciones al cocinar, al descontar la despensa, en lo que falta y en la compra.
- **AC-61.3** El sistema DEBERÁ permitir un mismo tamaño para todos los invitados de un plato.
- **AC-61.4** CUANDO se añada la ración propia al diario, el sistema DEBERÁ usar el tamaño de la persona que usa el móvil.
- **AC-61.5** El sistema NO DEBERÁ enviar a otros móviles el motivo del tamaño ni el objetivo de nadie.

**FOOD-R-41.** MIENTRAS dos móviles de la misma familia estén en el mismo wifi con la aplicación abierta, el sistema DEBERÁ compartir entre ellos quién come en casa, sin servidor ni cuentas.
- **AC-41.1** CUANDO Ana cambie en su móvil la comida del martes a «No», el sistema DEBERÁ mostrarlo en el móvil de quien cocina en menos de 10 segundos.
- **AC-41.2** CUANDO se haga un cambio sin el otro móvil cerca, el sistema DEBERÁ guardarlo y enviarlo en la siguiente coincidencia.
- **AC-41.3** SI dos móviles cambian la misma comida de la misma persona, ENTONCES el sistema DEBERÁ dejar en ambos el cambio más reciente.
- **AC-41.4** CUANDO un móvil reciba cambios de una tercera persona, el sistema DEBERÁ pasarlos también a los demás móviles de la familia.
- **AC-41.5** El sistema DEBERÁ compartir solo identificadores aleatorios, nombres, dietas, costumbre semanal, quién come en casa y lo indicado en `FOOD-R-60`. NO DEBERÁ compartir el peso, el diario, el ejercicio, el perfil ni el objetivo.
- **AC-41.6** El sistema DEBERÁ mostrar qué personas están conectadas ahora y cuándo fue la última sincronización con cada una.
- **AC-41.7** SI no se concede el permiso de red local o el wifi impide la conexión, ENTONCES el sistema DEBERÁ explicarlo y permitir marcar la asistencia de todos a mano.

**FOOD-R-60.** MIENTRAS dos móviles sean de la misma familia, el sistema DEBERÁ compartir entre ellos la despensa de alimentos, los productos de casa, la lista de la compra y los platos de la semana, por el mismo medio que `FOOD-R-41`.
- **AC-60.1** CUANDO se añada, cambie o borre algo de lo compartido en un móvil, el sistema DEBERÁ reflejarlo en los demás.
- **AC-60.2** CUANDO se unan dos móviles que ya tienen cosas en la despensa o en la lista, el sistema DEBERÁ conservar las de los dos.
- **AC-60.3** SI los dos tienen un producto de casa con el mismo nombre, ENTONCES el sistema DEBERÁ mostrarlo una sola vez.
- **AC-60.4** CUANDO algo compartido use un alimento o un menú propio, el sistema DEBERÁ enviarlo también, para que se vea completo en el otro móvil.
- **AC-60.5** SI dos móviles cambian lo mismo sin estar conectados, ENTONCES el sistema DEBERÁ dejar en ambos el mismo cambio, el más reciente.
- **AC-60.6** CUANDO se cocine una comida en un móvil, el sistema DEBERÁ descontar la despensa una sola vez y permitir deshacerlo desde cualquiera.
- **AC-60.7** SI el otro móvil tiene una versión anterior de la aplicación, ENTONCES el sistema DEBERÁ seguir compartiendo quién come en casa, y enviar el resto cuando se actualice.

**FOOD-R-52.** El sistema DEBERÁ permitir crear una familia y unir otros móviles con un código, mostrado también como QR.
- **AC-52.1** CUANDO se cree una familia o se una un móvil, el sistema DEBERÁ preguntar el nombre de quien lo usa, dejando elegir a alguien ya apuntado o escribir uno nuevo.
- **AC-52.7** MIENTRAS un móvil esté unido sin nombre, también tras actualizar la aplicación, el sistema DEBERÁ pedirlo al abrir «Casa».
- **AC-52.8** SI se escribe el nombre de alguien ya apuntado, ENTONCES el sistema DEBERÁ usar a esa persona sin duplicarla.
- **AC-52.9** El sistema DEBERÁ mostrar en «Familia» el nombre de la persona de cada móvil conectado, y en «Semana» un botón en cada comida de hoy en adelante para que quien usa el móvil marque si come en casa. Dirá «Yo como en casa» en la comida y «Yo ceno en casa» en la cena, y los demás textos de la cena hablarán de cenar.
- **AC-52.2** SI un móvil no tiene el código de la familia, ENTONCES el sistema NO DEBERÁ enviarle ni aceptarle ningún dato, aunque esté en el mismo wifi.
- **AC-52.3** El sistema DEBERÁ cifrar todo lo que envía entre móviles.
- **AC-52.4** CUANDO se cambie el código, el sistema DEBERÁ dejar de sincronizar con los móviles que tengan el anterior.
- **AC-52.5** SI llega un mensaje dañado, ENTONCES el sistema DEBERÁ descartarlo sin cambiar ningún dato.
- **AC-52.6** CUANDO se quiera unir un móvil sin dar permiso de cámara, el sistema DEBERÁ permitir escribir o pegar el código.

**FOOD-R-42.** CUANDO un plato de la semana se marque como cocinado, el sistema DEBERÁ ofrecer añadir la ración propia al diario.
- **AC-42.1** CUANDO se acepte, el sistema DEBERÁ registrar una ración editable en la comida o la cena de ese día.
- **AC-42.2** MIENTRAS esté activo «Solo comidas», el sistema NO DEBERÁ ofrecerlo.

### 5.11 Datos, privacidad y copias

**FOOD-R-43.** El sistema DEBERÁ funcionar por completo sin conexión y guardar los datos solo en el móvil.
- **AC-43.1** El sistema NO DEBERÁ conectarse a ninguna dirección fuera de la red local. La única excepción es la consulta de un código de barras a Open Food Facts (`FOOD-R-53`).
- **AC-43.2** El sistema NO DEBERÁ incluir anuncios, analítica ni identificadores de seguimiento.

**FOOD-R-44.** El sistema DEBERÁ permitir exportar todos los datos a un archivo y restaurarlos.
- **AC-44.1** CUANDO se exporte y se restaure en una instalación vacía, el sistema DEBERÁ recuperar todos los datos sin diferencias.
- **AC-44.2** CUANDO se vaya a exportar, el sistema DEBERÁ avisar de que el archivo contiene datos de salud sin cifrar.
- **AC-44.3** SI el archivo está dañado o es de una versión posterior, ENTONCES el sistema DEBERÁ rechazarlo sin tocar los datos actuales.
- **AC-44.4** CUANDO se vaya a restaurar sobre datos existentes, el sistema DEBERÁ pedir confirmación, porque los sustituye.
- **AC-44.5** El sistema DEBERÁ mostrar en el perfil la fecha de la última copia, o que no hay ninguna.

**FOOD-R-45.** El sistema DEBERÁ permitir borrar todos los datos personales.
- **AC-45.1** CUANDO se confirme, el sistema DEBERÁ volver a la pantalla de primer uso con solo el catálogo predefinido.

**FOOD-R-46.** CUANDO se actualice la aplicación, el sistema DEBERÁ conservar los datos personales y añadir las novedades del catálogo.
- **AC-46.1** CUANDO se actualice desde cualquier versión publicada, el sistema DEBERÁ mantener diario, pesos, menús propios y precios cambiados.

### 5.12 Uso, aspecto y rendimiento

**FOOD-R-47.** El sistema DEBERÁ permitir las tareas diarias con pocos toques.
- **AC-47.1** El sistema DEBERÁ permitir registrar un alimento reciente, con su última cantidad, en no más de 4 toques desde «Hoy».
- **AC-47.2** El sistema DEBERÁ permitir registrar el peso en no más de 3 toques desde «Hoy», sin contar las cifras.

**FOOD-R-48.** El sistema DEBERÁ usar un estilo propio inspirado en la referencia aprobada: modo oscuro, azul como color principal, tarjetas translúcidas, letra Plus Jakarta Sans, esquinas semirredondeadas e iconos redondeados.
- **AC-48.1** El sistema DEBERÁ arrancar en modo oscuro y permitir elegir claro, oscuro o el del móvil.
- **AC-48.2** El sistema DEBERÁ mostrar todos los textos en español, con coma decimal y fechas españolas.

**FOOD-R-49.** El sistema DEBERÁ ser accesible.
- **AC-49.1** El sistema DEBERÁ mantener un contraste mínimo de 4,5:1 en textos y zonas táctiles de al menos 48 dp.
- **AC-49.2** CUANDO la letra del móvil esté al 200 %, el sistema DEBERÁ mantener visibles todos los textos y acciones.
- **AC-49.3** El sistema DEBERÁ dar una etiqueta a cada control para el lector de pantalla.
- **AC-49.4** CUANDO se desplace el contenido de «Casa», el sistema DEBERÁ mantener una separación visible con sus pestañas.

**FOOD-R-50.** El sistema DEBERÁ responder con rapidez y fluidez en un móvil de gama media.
- **AC-50.1** El sistema DEBERÁ mostrar «Hoy» en menos de 1 segundo desde un arranque en frío, en la mediana de 10 arranques.
- **AC-50.2** CUANDO se recorra la lista de menús, el sistema DEBERÁ mantener el 95 % de los fotogramas por debajo de 16,7 ms.
- **AC-50.3** CUANDO se busque en el catálogo con 2.000 elementos, el sistema DEBERÁ mostrar resultados en menos de 100 ms.
- **AC-50.4** El sistema DEBERÁ cumplir estas cifras con un año de diario registrado.

**FOOD-R-51.** El sistema DEBERÁ poder instalarse desde el repositorio público en Android 8 o posterior.
- **AC-51.1** CUANDO se publique una versión, el repositorio DEBERÁ ofrecer un APK firmado, sus novedades y su suma de verificación.
- **AC-51.2** El repositorio DEBERÁ explicar en español cómo instalarla y qué datos guarda.

## 6. Recorridos

Cada recorrido tendrá al menos una prueba de integración de principio a fin.

| ID | Recorrido | Requisitos |
|---|---|---|
| `FOOD-S-01` | Primer uso con dieta: perfil, objetivo con fecha y pantalla «Hoy» | R-01 a R-10, R-12 |
| `FOOD-S-02` | Registrar un día: alimentos, menú, ejercicio, peso y calorías restantes | R-12, R-14, R-15, R-21, R-24, R-26 |
| `FOOD-S-03` | Guardar una comida del diario como menú, encontrarla en «Míos» y reutilizarla | R-16, R-17, R-31 a R-33 |
| `FOOD-S-04` | Pedir un plan demasiado rápido y elegir una alternativa segura | R-07, R-09 |
| `FOOD-S-05` | Varias semanas de registros, gráfica y ajuste del objetivo | R-03, R-11, R-13, R-19, R-22, R-23 |
| `FOOD-S-06` | Unir dos móviles, cambiar la asistencia en uno y verla en el otro | R-39 a R-41, R-52 |
| `FOOD-S-07` | Planificar la semana, ver qué falta, cocinar, descontar y registrar la ración | R-35 a R-38, R-40, R-42 |
| `FOOD-S-08` | Usar la aplicación solo para comidas | R-01, R-30, R-34, R-39, R-40 |
| `FOOD-S-09` | Crear alimento, ejercicio y menú propios, editarlos y comprobar que el diario no cambia | R-18, R-20, R-25, R-28, R-29, R-32 |
| `FOOD-S-10` | Exportar, borrar todo, restaurar y actualizar | R-43 a R-46 |
| `FOOD-S-11` | Anotar que falta un producto de casa, completar la lista de la compra, tachar y verlo en la despensa | R-38, R-56, R-57 |
| `FOOD-S-12` | Preparar dos platos para la misma comida, repartir a las personas, cocinar y descontar | R-37, R-38, R-40, R-59 |
| `FOOD-S-13` | Unir dos móviles con su despensa, poner nombre, y ver en uno lo que se añade y cocina en el otro | R-41, R-52, R-60, R-61 |

## 7. Restricciones del proyecto

- Sin servidor ni servicios de pago.
- Código en inglés; textos y documentación en español.
- Sin comentarios en el código y ningún archivo de código de más de 200 líneas.
- Desarrollo guiado por pruebas: 100 % de cobertura unitaria, pruebas de mutación y pruebas de integración.
- Sin datos personales reales en código, pruebas, ejemplos, capturas ni commits.
- Solo datos, letras e iconos cuya licencia permita redistribuirlos.

## 8. Preguntas y lecturas

| ID | Pregunta | Respuesta | Estado |
|---|---|---|---|
| `FOOD-Q-01` | ¿Cómo sabe quien cocina quién come en casa? | Por el wifi de casa (`FOOD-R-41`, `FOOD-R-52`) | Cerrada por Hugin, 2027-01-01 |

**Lecturas que he hecho de la petición, que se pueden cambiar**

| Punto | Lectura |
|---|---|
| «El doble de los que ya tiene» | Se suman 138 menús a los 69 actuales: 207 en total. El 2027-01-02 se añaden 43 para las dietas bajas en FODMAP y para déficit, y 40 para superávit: 290 |
| «Menú de superhábit» | Menús para superávit calórico: con más calorías, pero con proteína y fibra suficientes |
| «Un menú para cada uno de los casos el mismo día» | Varios platos en la misma comida, con un reparto propuesto según la dieta que se puede cambiar |
| «Dietas Foodmaps» | Dieta baja en FODMAP |
| «Sin carne» | Sin carne, pero puede llevar pescado. Para excluirlo está «Vegetariano» |
| Límites de `FOOD-R-54` y `FOOD-R-55` | Los de FODMAP son iguales o más bajos que los de las guías sanitarias citadas en el plan. Las proporciones de proteína y fibra son las que la UE exige para anunciar «alto contenido de proteínas» y «fuente de fibra». Los topes de calorías son una elección del proyecto |
| «Menú» | Un plato o combinación con cantidades por ración, no la planificación de un día entero |
| Lista de la compra | Al principio no se pidió. Hugin la pide el 2027-01-02, con los productos de droguería y perfumería (`FOOD-R-56`, `FOOD-R-57`) |
| Cantidad de los productos de casa | No se cuentan unidades: basta con saber si hay, queda poco o se ha acabado |
| Licencia | MIT, para que cualquiera pueda usar y modificar el código |
| Límites de `FOOD-R-07` y factores de actividad | Valores prudentes elegidos para el proyecto, no una norma clínica. Conviene que los revise un profesional antes de darles mucha difusión |

## 9. Cambios

| Versión | Fecha | Cambio |
|---|---|---|
| v0.1 | 2027-01-01 | Primera propuesta |
| v0.2 | 2027-01-01 | La asistencia se comparte por el wifi de casa (`FOOD-Q-01`): cambian R-41 y AC-43.1, se añade R-52 |
| v0.3 | 2027-01-01 | Lector de códigos de barras para la despensa con consulta a Open Food Facts, elegido por Hugin: se añade R-53 y cambia AC-43.1 |
| v0.4 | 2027-01-02 | Menús bajos en FODMAP y para déficit, pedidos por Hugin: se añaden R-54 y R-55 y cambian R-30 y R-33 |
| v0.5 | 2027-01-02 | Lista de la compra y productos de droguería y perfumería, pedidos por Hugin: se añaden R-56, R-57 y S-11, y cambia el alcance. Tras su primera prueba en un móvil, AC-40.4 (semanas de lunes a domingo) y AC-49.4 (margen bajo las pestañas) |
| v0.6 | 2027-01-02 | Menús para superávit y varios platos en la misma comida, pedidos por Hugin: se añaden R-58, R-59 y S-12, y cambian R-30 y R-33. Proteína en polvo en el catálogo: AC-27.3 |
| v0.7 | 2027-01-02 | Tras la prueba de Hugin con dos móviles: nombre obligatorio al unirse (R-52), despensa, compra y platos compartidos (R-60, cambia AC-41.5), tamaño de ración (R-61), calorías en la despensa (AC-35.2, AC-53.9) y enfoque del escáner (AC-53.10) |
| v0.8 | 2027-01-02 | El escáner lee el código en cualquier posición (AC-53.11), tras la prueba en un móvil real |
| v0.9 | 2027-01-02 | Al escanear se abre directamente la ficha del producto (AC-53.1, AC-53.4, AC-53.12, AC-53.13), con las calorías comprobadas (AC-53.14), corregible (AC-53.15) y con lectura de la tabla del envase (R-62), elegida por Hugin. Los textos de la cena hablan de cenar (AC-52.9) |
| v0.10 | 2027-01-02 | §2 deja de decir que no se comparten la despensa y la compra, que ya se comparten desde la v0.7 |
