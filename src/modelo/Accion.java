package modelo;

// Una acción ya hecha, guardada en la pila para poder deshacerla.
// Cada tipo usa solo algunos campos; los demás quedan en null, -1 o 0.
//
// En vez de varios constructores públicos hay un método estático por tipo
// (ej. Accion.eliminarMes(mes, 2)), porque constructores como (Mes, int) y
// (Mes, double) se confundirían entre sí.
public class Accion {

    private TipoAccion tipo;
    private Mes mes;
    private Trabajo trabajo;
    private Trabajo copiaAnterior;  // solo MODIFICAR_TRABAJO
    private int posicion;           // solo ELIMINAR_TRABAJO y ELIMINAR_MES
    private double monto;           // solo AGREGAR_PUBLICIDAD

    private Accion(TipoAccion tipo, Mes mes, Trabajo trabajo, Trabajo copiaAnterior,
                   int posicion, double monto) {
        this.tipo = tipo;
        this.mes = mes;
        this.trabajo = trabajo;
        this.copiaAnterior = copiaAnterior;
        this.posicion = posicion;
        this.monto = monto;
    }

    public static Accion registrarTrabajo(Mes mes, Trabajo trabajo) {
        return new Accion(TipoAccion.REGISTRAR_TRABAJO, mes, trabajo, null, -1, 0);
    }

    public static Accion eliminarTrabajo(Mes mes, Trabajo trabajo, int posicion) {
        return new Accion(TipoAccion.ELIMINAR_TRABAJO, mes, trabajo, null, posicion, 0);
    }

    public static Accion modificarTrabajo(Mes mes, Trabajo trabajo, Trabajo copiaAnterior) {
        return new Accion(TipoAccion.MODIFICAR_TRABAJO, mes, trabajo, copiaAnterior, -1, 0);
    }

    public static Accion agregarMes(Mes mes) {
        return new Accion(TipoAccion.AGREGAR_MES, mes, null, null, -1, 0);
    }

    public static Accion eliminarMes(Mes mes, int posicion) {
        return new Accion(TipoAccion.ELIMINAR_MES, mes, null, null, posicion, 0);
    }

    public static Accion agregarPublicidad(Mes mes, double monto) {
        return new Accion(TipoAccion.AGREGAR_PUBLICIDAD, mes, null, null, -1, monto);
    }

    // Texto que se muestra al deshacer, ej. "eliminar trabajo de Juan (Marzo 2027)".
    // En modificar se usa el nombre de la copia, que es el que vuelve a tener.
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
