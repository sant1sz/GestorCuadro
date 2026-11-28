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

// Lógica del negocio. No lee del teclado ni imprime: eso lo hace Main.
// Toda operación que cambia datos apila una Accion para poder deshacerla.
// Los métodos que cambian datos devuelven false (y no apilan nada) si no se pudo.
public class Sistema {

    private ListaDoble<Mes> meses;
    private Pila<Accion> historial;
    private int siguienteId;   // nunca se reutiliza un id, ni al deshacer

    public Sistema() {
        meses = new ListaDoble<Mes>();
        historial = new Pila<Accion>();
        siguienteId = 1;
    }

    // ---------- Meses ----------

    // false si el nombre está vacío o ya existe un mes con ese nombre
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

    // Busca sin importar mayúsculas; null si no existe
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

    // Se guarda la posición para que deshacer lo devuelva al mismo lugar.
    // Los trabajos no se pierden: siguen dentro del objeto Mes.
    public boolean eliminarMes(Mes mes) {
        int posicion = meses.indiceDe(mes);
        if (posicion == -1) {
            return false;
        }
        meses.eliminarEn(posicion);
        historial.apilar(Accion.eliminarMes(mes, posicion));
        return true;
    }

    public int cantidadMeses() {
        return meses.tamanio();
    }

    public Mes obtenerMes(int i) {
        return meses.obtener(i);
    }

    // 0 = el mes más reciente (recorre la lista doble hacia atrás)
    public Mes obtenerMesDesdeFinal(int i) {
        return meses.obtenerDesdeFinal(i);
    }

    // ---------- Trabajos ----------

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

    // Recorre todos los meses y sus trabajos, y encola los que contienen el
    // texto (sin importar mayúsculas, tildes ni espacios al inicio/fin).
    // La cola los entrega en el mismo orden en que se encontraron.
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

    // "  Juan PÉREZ " -> "juan perez". La ñ no se cambia.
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

    // Elimina solo el trabajo de esa coincidencia.
    // La posición se busca otra vez con indiceDe porque pudo cambiar desde la
    // búsqueda (por ejemplo, si se borró otro trabajo del mismo mes).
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

    // Guarda una copia antes de cambiar y pasa los datos nuevos al mismo
    // objeto, así no cambia de lugar. El id original se conserva.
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

    // ---------- Publicidad ----------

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

    // ---------- Deshacer ----------

    // Saca la última acción de la pila y hace lo contrario.
    // Las posiciones guardadas siguen sirviendo porque, al ser una pila,
    // todo lo que se hizo después de esa acción ya se deshizo antes.
    // Devuelve null si no hay nada que deshacer.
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

    public boolean hayAccionesParaDeshacer() {
        return !historial.estaVacia();
    }

    // Vacía la pila sin tocar los datos. Se usa después de cargar los datos
    // de ejemplo para que no se puedan deshacer.
    public void limpiarHistorial() {
        while (!historial.estaVacia()) {
            historial.desapilar();
        }
    }
}
