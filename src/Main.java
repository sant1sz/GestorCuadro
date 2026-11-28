import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import estructuras.Cola;
import logica.Sistema;
import modelo.Coincidencia;
import modelo.Mes;
import modelo.Trabajo;

/**
 * Menú por consola del sistema de la tienda de cuadros decorativos.
 *
 * Main SOLO pide datos e imprime resultados. Todos los cambios y cálculos
 * los hace Sistema (y Mes / Trabajo).
 *
 * Reglas de lectura:
 * - Hay un solo Scanner y siempre se lee la línea completa con nextLine().
 *   Así no aparece el problema de nextInt() / nextDouble(), que dejan el
 *   "Enter" en el buffer y hacen que la siguiente lectura llegue vacía.
 * - Cada método leerXxx repite la pregunta hasta que el dato sea válido
 *   y explica qué estuvo mal. Los números se convierten dentro de un
 *   try/catch, así una letra donde va un número nunca tumba el programa.
 */
public class Main {

    private static final String LINEA = "==================================================";
    private static final String LINEA_FINA = "--------------------------------------------------";

    // Único Scanner del programa (ver crearScanner)
    private static Scanner teclado = crearScanner();

    // Toda la lógica del negocio
    private static Sistema sistema = new Sistema();

    // Palabra que, escrita en cualquier campo de un formulario, lo cancela
    private static final String PALABRA_CANCELAR = "cancelar";

    // true mientras se llena el formulario de registrar o modificar trabajo.
    // Solo en ese momento la palabra "cancelar" tiene efecto.
    private static boolean enFormulario = false;

    /**
     * Excepción propia para salir del formulario en cualquier campo.
     * Cómo funciona:
     * 1. preguntar() la lanza si el usuario escribe "cancelar" estando
     *    dentro de un formulario.
     * 2. Java abandona en ese instante todos los métodos de lectura que
     *    estaban en curso (no hay que revisar campo por campo).
     * 3. La opción que abrió el formulario la atrapa con catch, avisa y
     *    vuelve al menú. Como Sistema todavía no recibió nada, no se guarda
     *    ningún dato ni se apila ninguna acción.
     */
    private static class FormularioCancelado extends RuntimeException {
        // Número de versión que Java pide a las clases de excepción
        private static final long serialVersionUID = 1L;
    }

    // =====================================================================
    // PROGRAMA PRINCIPAL
    // =====================================================================

