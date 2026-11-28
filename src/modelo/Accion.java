package modelo;

/**
 * Una acción ya hecha, guardada en la pila del historial para poder
 * deshacerla. Guarda lo justo para revertirla:
 *
 * | Tipo               | Datos que usa                                |
 * |--------------------|----------------------------------------------|
 * | REGISTRAR_TRABAJO  | mes, trabajo                                 |
 * | ELIMINAR_TRABAJO   | mes, trabajo, posicion (donde estaba)        |
 * | MODIFICAR_TRABAJO  | mes, trabajo, copiaAnterior (datos de antes) |
 * | AGREGAR_MES        | mes                                          |
 * | ELIMINAR_MES       | mes, posicion (donde estaba)                 |
 * | AGREGAR_PUBLICIDAD | mes, monto                                   |
 *
 * Los campos que un tipo no usa quedan en null / -1 / 0.
 *
 * Cómo se crean: en vez de varios constructores (algunos tendrían los mismos
 * tipos de parámetros y Java no sabría cuál usar), hay un constructor privado
 * y un método estático por cada tipo, con nombre claro. Ejemplo:
 *     Accion a = Accion.eliminarTrabajo(mes, trabajo, 2);
 */
public class Accion {

    private TipoAccion tipo;
    private Mes mes;               // mes afectado (todas las acciones lo tienen)
    private Trabajo trabajo;       // trabajo afectado (acciones de trabajo)
    private Trabajo copiaAnterior; // datos antes de modificar (solo MODIFICAR)
    private int posicion;          // posición para reinsertar (solo ELIMINAR_*)
    private double monto;          // monto sumado (solo PUBLICIDAD)

    /**
     * Constructor privado: guarda todos los campos.
     * Solo lo llaman los métodos estáticos de abajo.
     */
    private Accion(TipoAccion tipo, Mes mes, Trabajo trabajo, Trabajo copiaAnterior,
                   int posicion, double monto) {
        this.tipo = tipo;
        this.mes = mes;
        this.trabajo = trabajo;
        this.copiaAnterior = copiaAnterior;
        this.posicion = posicion;
        this.monto = monto;
    }

    // =====================================================================
    // Un "constructor" por cada tipo de acción
    // =====================================================================

    /** Se registró "trabajo" en "mes". */
    public static Accion registrarTrabajo(Mes mes, Trabajo trabajo) {
        return new Accion(TipoAccion.REGISTRAR_TRABAJO, mes, trabajo, null, -1, 0);
    }

    /** Se eliminó "trabajo" que estaba en la posición "posicion" de "mes". */
    public static Accion eliminarTrabajo(Mes mes, Trabajo trabajo, int posicion) {
        return new Accion(TipoAccion.ELIMINAR_TRABAJO, mes, trabajo, null, posicion, 0);
    }

    /** Se modificó "trabajo"; "copiaAnterior" tiene los datos de antes del cambio. */
    public static Accion modificarTrabajo(Mes mes, Trabajo trabajo, Trabajo copiaAnterior) {
        return new Accion(TipoAccion.MODIFICAR_TRABAJO, mes, trabajo, copiaAnterior, -1, 0);
    }

    /** Se agregó "mes" a la lista de meses. */
    public static Accion agregarMes(Mes mes) {
        return new Accion(TipoAccion.AGREGAR_MES, mes, null, null, -1, 0);
    }

    /** Se eliminó "mes", que estaba en la posición "posicion" de la lista de meses. */
    public static Accion eliminarMes(Mes mes, int posicion) {
        return new Accion(TipoAccion.ELIMINAR_MES, mes, null, null, posicion, 0);
    }

    /** Se sumó "monto" a la publicidad de "mes". */
    public static Accion agregarPublicidad(Mes mes, double monto) {
        return new Accion(TipoAccion.AGREGAR_PUBLICIDAD, mes, null, null, -1, monto);
    }

    /**
     * Texto corto de la acción, para mostrar al deshacerla.
     * Sistema le pone adelante "Se deshizo: ", así queda por ejemplo:
     * "Se deshizo: eliminar trabajo de Juan (Marzo 2027)".
     *
     * En MODIFICAR se usa el nombre de copiaAnterior, porque es el nombre
     * que el trabajo vuelve a tener después de deshacer.
     */
    public String descripcion() {
        switch (tipo) {
            case REGISTRAR_TRABAJO:
                return "registrar trabajo de " + trabajo.getNombre() + " (" + mes.getNombre() + ")";
            case ELIMINAR_TRABAJO:
                return "eliminar trabajo de " + trabajo.getNombre() + " (" + mes.getNombre() + ")";
            case MODIFICAR_TRABAJO:
                return "modificar trabajo de " + copiaAnterior.getNombre() + " (" + mes.getNombre() + ")";
            case AGREGAR_MES:
                return "agregar mes " + mes.getNombre();
            case ELIMINAR_MES:
                return "eliminar mes " + mes.getNombre();
            case AGREGAR_PUBLICIDAD:
                return "agregar publicidad de " + Trabajo.formatearDinero(monto)
                        + " (" + mes.getNombre() + ")";
            default:
                return "accion desconocida";
        }
    }

    // =====================================================================
    // Getters (una acción guardada no se cambia, por eso no hay setters)
    // =====================================================================

    public TipoAccion getTipo() {
        return tipo;
    }

    public Mes getMes() {
        return mes;
    }

    public Trabajo getTrabajo() {
        return trabajo;
    }

    public Trabajo getCopiaAnterior() {
        return copiaAnterior;
    }

    public int getPosicion() {
        return posicion;
    }

    public double getMonto() {
        return monto;
    }
}
