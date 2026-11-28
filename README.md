# GestorCuadro

Sistema de gestión de trabajos para una tienda de cuadros decorativos, por consola y en Java puro.

- **Autores:** Santiago Sánchez Ramírez y Samuel Mejía
- **Materia:** Estructuras de Datos – Instituto Tecnológico Metropolitano (ITM)
- **Lenguaje:** Java, sin librerías externas y sin colecciones de `java.util`: todas las estructuras de datos están implementadas a mano.

---

## El problema

Una tienda vende cuadros decorativos personalizados: el cliente envía una imagen, elige el tamaño y la tienda fabrica y envía el cuadro. Cada mes la tienda recibe muchos pedidos (trabajos) y necesita:

- Registrar cada trabajo con los datos del cliente, el cuadro, el pago y el envío.
- Organizar los trabajos por mes.
- Buscar los trabajos de un cliente, que puede tener varios pedidos en el mismo mes o en meses distintos.
- Corregir o eliminar trabajos.
- Llevar los gastos del mes (publicidad, envíos y materiales) y saber cuánto se ganó.
- Deshacer la última operación si se cometió un error.

### Datos de un trabajo

| Campo | Obligatorio | Validación |
|---|---|---|
| Id | automático | lo asigna el sistema (1, 2, 3, ...) y nunca se repite |
| Nombre del cliente | sí | no vacío |
| Correo | sí | debe contener `@` y `.` |
| Celular | sí | exactamente 10 dígitos |
| Dirección, ciudad | sí | no vacíos |
| Tamaño del cuadro | sí | texto, ej. `40x60` |
| Imagen | sí | ruta, nombre de archivo o link |
| Fecha de entrega | sí | `dd/MM/aaaa`, debe ser una fecha real |
| Total a pagar | sí | mayor que 0 |
| Costo de materiales | sí | 0 o más |
| Transportadora | no | |
| Costo de envío | no | 0 o más (por defecto 0) |
| Fecha de pago | no | vacía = no pagado |
| Número de guía | no | |

---

## Estructuras de datos y para qué se usa cada una

Todas están en el paquete `estructuras`, son genéricas (`<T>`) y están hechas con nodos enlazados, sin arreglos.

| Estructura | Uso en el sistema | Por qué esta estructura |
|---|---|---|
| `ListaDoble<Mes>` | Lista de todos los meses | Permite recorrer los meses del más antiguo al más reciente y al revés (opción "Ver meses en orden inverso"), e insertar o eliminar en cualquier posición, que es lo que necesita deshacer "eliminar mes" para devolver el mes a su lugar. |
| `ListaSimple<Trabajo>` | Trabajos de cada mes | Solo se recorren hacia adelante; se inserta al final y se elimina por posición. |
| `Pila<Accion>` | Historial para deshacer la última acción | LIFO: la última acción hecha es la primera que se deshace. Esto garantiza que, al deshacer algo, todo lo que se hizo después ya se deshizo y el sistema está tal como quedó justo después de esa acción. |
| `Cola<Coincidencia>` | Resultados de buscar un trabajo por nombre | FIFO: las coincidencias se encolan en el orden en que se encuentran (mes por mes) y se muestran y numeran en ese mismo orden. |

### Operaciones implementadas

- **`ListaSimple<T>` y `ListaDoble<T>`:** `insertarAlFinal`, `insertarEn(posicion, dato)`, `eliminarEn(posicion)`, `obtener(posicion)`, `indiceDe(dato)` (por referencia, -1 si no está), `tamanio`, `estaVacia`. Solo `ListaDoble` tiene además `obtenerDesdeFinal(posicion)` para el recorrido inverso.
- **`Pila<T>`:** `apilar`, `desapilar`, `verCima`, `estaVacia`, `tamanio`.
- **`Cola<T>`:** `encolar`, `desencolar`, `verFrente`, `estaVacia`, `tamanio`.

Casos borde que se manejan: estructura vacía, un solo elemento, eliminar el primero, eliminar el último y posición inválida (las listas lanzan `IndexOutOfBoundsException`; la pila y la cola devuelven `null` cuando están vacías).

### Cómo se deshace cada acción

| Acción | Lo que se guarda en la pila | Cómo se deshace |
|---|---|---|
| Registrar trabajo | mes y trabajo | se quita ese trabajo de su mes |
| Eliminar trabajo | mes, trabajo y su posición | se reinserta en la misma posición |
| Modificar trabajo | trabajo y una copia de sus datos anteriores | el trabajo recupera los datos de la copia |
| Agregar mes | mes | se quita el mes de la lista |
| Eliminar mes | mes y su posición | se reinserta en la misma posición, con todos sus trabajos |
| Agregar publicidad | mes y monto | se resta el mismo monto |

Deshacer no se apila a sí mismo (no hay "rehacer").

---

## Paquetes y clases

```
src/
├── Main.java                   Menú por consola: lee, valida e imprime
│
├── estructuras/                Estructuras de datos genéricas, hechas a mano
│   ├── Nodo<T>                 dato + siguiente
│   ├── NodoDoble<T>            dato + siguiente + anterior
│   ├── ListaSimple<T>          usa Nodo<T>
│   ├── ListaDoble<T>           usa NodoDoble<T>
│   ├── Pila<T>                 usa Nodo<T>  (LIFO)
│   └── Cola<T>                 usa Nodo<T>  (FIFO)
│
├── modelo/                     Entidades del negocio
│   ├── Trabajo                 datos del pedido, validaciones, copiar(), restaurarDesde()
│   ├── Mes                     nombre, ListaSimple<Trabajo>, publicidad y cálculos
│   ├── TipoAccion (enum)       REGISTRAR_TRABAJO, ELIMINAR_TRABAJO, MODIFICAR_TRABAJO,
│   │                           AGREGAR_MES, ELIMINAR_MES, AGREGAR_PUBLICIDAD
│   ├── Accion                  lo necesario para deshacer una operación
│   └── Coincidencia            (mes, trabajo, posición) de un resultado de búsqueda
│
├── logica/
│   └── Sistema                 toda la lógica: ListaDoble<Mes>, Pila<Accion>,
│                               CRUD, búsqueda (devuelve Cola<Coincidencia>) y deshacer
│
└── pruebas/                    Pruebas automáticas (imprimen PASA / FALLA)
    ├── PruebaEstructuras
    ├── PruebaModelo
    └── PruebaSistema
```

