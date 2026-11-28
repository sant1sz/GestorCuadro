package logica;

import estructuras.Cola;
import estructuras.ListaDoble;
import estructuras.ListaSimple;
import estructuras.Pila;
import modelo.Accion;
import modelo.Coincidencia;
import modelo.Mes;
import modelo.TipoAccion;
import modelo.Trabajo;

/**
 * Toda la lógica del negocio. No lee del teclado ni imprime nada:
 * Main le pide cosas y muestra los resultados.
 *
 * Usa las cuatro estructuras:
 * - ListaDoble<Mes> meses        : todos los meses, del más antiguo al más reciente.
 * - ListaSimple<Trabajo>         : los trabajos de cada mes (dentro de cada Mes).
 * - Pila<Accion> historial       : acciones hechas, para deshacer la última (LIFO).
 * - Cola<Coincidencia>           : resultados de buscar por nombre, en orden (FIFO).
 *
 * Regla: TODA operación que cambia datos apila una Accion con lo necesario
 * para revertirla. Deshacer NO apila nada (no hay "rehacer").
 *
 * Los métodos que cambian datos devuelven true si se hizo el cambio y false
 * si no se pudo (dato inválido, mes que ya no está, etc.). Si devuelven
 * false no cambian nada y no apilan nada.
 */
public class Sistema {

    // Meses creados, en el orden en que se agregaron
    private ListaDoble<Mes> meses;

    // Historial de acciones para deshacer (la cima es la última acción)
    private Pila<Accion> historial;

    // Próximo id para asignar a un trabajo. Arranca en 1 y nunca se repite,
    // ni siquiera si se deshace un registro (así un id nunca identifica a
    // dos trabajos distintos).
    private int siguienteId;

    public Sistema() {
        this.meses = new ListaDoble<Mes>();
        this.historial = new Pila<Accion>();
        this.siguienteId = 1;
    }

    // =====================================================================
    // MESES
    // =====================================================================

    /**
     * Crea un mes nuevo al final de la lista.
     * Pasos:
     * 1. Si el nombre está vacío, no se crea (false).
     * 2. Si ya hay un mes con ese nombre (sin importar mayúsculas ni
     *    espacios), no se crea (false).
     * 3. Se crea el Mes, se inserta al final de la lista doble y se apila
     *    la acción AGREGAR_MES.
     */
    public boolean agregarMes(String nombre) {
        if (!Trabajo.esTextoValido(nombre)) {
            return false;
        }
        if (buscarMes(nombre) != null) {
            return false;
        }
        Mes nuevo = new Mes(nombre);
        meses.insertarAlFinal(nuevo);
        historial.apilar(Accion.agregarMes(nuevo));
        return true;
    }

    /**
     * Busca un mes por nombre (sin importar mayúsculas ni espacios al
     * inicio/fin). Recorre la lista de meses de la posición 0 en adelante.
     * Devuelve el Mes, o null si no existe.
     */
    public Mes buscarMes(String nombre) {
        if (!Trabajo.esTextoValido(nombre)) {
            return null;
        }
        for (int i = 0; i < meses.tamanio(); i++) {
            Mes mes = meses.obtener(i);
            if (mes.tieneNombre(nombre)) {
                return mes;
            }
        }
        return null;
    }

    /**
     * Elimina un mes (con todos sus trabajos) de la lista.
     * Pasos:
     * 1. Se busca la posición del mes con indiceDe (por referencia).
     *    Si no está, false.
     * 2. Se elimina de esa posición.
     * 3. Se apila ELIMINAR_MES con el mes y la posición, para que deshacer
     *    lo reinserte exactamente donde estaba. Los trabajos no se pierden:
     *    siguen guardados dentro del objeto Mes.
     */
    public boolean eliminarMes(Mes mes) {
        int posicion = meses.indiceDe(mes);
        if (posicion == -1) {
            return false;
        }
        meses.eliminarEn(posicion);
        historial.apilar(Accion.eliminarMes(mes, posicion));
        return true;
    }

    /**
     * Cantidad de meses creados (Main la usa para listarlos).
     */
    public int cantidadMeses() {
        return meses.tamanio();
    }

    /**
     * Mes en la posición i, del más antiguo (0) al más reciente.
     * Lanza IndexOutOfBoundsException si i es inválido.
     */
    public Mes obtenerMes(int i) {
        return meses.obtener(i);
    }

    /**
     * Mes en la posición i contando desde el final: 0 = el más reciente.
     * Recorre la lista doble hacia atrás (opción "ver meses en orden inverso").
     * Lanza IndexOutOfBoundsException si i es inválido.
     */
    public Mes obtenerMesDesdeFinal(int i) {
        return meses.obtenerDesdeFinal(i);
    }

    // =====================================================================
    // TRABAJOS
    // =====================================================================