    public static void main(String[] args) {
        System.out.println(LINEA);
        System.out.println("   SISTEMA DE GESTION - CUADROS DECORATIVOS");
        System.out.println(LINEA);
        if (confirmar("¿Cargar datos de ejemplo?")) {
            cargarDatosDeEjemplo();
            System.out.println("  Se cargaron 3 meses con trabajos de ejemplo.");
        }

        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Elija una opción", 0, 11);
            // Red de seguridad: si algo inesperado falla dentro de una opción,
            // se avisa y se vuelve al menú en lugar de cerrar el programa.
            try {
                switch (opcion) {
                    case 1:
                        opcionAgregarMes();
                        break;
                    case 2:
                        opcionRegistrarTrabajo();
                        break;
                    case 3:
                        opcionConsultarMes();
                        break;
                    case 4:
                        opcionConsultarTrabajo();
                        break;
                    case 5:
                        opcionModificarTrabajo();
                        break;
                    case 6:
                        opcionEliminarTrabajo();
                        break;
                    case 7:
                        opcionAgregarPublicidad();
                        break;
                    case 8:
                        opcionCalcularMes();
                        break;
                    case 9:
                        opcionEliminarMes();
                        break;
                    case 10:
                        opcionVerMesesInverso();
                        break;
                    case 11:
                        opcionDeshacer();
                        break;
                    case 0:
                        System.out.println();
                        System.out.println("  ¡Hasta luego!");
                        break;
                    default:
                        // No pasa nunca: leerEntero ya limita la opción de 0 a 11
                        break;
                }
            } catch (RuntimeException e) {
                System.out.println("  >> Ocurrió un error inesperado: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println(LINEA);
        System.out.println("===== CUADROS DECORATIVOS =====");
        System.out.println("1. Agregar mes");
        System.out.println("2. Registrar trabajo");
        System.out.println("3. Consultar mes");
        System.out.println("4. Consultar trabajo (por nombre)");
        System.out.println("5. Modificar trabajo");
        System.out.println("6. Eliminar trabajo");
        System.out.println("7. Agregar gasto de publicidad");
        System.out.println("8. Calcular mes");
        System.out.println("9. Eliminar mes");
        System.out.println("10. Ver meses (orden inverso)");
        System.out.println("11. Deshacer última acción");
        System.out.println("0. Salir");
        System.out.println(LINEA);
    }

    // =====================================================================
    // OPCIONES DEL MENÚ (una por opción)
    // =====================================================================

    /**
     * 1. Pide el nombre y le pide a Sistema crear el mes.
     * Sistema no deja repetir nombres (sin importar mayúsculas).
     */
    private static void opcionAgregarMes() {
        titulo("AGREGAR MES");
        String nombre = leerTextoObligatorio("Nombre del mes (ej. Enero 2027)");
        if (sistema.agregarMes(nombre)) {
            System.out.println("  Mes \"" + nombre + "\" agregado.");
        } else {
            Mes existente = sistema.buscarMes(nombre);
            System.out.println("  >> Ya existe el mes \"" + existente.getNombre()
                    + "\". No se permiten dos meses con el mismo nombre.");
        }
    }

    /**
     * 2. Se elige el mes, se piden los datos y Sistema lo registra
     * (le asigna el id).
     */
    private static void opcionRegistrarTrabajo() {
        titulo("REGISTRAR TRABAJO");
        Mes mes = elegirMes();
        if (mes == null) {
            return;
        }
        System.out.println();
        System.out.println("  Datos del trabajo para " + mes.getNombre() + ":");
        System.out.println("  (Escriba '" + PALABRA_CANCELAR + "' en cualquier campo para salir sin guardar.)");

        // Se leen todos los datos; si en algún campo escribe "cancelar",
        // se salta al catch y no se registra nada.
        Trabajo nuevo;
        enFormulario = true;
        try {
            nuevo = leerDatosTrabajo();
        } catch (FormularioCancelado e) {
            System.out.println();
            System.out.println("  Registro cancelado. No se guardó nada.");
            return;
        } finally {
            // finally se ejecuta siempre (haya cancelado o no)
            enFormulario = false;
        }

        if (sistema.registrarTrabajo(mes, nuevo)) {
            System.out.println();
            System.out.println("  Trabajo registrado con id #" + nuevo.getId() + " en " + mes.getNombre() + ".");
        } else {
            System.out.println("  >> No se pudo registrar el trabajo.");
        }
    }

    /**
     * 3. Muestra todos los trabajos de un mes con toda su información.
     */
    private static void opcionConsultarMes() {
        titulo("CONSULTAR MES");
        Mes mes = elegirMes();
        if (mes == null) {
            return;
        }
        System.out.println();
        System.out.println("  " + mes.getNombre() + " - " + mes.cantidadTrabajos() + " trabajo(s) - publicidad: "
                + Trabajo.formatearDinero(mes.getGastoPublicidad()));
        if (mes.cantidadTrabajos() == 0) {
            System.out.println("  Este mes no tiene trabajos registrados.");
            return;
        }
        for (int i = 0; i < mes.cantidadTrabajos(); i++) {
            System.out.println(LINEA_FINA);
            System.out.println(mes.getTrabajos().obtener(i));
        }
        System.out.println(LINEA_FINA);
    }

    /**
     * 4. Busca por nombre en todos los meses y muestra cada coincidencia
     * con toda su información.
     */
    private static void opcionConsultarTrabajo() {
        titulo("CONSULTAR TRABAJO");
        Cola<Coincidencia> resultados = buscarCoincidencias();
        if (resultados == null) {
            return;
        }
        mostrarCoincidencias(resultados, true);
    }

    /**
     * 5. Busca, el usuario elige cuál, se muestra cada campo con su valor
     * actual y Enter lo deja igual. Al final se confirma y Sistema guarda
     * el cambio (y la copia para poder deshacerlo).
     */
    private static void opcionModificarTrabajo() {
        titulo("MODIFICAR TRABAJO");
        Coincidencia elegida = elegirCoincidencia("modificar");
        if (elegida == null) {
            return;
        }
        Trabajo actual = elegida.getTrabajo();
        System.out.println();
        System.out.println(actual);
        System.out.println();
        System.out.println("  Escriba el nuevo valor o presione Enter para dejarlo igual.");
        System.out.println("  En los campos opcionales, escriba - para dejarlos vacíos.");
        System.out.println("  (Escriba '" + PALABRA_CANCELAR + "' en cualquier campo para salir sin guardar.)");

        // Se leen los cambios; si en algún campo escribe "cancelar", se salta
        // al catch y el trabajo queda como estaba.
        Trabajo datos;
        enFormulario = true;
        try {
            datos = leerCambios(actual);
        } catch (FormularioCancelado e) {
            System.out.println();
            System.out.println("  Modificación cancelada. El trabajo no cambió.");
            return;
        } finally {
            enFormulario = false;
        }

        // Si no cambió nada, no se guarda (así no queda una acción inútil en el historial)
        if (datos.toString().equals(actual.toString())) {
            System.out.println();
            System.out.println("  No se cambió ningún dato.");
            return;
        }

        System.out.println();
        System.out.println("  Así quedaría el trabajo:");
        System.out.println(datos);
        System.out.println();
        if (!confirmar("¿Guardar los cambios?")) {
            System.out.println("  Cambios descartados.");
            return;
        }
        if (sistema.modificarTrabajo(elegida, datos)) {
            System.out.println("  Trabajo #" + actual.getId() + " modificado.");
        } else {
            System.out.println("  >> No se pudo modificar: el trabajo ya no existe.");
        }
    }

    /**
     * 6. Busca, el usuario elige cuál y confirma. Sistema elimina SOLO esa
     * ocurrencia.
     */
    private static void opcionEliminarTrabajo() {
        titulo("ELIMINAR TRABAJO");
        Coincidencia elegida = elegirCoincidencia("eliminar");
        if (elegida == null) {
            return;
        }
        Trabajo t = elegida.getTrabajo();
        System.out.println();
        System.out.println(t);
        System.out.println();
        if (!confirmar("¿Seguro que desea eliminar el trabajo #" + t.getId() + " de " + t.getNombre()
                + " (" + elegida.getMes().getNombre() + ")?")) {
            System.out.println("  No se eliminó nada.");
            return;
        }
        if (sistema.eliminarTrabajo(elegida)) {
            System.out.println("  Trabajo eliminado. (Puede recuperarlo con la opción 11 - Deshacer.)");
        } else {
            System.out.println("  >> No se pudo eliminar: el trabajo ya no existe.");
        }
    }

    /**
     * 7. Suma un gasto de publicidad a un mes (debe ser mayor que 0).
     */
    private static void opcionAgregarPublicidad() {
        titulo("AGREGAR GASTO DE PUBLICIDAD");
        Mes mes = elegirMes();
        if (mes == null) {
            return;
        }
        System.out.println("  Publicidad actual de " + mes.getNombre() + ": "
                + Trabajo.formatearDinero(mes.getGastoPublicidad()));
        double monto = leerDouble("Monto a agregar", 1);
        if (sistema.agregarGastoPublicidad(mes, monto)) {
            System.out.println("  Se agregaron " + Trabajo.formatearDinero(monto)
                    + ". Publicidad total del mes: " + Trabajo.formatearDinero(mes.getGastoPublicidad()));
        } else {
            System.out.println("  >> No se pudo agregar el gasto.");
        }
    }

    /**
     * 8. Muestra los totales del mes. Los calcula Mes recorriendo sus trabajos.
     */
    private static void opcionCalcularMes() {
        titulo("CALCULAR MES");
        Mes mes = elegirMes();
        if (mes == null) {
            return;
        }
        System.out.println();
        System.out.println("  RESUMEN DE " + mes.getNombre().toUpperCase() + " (" + mes.cantidadTrabajos()
                + " trabajo(s))");
        System.out.println("  " + LINEA_FINA.substring(0, 36));
        imprimirFila("Publicidad:", mes.getGastoPublicidad());
        imprimirFila("Envíos:", mes.calcularGastoEnvios());
        imprimirFila("Materiales:", mes.calcularGastoMateriales());
        System.out.println("  " + LINEA_FINA.substring(0, 36));
        imprimirFila("Gastos totales:", mes.calcularGastosTotales());
        imprimirFila("Ingresos:", mes.calcularIngresos());
        System.out.println("  " + LINEA_FINA.substring(0, 36));
        imprimirFila("Ganancia:", mes.calcularGanancia());
        if (mes.calcularGanancia() < 0) {
            System.out.println("  (Este mes hubo pérdida.)");
        }
    }

    /**
     * 9. Elimina un mes con todos sus trabajos, previa confirmación.
     */
    private static void opcionEliminarMes() {
        titulo("ELIMINAR MES");
        Mes mes = elegirMes();
        if (mes == null) {
            return;
        }
        if (!confirmar("El mes " + mes.getNombre() + " tiene " + mes.cantidadTrabajos()
                + " trabajo(s). ¿Seguro que desea eliminarlo?")) {
            System.out.println("  No se eliminó nada.");
            return;
        }
        if (sistema.eliminarMes(mes)) {
            System.out.println("  Mes " + mes.getNombre() + " eliminado. (Puede recuperarlo con la opción 11 - Deshacer.)");
        } else {
            System.out.println("  >> No se pudo eliminar el mes.");
        }
    }

    /**
     * 10. Lista los meses del más reciente al más antiguo, recorriendo la
     * lista doble hacia atrás.
     */
    private static void opcionVerMesesInverso() {
        titulo("MESES (DEL MÁS RECIENTE AL MÁS ANTIGUO)");
        if (sistema.cantidadMeses() == 0) {
            System.out.println("  No hay meses creados. Primero agregue un mes (opción 1).");
            return;
        }
        for (int i = 0; i < sistema.cantidadMeses(); i++) {
            Mes mes = sistema.obtenerMesDesdeFinal(i);
            System.out.println("  " + (i + 1) + ". " + mes.getNombre() + " (" + mes.cantidadTrabajos()
                    + " trabajo(s))");
        }
    }

    /**
     * 11. Deshace la última acción (la cima de la pila del historial).
     */
    private static void opcionDeshacer() {
        titulo("DESHACER ÚLTIMA ACCIÓN");
        if (!sistema.hayAccionesParaDeshacer()) {
            System.out.println("  No hay acciones para deshacer.");
            return;
        }
        System.out.println("  " + sistema.deshacer());
    }

    // =====================================================================
    // AUXILIARES DE LAS OPCIONES
    // =====================================================================

    /**
     * Imprime un título de sección entre líneas.
     */
    private static void titulo(String texto) {
        System.out.println();
        System.out.println(LINEA_FINA);
        System.out.println("  " + texto);
        System.out.println(LINEA_FINA);
    }

    /**
     * Imprime una fila del resumen: la etiqueta a la izquierda y el valor
     * alineado a la derecha, para que todas las cifras queden en columna.
     */
    private static void imprimirFila(String etiqueta, double valor) {
        System.out.println("  " + rellenarDerecha(etiqueta, 18)
                + rellenarIzquierda(Trabajo.formatearDinero(valor), 18));
    }

    // Agrega espacios a la derecha hasta llegar al ancho (alinea a la izquierda)
    private static String rellenarDerecha(String texto, int ancho) {
        String resultado = texto;
        while (resultado.length() < ancho) {
            resultado = resultado + " ";
        }
        return resultado;
    }

    // Agrega espacios a la izquierda hasta llegar al ancho (alinea a la derecha)
    private static String rellenarIzquierda(String texto, int ancho) {
        String resultado = texto;
        while (resultado.length() < ancho) {
            resultado = " " + resultado;
        }
        return resultado;
    }

    /**
     * Pide todos los datos de un trabajo nuevo y lo crea.
     * Cada dato se valida al leerlo, así el constructor de Trabajo nunca
     * recibe algo inválido.
     */
    private static Trabajo leerDatosTrabajo() {
        String nombre = leerTextoObligatorio("Nombre del cliente");
        String correo = leerCorreo("Correo");
        String celular = leerCelular("Celular (10 dígitos)");
        String direccion = leerTextoObligatorio("Dirección");
        String ciudad = leerTextoObligatorio("Ciudad");
        String tamanio = leerTextoObligatorio("Tamaño del cuadro (ej. 40x60)");
        String imagen = leerTextoObligatorio("Imagen (ruta, archivo o link)");
        LocalDate fechaEntrega = leerFecha("Fecha de entrega");
        double totalPagar = leerDouble("Total a pagar", 1);
        double costoMateriales = leerDouble("Costo de materiales", 0);

        Trabajo t = new Trabajo(nombre, correo, celular, direccion, ciudad, tamanio, imagen,
                fechaEntrega, totalPagar, costoMateriales);

        System.out.println("  -- Datos opcionales (Enter para omitirlos) --");
        t.setTransportadora(leerTextoOpcional("Transportadora"));
        t.setCostoEnvio(editarDouble("Costo de envío", 0, 0));
        t.setFechaPago(leerFechaOpcional("Fecha de pago"));
        t.setGuia(leerTextoOpcional("Número de guía"));
        return t;
    }

    /**
     * Pide cada campo mostrando su valor actual y devuelve un Trabajo NUEVO
     * con el resultado (el original no se toca aquí; lo cambia Sistema).
     * Se parte de una copia del actual: lo que el usuario deja en blanco
     * conserva el valor que ya tenía.
     */
    private static Trabajo leerCambios(Trabajo actual) {
        Trabajo datos = actual.copiar();
        datos.setNombre(editarTexto("Nombre", actual.getNombre()));
        datos.setCorreo(editarCorreo("Correo", actual.getCorreo()));
        datos.setCelular(editarCelular("Celular", actual.getCelular()));
        datos.setDireccion(editarTexto("Dirección", actual.getDireccion()));
        datos.setCiudad(editarTexto("Ciudad", actual.getCiudad()));
        datos.setTamanioCuadro(editarTexto("Tamaño del cuadro", actual.getTamanioCuadro()));
        datos.setImagen(editarTexto("Imagen", actual.getImagen()));
        datos.setFechaEntrega(editarFecha("Fecha de entrega", actual.getFechaEntrega()));
        datos.setTotalPagar(editarDouble("Total a pagar", actual.getTotalPagar(), 1));
        datos.setCostoMateriales(editarDouble("Costo de materiales", actual.getCostoMateriales(), 0));
        datos.setTransportadora(editarOpcional("Transportadora", actual.getTransportadora()));
        datos.setCostoEnvio(editarDouble("Costo de envío", actual.getCostoEnvio(), 0));
        datos.setFechaPago(editarFechaPago(actual.getFechaPago()));
        datos.setGuia(editarOpcional("Guía", actual.getGuia()));
        return datos;
    }

    /**
     * Pide un nombre y busca en todos los meses.
     * Devuelve la cola de coincidencias, o null si no hay meses o no se
     * encontró nada (en ese caso ya avisó al usuario).
     */
    private static Cola<Coincidencia> buscarCoincidencias() {
        if (sistema.cantidadMeses() == 0) {
            System.out.println("  No hay meses creados. Primero agregue un mes (opción 1).");
            return null;
        }
        String nombre = leerTextoObligatorio("Nombre del cliente a buscar");
        Cola<Coincidencia> resultados = sistema.buscarTrabajosPorNombre(nombre);
        if (resultados.estaVacia()) {
            System.out.println("  No se encontraron trabajos con el nombre \"" + nombre.trim() + "\".");
            return null;
        }
        System.out.println();
        System.out.println("  Se encontraron " + resultados.tamanio() + " trabajo(s):");
        return resultados;
    }

    /**
     * Muestra las coincidencias numeradas (1, 2, 3...) en el orden de la cola.
     * Para no perderlas: se desencola cada una, se imprime y se vuelve a
     * encolar al final. Después de dar la vuelta completa la cola queda
     * igual que al principio.
     */
    private static void mostrarCoincidencias(Cola<Coincidencia> cola, boolean conDetalle) {
        int cantidad = cola.tamanio();
        for (int i = 1; i <= cantidad; i++) {
            Coincidencia c = cola.desencolar();
            if (conDetalle) {
                System.out.println(LINEA_FINA);
            }
            System.out.println("  " + i + ". " + c);
            if (conDetalle) {
                System.out.println(c.getTrabajo());
            }
            cola.encolar(c);
        }
        if (conDetalle) {
            System.out.println(LINEA_FINA);
        }
    }

    /**
     * Busca, muestra las coincidencias y deja elegir una (0 = cancelar).
     * Para tomar la número n se desencola n veces: la última que sale es la
     * elegida (la cola entrega en el mismo orden en que se mostraron).
     */
    private static Coincidencia elegirCoincidencia(String accion) {
        Cola<Coincidencia> resultados = buscarCoincidencias();
        if (resultados == null) {
            return null;
        }
        mostrarCoincidencias(resultados, false);
        System.out.println("  0. Cancelar");
        int numero = leerEntero("Número del trabajo a " + accion, 0, resultados.tamanio());
        if (numero == 0) {
            System.out.println("  Operación cancelada.");
            return null;
        }
        Coincidencia elegida = null;
        for (int i = 1; i <= numero; i++) {
            elegida = resultados.desencolar();
        }
        return elegida;
    }

    /**
     * Lista los meses numerados y deja elegir uno (0 = cancelar).
     * Si no hay meses, avisa y devuelve null (la opción vuelve al menú).
     */
    private static Mes elegirMes() {
        int cantidad = sistema.cantidadMeses();
        if (cantidad == 0) {
            System.out.println("  No hay meses creados. Primero agregue un mes (opción 1).");
            return null;
        }
        System.out.println("  Meses disponibles:");
        for (int i = 0; i < cantidad; i++) {
            Mes mes = sistema.obtenerMes(i);
            System.out.println("    " + (i + 1) + ". " + mes.getNombre() + " (" + mes.cantidadTrabajos()
                    + " trabajo(s))");
        }
        System.out.println("    0. Cancelar");
        int numero = leerEntero("Número del mes", 0, cantidad);
        if (numero == 0) {
            System.out.println("  Operación cancelada.");
            return null;
        }
        return sistema.obtenerMes(numero - 1);
    }

    // =====================================================================
    // LECTURA DE DATOS (todas repiten hasta que el dato sea válido)
    // =====================================================================

    /**
     * Crea el Scanner leyendo con la MISMA codificación que usa la consola
     * para mostrar texto (propiedad "stdout.encoding" de Java 19 en adelante).
     * Sin esto, en la consola de Windows las tildes y la ñ que escribe el
     * usuario llegarían dañadas (por ejemplo "P?rez").
     * Si la propiedad no existe o no sirve, se usa el Scanner normal.
     */
    private static Scanner crearScanner() {
        String codificacion = System.getProperty("stdout.encoding");
        if (codificacion == null) {
            return new Scanner(System.in);
        }
        try {
            return new Scanner(System.in, codificacion);
        } catch (IllegalArgumentException e) {
            return new Scanner(System.in);
        }
    }

    /**
     * Lee una línea completa. Si ya no hay más entrada (por ejemplo, se
     * cerró la consola o se acabó el archivo redirigido), termina el
     * programa de forma ordenada en vez de lanzar una excepción.
     */
    private static String leerLinea() {
        if (!teclado.hasNextLine()) {
            System.out.println();
            System.out.println("  No hay más entrada. El programa termina.");
            System.exit(0);
        }
        return teclado.nextLine();
    }

    /**
     * Muestra la pregunta y devuelve lo que se escribió (sin validar).
     * Si se está llenando un formulario y el usuario escribe "cancelar"
     * (sin importar mayúsculas ni espacios), lanza FormularioCancelado.
     */
    private static String preguntar(String pregunta) {
        System.out.print("  " + pregunta + ": ");
        String texto = leerLinea();
        if (enFormulario && texto.trim().equalsIgnoreCase(PALABRA_CANCELAR)) {
            throw new FormularioCancelado();
        }
        return texto;
    }

    // Muestra un mensaje de error con un formato fijo
    private static void error(String mensaje) {
        System.out.println("  >> " + mensaje);
    }

    /**
     * Texto que no puede quedar vacío (los espacios solos no cuentan).
     */
    private static String leerTextoObligatorio(String pregunta) {
        while (true) {
            String texto = preguntar(pregunta);
            if (Trabajo.esTextoValido(texto)) {
                return texto.trim();
            }
            error("Este campo es obligatorio, no puede quedar vacío.");
        }
    }

    /**
     * Texto que se puede dejar vacío con Enter. Devuelve "" si se omite.
     */
    private static String leerTextoOpcional(String pregunta) {
        return preguntar(pregunta).trim();
    }

    /**
     * Correo obligatorio que debe tener '@' y '.'.
     */
    private static String leerCorreo(String pregunta) {
        while (true) {
            String texto = preguntar(pregunta).trim();
            if (Trabajo.esCorreoValido(texto)) {
                return texto;
            }
            if (texto.isEmpty()) {
                error("Este campo es obligatorio, no puede quedar vacío.");
            } else {
                error("\"" + texto + "\" no es un correo válido: debe contener '@' y '.' (ej. ana@correo.com).");
            }
        }
    }

    /**
     * Celular obligatorio de exactamente 10 dígitos.
     */
    private static String leerCelular(String pregunta) {
        while (true) {
            String texto = preguntar(pregunta).trim();
            if (Trabajo.esCelularValido(texto)) {
                return texto;
            }
            if (texto.isEmpty()) {
                error("Este campo es obligatorio, no puede quedar vacío.");
            } else {
                error("\"" + texto + "\" no es válido: el celular debe tener exactamente 10 dígitos, sin espacios ni guiones.");
            }
        }
    }

    /**
     * Número entero entre min y max (incluidos). Se usa para el menú y para
     * elegir mes o coincidencia.
     * Integer.parseInt lanza NumberFormatException si el texto no es un
     * número; se atrapa con try/catch y se vuelve a preguntar.
     */
    private static int leerEntero(String pregunta, int min, int max) {
        while (true) {
            String texto = preguntar(pregunta).trim();
            try {
                int numero = Integer.parseInt(texto);
                if (numero >= min && numero <= max) {
                    return numero;
                }
                error("La opción " + numero + " no existe. Escriba un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                if (texto.isEmpty()) {
                    error("No escribió nada. Escriba un número entre " + min + " y " + max + ".");
                } else {
                    error("\"" + texto + "\" no es un número. Escriba un número entre " + min + " y " + max + ".");
                }
            }
        }
    }

    /**
     * Número decimal mayor o igual que min. Para los valores que deben ser
     * mayores que 0 (total a pagar, publicidad) se usa min = 1, porque en
     * pesos el valor mínimo con sentido es $1.
     */
    private static double leerDouble(String pregunta, double min) {
        while (true) {
            String texto = preguntar(pregunta).trim();
            String problema = revisarNumero(texto, min);
            if (problema == null) {
                return Double.parseDouble(texto);
            }
            error(problema);
        }
    }

    /**
     * Revisa si un texto es un número válido y >= min.
     * Devuelve null si está bien, o el mensaje que explica el problema.
     */
    private static String revisarNumero(String texto, double min) {
        if (texto.isEmpty()) {
            return "No escribió nada. Escriba un número (ej. 150000).";
        }
        double valor;
        try {
            valor = Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return "\"" + texto + "\" no es un número. Escriba solo dígitos, sin $ ni puntos de miles (ej. 150000).";
        }
        // parseDouble acepta "NaN" e "Infinity": no son montos válidos
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            return "\"" + texto + "\" no es un número válido. Escriba un monto (ej. 150000).";
        }
        if (valor < min) {
            if (min == 0) {
                return "El valor no puede ser negativo.";
            }
            return "El valor debe ser de al menos " + Trabajo.formatearDinero(min) + ".";
        }
        return null;
    }

    /**
     * Convierte un texto dd/MM/aaaa en fecha. Devuelve null si no es válida.
     * Además de que tenga el formato, se comprueba que la fecha exista:
     * Java convierte "31/02/2027" en el 28/02/2027; al volver a escribir la
     * fecha ya no da el mismo texto, y así se detecta que no existe.
     */
    private static LocalDate convertirFecha(String texto) {
        try {
            LocalDate fecha = LocalDate.parse(texto, Trabajo.FORMATO_FECHA);
            if (!fecha.format(Trabajo.FORMATO_FECHA).equals(texto)) {
                return null;
            }
            return fecha;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Fecha obligatoria en formato dd/MM/aaaa.
     */
    private static LocalDate leerFecha(String pregunta) {
        while (true) {
            String texto = preguntar(pregunta + " (dd/MM/aaaa)").trim();
            if (texto.isEmpty()) {
                error("Este campo es obligatorio, no puede quedar vacío.");
            } else {
                LocalDate fecha = convertirFecha(texto);
                if (fecha != null) {
                    return fecha;
                }
                error("\"" + texto + "\" no es una fecha válida. Use dd/MM/aaaa, por ejemplo 15/03/2027.");
            }
        }
    }

    /**
     * Fecha opcional: Enter = sin fecha (devuelve null).
     */
    private static LocalDate leerFechaOpcional(String pregunta) {
        while (true) {
            String texto = preguntar(pregunta + " (dd/MM/aaaa)").trim();
            if (texto.isEmpty()) {
                return null;
            }
            LocalDate fecha = convertirFecha(texto);
            if (fecha != null) {
                return fecha;
            }
            error("\"" + texto + "\" no es una fecha válida. Use dd/MM/aaaa, por ejemplo 15/03/2027, o Enter para omitirla.");
        }
    }

    /**
     * Pregunta de sí o no. Acepta s, si, sí, n, no (sin importar mayúsculas).
     */
    private static boolean confirmar(String pregunta) {
        while (true) {
            String texto = preguntar(pregunta + " (s/n)").trim().toLowerCase();
            if (texto.equals("s") || texto.equals("si") || texto.equals("sí")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("no")) {
                return false;
            }
            error("Responda s (sí) o n (no).");
        }
    }

    // =====================================================================
    // EDICIÓN (modificar): muestran el valor actual entre corchetes y
    // Enter vacío devuelve ese mismo valor
    // =====================================================================

    private static String editarTexto(String etiqueta, String actual) {
        String texto = preguntar(etiqueta + " [" + actual + "]").trim();
        if (texto.isEmpty()) {
            return actual;
        }
        return texto;
    }

    private static String editarCorreo(String etiqueta, String actual) {
        while (true) {
            String texto = preguntar(etiqueta + " [" + actual + "]").trim();
            if (texto.isEmpty()) {
                return actual;
            }
            if (Trabajo.esCorreoValido(texto)) {
                return texto;
            }
            error("\"" + texto + "\" no es un correo válido: debe contener '@' y '.'.");
        }
    }

    private static String editarCelular(String etiqueta, String actual) {
        while (true) {
            String texto = preguntar(etiqueta + " [" + actual + "]").trim();
            if (texto.isEmpty()) {
                return actual;
            }
            if (Trabajo.esCelularValido(texto)) {
                return texto;
            }
            error("\"" + texto + "\" no es válido: el celular debe tener exactamente 10 dígitos.");
        }
    }

    /**
     * Número con valor actual: Enter lo deja igual. También se usa al
     * registrar para el costo de envío (actual = 0, así Enter deja $0).
     */
    private static double editarDouble(String etiqueta, double actual, double min) {
        while (true) {
            String texto = preguntar(etiqueta + " [" + Trabajo.formatearDinero(actual) + "]").trim();
            if (texto.isEmpty()) {
                return actual;
            }
            String problema = revisarNumero(texto, min);
            if (problema == null) {
                return Double.parseDouble(texto);
            }
            error(problema);
        }
    }

    private static LocalDate editarFecha(String etiqueta, LocalDate actual) {
        while (true) {
            String texto = preguntar(etiqueta + " [" + Trabajo.formatearFecha(actual) + "]").trim();
            if (texto.isEmpty()) {
                return actual;
            }
            LocalDate fecha = convertirFecha(texto);
            if (fecha != null) {
                return fecha;
            }
            error("\"" + texto + "\" no es una fecha válida. Use dd/MM/aaaa, por ejemplo 15/03/2027.");
        }
    }

    /**
     * Fecha de pago: Enter = igual, "-" = marcar como no pagado.
     */
    private static LocalDate editarFechaPago(LocalDate actual) {
        String mostrar;
        if (actual == null) {
            mostrar = "No pagado";
        } else {
            mostrar = Trabajo.formatearFecha(actual);
        }
        while (true) {
            String texto = preguntar("Fecha de pago [" + mostrar + "]").trim();
            if (texto.isEmpty()) {
                return actual;
            }
            if (texto.equals("-")) {
                return null;
            }
            LocalDate fecha = convertirFecha(texto);
            if (fecha != null) {
                return fecha;
            }
            error("\"" + texto + "\" no es una fecha válida. Use dd/MM/aaaa, - para no pagado, o Enter para dejarla igual.");
        }
    }

    /**
     * Texto opcional: Enter = igual, "-" = dejarlo vacío.
     */
    private static String editarOpcional(String etiqueta, String actual) {
        String mostrar = actual;
        if (actual == null || actual.isEmpty()) {
            mostrar = "-";
        }
        String texto = preguntar(etiqueta + " [" + mostrar + "]").trim();
        if (texto.isEmpty()) {
            return actual;
        }
        if (texto.equals("-")) {
            return "";
        }
        return texto;
    }

    // =====================================================================
    // DATOS DE EJEMPLO (para las pruebas y el video)
    // =====================================================================

    /**
     * Crea 3 meses con trabajos variados. "Juan Pérez" aparece 2 veces en
     * Enero y 1 vez en Febrero, para mostrar la búsqueda, y que eliminar o
     * modificar afecta solo la ocurrencia elegida.
     * Se hace con los mismos métodos de Sistema que usa el menú.
     */
    private static void cargarDatosDeEjemplo() {
        sistema.agregarMes("Enero 2027");
        sistema.agregarMes("Febrero 2027");
        sistema.agregarMes("Marzo 2027");
        Mes enero = sistema.obtenerMes(0);
        Mes febrero = sistema.obtenerMes(1);
        Mes marzo = sistema.obtenerMes(2);

        ejemplo(enero, "Juan Pérez", "juan.perez@gmail.com", "3001234567", "Calle 10 # 43-20", "Medellín",
                "40x60", "paisaje.jpg", "15/01/2027", 180000, 45000, "Servientrega", 12000, "10/01/2027", "SV-1001");
        ejemplo(enero, "María Gómez", "maria.gomez@hotmail.com", "3109876543", "Carrera 7 # 12-05", "Bogotá",
                "50x70", "retrato_familia.png", "20/01/2027", 250000, 70000, "Interrapidísimo", 18000, null, "");
        ejemplo(enero, "Juan Pérez", "juan.perez@gmail.com", "3001234567", "Calle 10 # 43-20", "Medellín",
                "30x40", "mascota.jpg", "28/01/2027", 120000, 30000, "", 0, "25/01/2027", "");
        sistema.agregarGastoPublicidad(enero, 80000);

        ejemplo(febrero, "Juan Pérez", "juan.perez@gmail.com", "3001234567", "Calle 10 # 43-20", "Medellín",
                "60x90", "https://imagenes.com/atardecer", "14/02/2027", 320000, 95000, "Servientrega", 15000,
                "10/02/2027", "SV-2044");
        ejemplo(febrero, "Carlos Ruiz", "cruiz@yahoo.com", "3205554433", "Avenida 30 # 8-15", "Cali",
                "40x60", "logo_empresa.png", "22/02/2027", 200000, 50000, "Coordinadora", 20000, null, "CO-778");
        sistema.agregarGastoPublicidad(febrero, 50000);

        ejemplo(marzo, "Ana Torres", "ana.torres@gmail.com", "3014443322", "Calle 50 # 20-11", "Medellín",
                "20x30", "flores.jpg", "05/03/2027", 90000, 25000, "", 0, null, "");

        // Los datos de ejemplo son el punto de partida: no se pueden deshacer
        sistema.limpiarHistorial();
    }

    /**
     * Crea un trabajo de ejemplo y lo registra en el mes.
     * fechaPago puede ser null (no pagado).
     */
    private static void ejemplo(Mes mes, String nombre, String correo, String celular, String direccion,
                                String ciudad, String tamanio, String imagen, String fechaEntrega,
                                double total, double materiales, String transportadora, double envio,
                                String fechaPago, String guia) {
        Trabajo t = new Trabajo(nombre, correo, celular, direccion, ciudad, tamanio, imagen,
                convertirFecha(fechaEntrega), total, materiales);
        t.setTransportadora(transportadora);
        t.setCostoEnvio(envio);
        if (fechaPago != null) {
            t.setFechaPago(convertirFecha(fechaPago));
        }
        t.setGuia(guia);
        sistema.registrarTrabajo(mes, t);
    }
}