Relación entre las clases:

```
Main ──usa──> Sistema
                ├── ListaDoble<Mes> meses
                │        └── Mes
                │             └── ListaSimple<Trabajo> trabajos
                │                      └── Trabajo
                ├── Pila<Accion> historial
                │        └── Accion ──> TipoAccion, Mes, Trabajo (y copia anterior)
                └── buscarTrabajosPorNombre() ──> Cola<Coincidencia>
                                                       └── Coincidencia ──> Mes, Trabajo
```

`Main` no hace cálculos ni cambia datos directamente: solo pide la información, se la pasa a `Sistema` y muestra el resultado. `Sistema` no lee del teclado ni imprime.

---

## Funcionalidades del menú

```
===== CUADROS DECORATIVOS =====
1. Agregar mes
2. Registrar trabajo
3. Consultar mes
4. Consultar trabajo (por nombre)
5. Modificar trabajo
6. Eliminar trabajo
7. Agregar gasto de publicidad
8. Calcular mes
9. Eliminar mes
10. Ver meses (orden inverso)
11. Deshacer última acción
0. Salir
```

| Opción | Qué hace |
|---|---|
| 1. Agregar mes | Crea un mes (ej. "Enero 2027"). No se permiten dos meses con el mismo nombre, sin importar mayúsculas. |
| 2. Registrar trabajo | Se elige el mes de una lista numerada y se piden los datos del trabajo. El sistema le asigna un id. |
| 3. Consultar mes | Muestra todos los trabajos del mes con toda su información. |
| 4. Consultar trabajo | Busca por nombre en todos los meses, sin importar mayúsculas ni tildes ("perez" encuentra "Juan Pérez"), y muestra cada coincidencia con su mes e id. |
| 5. Modificar trabajo | Busca por nombre, se elige la coincidencia y se muestra cada campo con su valor actual entre corchetes: Enter lo deja igual. En los campos opcionales, `-` los deja vacíos. Al final se confirma. |
| 6. Eliminar trabajo | Busca por nombre, se elige la coincidencia y se confirma. Solo se elimina esa ocurrencia, aunque haya otros trabajos con el mismo nombre. |
| 7. Agregar gasto de publicidad | Suma un monto (mayor que 0) a la publicidad del mes. |
| 8. Calcular mes | Muestra publicidad, envíos, materiales, gastos totales, ingresos y ganancia, en pesos colombianos (ej. `$1.250.000`). |
| 9. Eliminar mes | Pide confirmación indicando cuántos trabajos tiene el mes. |
| 10. Ver meses (orden inverso) | Lista los meses del más reciente al más antiguo, recorriendo la lista doble hacia atrás. |
| 11. Deshacer última acción | Revierte la última operación que cambió datos y dice cuál fue (ej. "Se deshizo: eliminar trabajo de Juan Pérez (Enero 2027)"). |

Otros detalles:

- **Validación:** toda entrada se valida y, si está mal, se explica el error y se vuelve a preguntar. El programa no se cae por una entrada incorrecta: letras donde va un número, fechas inexistentes como `31/02/2027`, opciones fuera de rango o campos obligatorios vacíos.
- **Cancelar un formulario:** al registrar o modificar un trabajo, escribir `cancelar` en cualquier campo sale sin guardar nada.
- **Datos de ejemplo:** al iniciar, el programa pregunta si se cargan datos de ejemplo: 3 meses con trabajos variados, incluido un cliente que se repite en el mismo mes y en otro mes. Estos datos son el punto de partida y no se pueden deshacer.
- **Cálculos siempre al día:** los totales del mes se calculan recorriendo sus trabajos cada vez que se piden, así siempre cuadran aunque se modifique o elimine un trabajo.

---

## Cómo compilar y ejecutar

Requisito: JDK instalado (probado con JDK 21). Los comandos se ejecutan desde la carpeta raíz del proyecto.

### Compilar

Git Bash, Linux o macOS:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

PowerShell (Windows):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
```

### Ejecutar el programa

```bash
java -cp out Main
```

### Ejecutar las pruebas

```bash
java -cp out pruebas.PruebaEstructuras
java -cp out pruebas.PruebaModelo
java -cp out pruebas.PruebaSistema
```

Cada clase imprime `[PASA]` o `[FALLA]` por cada prueba y al final un resumen con cuántas pasaron y cuántas fallaron.

| Clase | Qué prueba |
|---|---|
| `PruebaEstructuras` | Cada operación de las cuatro estructuras, incluidos los casos borde, y que los enlaces de la lista doble queden bien en ambos sentidos. |
| `PruebaModelo` | Formato de dinero y fechas, validaciones, que `copiar()` cree una copia independiente, `restaurarDesde()`, la publicidad y los cálculos del mes. |
| `PruebaSistema` | Meses sin nombres repetidos, búsqueda con clientes repetidos (sin importar mayúsculas ni tildes), eliminar solo una ocurrencia, modificar sin cambiar el id y deshacer cada tipo de acción, incluida una cadena completa que deja el sistema exactamente como estaba. |