    /**
     * Registra un trabajo al final de la lista de un mes.
     * Pasos:
     * 1. Se valida que haya trabajo y que el mes esté en el sistema.
     * 2. Se le asigna el siguiente id y se aumenta el contador.
     * 3. Se inserta al final de la lista simple del mes.
     * 4. Se apila REGISTRAR_TRABAJO.
     */
    public boolean registrarTrabajo(Mes mes, Trabajo t) {
        if (t == null || meses.indiceDe(mes) == -1) {
            return false;
        }
        t.setId(siguienteId);
        siguienteId++;
        mes.getTrabajos().insertarAlFinal(t);
        historial.apilar(Accion.registrarTrabajo(mes, t));
        return true;
    }

    /**
     * Busca en TODOS los meses los trabajos cuyo nombre contenga el texto.
     * Compara sin importar mayúsculas, tildes ni los espacios del
     * inicio/fin, así "juan perez" encuentra "Juan Pérez".
     * Pasos:
     * 1. Si el texto está vacío, se devuelve una cola vacía.
     * 2. El texto buscado se normaliza (ver normalizar).
     * 3. Se recorren los meses en orden (lista doble, hacia adelante) y,
     *    dentro de cada mes, sus trabajos en orden (lista simple). El nombre
     *    de cada trabajo también se normaliza antes de comparar.
     * 4. Cada trabajo que coincide se encola como Coincidencia
     *    (mes, trabajo, posición). Como es una cola, Main los saca en el
     *    mismo orden en que se encontraron.
     */
    public Cola<Coincidencia> buscarTrabajosPorNombre(String nombre) {
        Cola<Coincidencia> resultados = new Cola<Coincidencia>();
        if (!Trabajo.esTextoValido(nombre)) {
            return resultados;
        }
        String buscado = normalizar(nombre);
        for (int i = 0; i < meses.tamanio(); i++) {
            Mes mes = meses.obtener(i);
            ListaSimple<Trabajo> trabajos = mes.getTrabajos();
            for (int j = 0; j < trabajos.tamanio(); j++) {
                Trabajo t = trabajos.obtener(j);
                if (normalizar(t.getNombre()).contains(buscado)) {
                    resultados.encolar(new Coincidencia(mes, t, j));
                }
            }
        }
        return resultados;
    }

    /**
     * Deja un texto listo para comparar en la búsqueda:
     * 1. Quita los espacios del inicio y del final (trim).
     * 2. Lo pasa a minúsculas (toLowerCase), así "PÉREZ" queda "pérez".
     * 3. Cambia cada vocal con tilde o diéresis por la vocal sola
     *    (replace cambia TODAS las apariciones de un carácter por otro).
     *    Como ya está en minúsculas, basta con reemplazar las minúsculas.
     * La ñ NO se cambia: "Peña" y "Pena" son nombres distintos.
     * Ejemplo: "  Juan PÉREZ " -> "juan perez".
     */
    private String normalizar(String texto) {
        String resultado = texto.trim().toLowerCase();
        resultado = resultado.replace('á', 'a');
        resultado = resultado.replace('é', 'e');
        resultado = resultado.replace('í', 'i');
        resultado = resultado.replace('ó', 'o');
        resultado = resultado.replace('ú', 'u');
        resultado = resultado.replace('ü', 'u');
        return resultado;
    }

    /**
     * Elimina SOLO el trabajo de esa coincidencia (no los otros con el
     * mismo nombre).
     * No se confía en la posición guardada en la Coincidencia, porque pudo
     * cambiar desde que se buscó (por ejemplo, si se borró otro trabajo
     * antes en el mismo mes). Pasos:
     * 1. Se comprueba que el mes siga en el sistema.
     * 2. Se ubica el trabajo AHORA con indiceDe (compara por referencia, así
     *    que encuentra ese objeto exacto aunque haya otros con el mismo
     *    nombre). Si ya no está, false.
     * 3. Se elimina de esa posición y se apila ELIMINAR_TRABAJO con esa
     *    misma posición, para que deshacer lo devuelva a su lugar.
     */
    public boolean eliminarTrabajo(Coincidencia c) {
        if (c == null) {
            return false;
        }
        Mes mes = c.getMes();
        if (meses.indiceDe(mes) == -1) {
            return false;
        }
        Trabajo t = c.getTrabajo();
        int posicion = mes.getTrabajos().indiceDe(t);
        if (posicion == -1) {
            return false;
        }
        mes.getTrabajos().eliminarEn(posicion);
        historial.apilar(Accion.eliminarTrabajo(mes, t, posicion));
        return true;
    }

    /**
     * Cambia los datos del trabajo de esa coincidencia por los de
     * "datosNuevos" (Main arma ese objeto con lo que el usuario escribió y
     * los valores actuales en los campos que dejó en blanco).
     * Pasos:
     * 1. Igual que en eliminar: se comprueba que el mes siga en el sistema
     *    y se ubica el trabajo con indiceDe en este momento.
     * 2. ANTES de cambiar nada se saca una copia del trabajo (copiar()).
     * 3. Se pasan los datos nuevos al MISMO objeto (restaurarDesde), así
     *    sigue en su mes y en su posición.
     * 4. Se vuelve a poner el id original: el id no cambia aunque
     *    datosNuevos traiga otro.
     * 5. Se apila MODIFICAR_TRABAJO con la copia de antes.
     *    (No hace falta guardar la posición: para deshacer se usa la
     *    referencia al trabajo, que no se mueve de su lugar.)
     */
    public boolean modificarTrabajo(Coincidencia c, Trabajo datosNuevos) {
        if (c == null || datosNuevos == null) {
            return false;
        }
        Mes mes = c.getMes();
        if (meses.indiceDe(mes) == -1) {
            return false;
        }
        Trabajo t = c.getTrabajo();
        if (mes.getTrabajos().indiceDe(t) == -1) {
            return false;
        }
        Trabajo copiaAnterior = t.copiar();
        int idOriginal = t.getId();
        t.restaurarDesde(datosNuevos);
        t.setId(idOriginal);
        historial.apilar(Accion.modificarTrabajo(mes, t, copiaAnterior));
        return true;
    }

    // =====================================================================
    // PUBLICIDAD
    // =====================================================================

    /**
     * Suma un gasto de publicidad a un mes.
     * Si el mes no está en el sistema o el monto no es mayor que 0, false.
     * Si se suma, se apila AGREGAR_PUBLICIDAD con el monto, para que
     * deshacer reste exactamente ese mismo valor.
     */
    public boolean agregarGastoPublicidad(Mes mes, double monto) {
        if (meses.indiceDe(mes) == -1) {
            return false;
        }
        if (!mes.agregarGastoPublicidad(monto)) {
            return false;
        }
        historial.apilar(Accion.agregarPublicidad(mes, monto));
        return true;
    }

    // =====================================================================
    // DESHACER
    // =====================================================================

    /**
     * Deshace la última acción hecha (la de la cima de la pila).
     * Devuelve "Se deshizo: ..." o null si no hay nada que deshacer.
     * Pasos:
     * 1. Se desapila la última acción. Si la pila está vacía, null.
     * 2. Según el tipo, se hace lo contrario:
     *    - REGISTRAR_TRABAJO : se quita el trabajo de su mes (se ubica con indiceDe).
     *    - ELIMINAR_TRABAJO  : se reinserta en su mes, en la posición guardada.
     *    - MODIFICAR_TRABAJO : el trabajo vuelve a los datos de la copia.
     *    - AGREGAR_MES       : se quita el mes de la lista (se ubica con indiceDe).
     *    - ELIMINAR_MES      : se reinserta el mes en su posición (con sus trabajos).
     *    - AGREGAR_PUBLICIDAD: se resta el mismo monto que se sumó.
     * 3. No se apila nada: deshacer no se puede deshacer.
     *
     * ¿Por qué las posiciones guardadas siguen siendo válidas? Porque es una
     * pila: todo lo que se hizo DESPUÉS de esta acción ya se deshizo antes,
     * así que la lista está exactamente como quedó justo después de hacerla.
     */
    public String deshacer() {
        Accion accion = historial.desapilar();
        if (accion == null) {
            return null;
        }
        Mes mes = accion.getMes();
        TipoAccion tipo = accion.getTipo();

        if (tipo == TipoAccion.REGISTRAR_TRABAJO) {
            ListaSimple<Trabajo> trabajos = mes.getTrabajos();
            int posicion = trabajos.indiceDe(accion.getTrabajo());
            if (posicion != -1) {
                trabajos.eliminarEn(posicion);
            }
        } else if (tipo == TipoAccion.ELIMINAR_TRABAJO) {
            mes.getTrabajos().insertarEn(accion.getPosicion(), accion.getTrabajo());
        } else if (tipo == TipoAccion.MODIFICAR_TRABAJO) {
            accion.getTrabajo().restaurarDesde(accion.getCopiaAnterior());
        } else if (tipo == TipoAccion.AGREGAR_MES) {
            int posicion = meses.indiceDe(mes);
            if (posicion != -1) {
                meses.eliminarEn(posicion);
            }
        } else if (tipo == TipoAccion.ELIMINAR_MES) {
            meses.insertarEn(accion.getPosicion(), mes);
        } else if (tipo == TipoAccion.AGREGAR_PUBLICIDAD) {
            mes.restarGastoPublicidad(accion.getMonto());
        }

        return "Se deshizo: " + accion.descripcion();
    }

    /**
     * true si hay al menos una acción para deshacer.
     */
    public boolean hayAccionesParaDeshacer() {
        return !historial.estaVacia();
    }

    /**
     * Vacía el historial: después de esto no hay nada que deshacer.
     * Se usa justo después de cargar los datos de ejemplo, para que
     * "Deshacer" no los borre (se toman como el punto de partida).
     * Se desapila una acción tras otra hasta que la pila queda vacía.
     * Los datos (meses y trabajos) NO cambian, solo se olvida el historial.
     */
    public void limpiarHistorial() {
        while (!historial.estaVacia()) {
            historial.desapilar();
        }
    }
}
