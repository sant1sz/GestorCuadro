package modelo;

import estructuras.ListaSimple;

/**
 * Un mes de trabajo de la tienda (ej. "Enero 2027").
 * Guarda sus trabajos en una ListaSimple y el gasto de publicidad del mes.
 *
 * Los totales (envíos, materiales, ingresos, gastos y ganancia) NO se
 * guardan en atributos: se calculan recorriendo la lista cada vez que se
 * piden. Así siempre cuadran, aunque se modifique o elimine un trabajo.
 */
public class Mes {

    // Nombre del mes, ej. "Enero 2027"
    private String nombre;

    // Trabajos registrados en este mes
    private ListaSimple<Trabajo> trabajos;

    // Lo que se gastó en publicidad este mes (arranca en 0)
    private double gastoPublicidad;

    /**
     * Crea un mes vacío (sin trabajos y con publicidad en 0).
     * El nombre es obligatorio; se guarda sin espacios al inicio y al final.
     */
    public Mes(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del mes es obligatorio");
        }
        this.nombre = nombre.trim();
        this.trabajos = new ListaSimple<Trabajo>();
        this.gastoPublicidad = 0;
    }

    /**
     * true si este mes se llama igual que "otroNombre", sin importar
     * mayúsculas ni espacios al inicio/fin. ("enero 2027 " == "Enero 2027")
     * Sistema lo usa para no permitir dos meses con el mismo nombre.
     */
    public boolean tieneNombre(String otroNombre) {
        if (otroNombre == null) {
            return false;
        }
        return nombre.equalsIgnoreCase(otroNombre.trim());
    }

    // =====================================================================
    // Publicidad
    // =====================================================================

    /**
     * Suma un gasto de publicidad al mes.
     * Devuelve false (y no cambia nada) si el monto no es mayor que 0.
     */
    public boolean agregarGastoPublicidad(double monto) {
        if (monto <= 0) {
            return false;
        }
        gastoPublicidad = gastoPublicidad + monto;
        return true;
    }

    /**
     * Resta un gasto de publicidad. Solo se usa para DESHACER un
     * agregarGastoPublicidad, por eso se le pasa el mismo monto que se sumó.
     * Devuelve false (y no cambia nada) si el monto no es mayor que 0 o si
     * es más de lo que hay (la publicidad nunca queda negativa).
     *
     * Nota: los double pueden tener errores mínimos de redondeo
     * (0.7 + 0.1 da 0.7999999...). Por eso se deja un margen de 0.01
     * al comparar y, si el resultado queda un poquito por debajo de 0,
     * se deja en 0.
     */
    public boolean restarGastoPublicidad(double monto) {
        if (monto <= 0 || monto > gastoPublicidad + 0.01) {
            return false;
        }
        gastoPublicidad = gastoPublicidad - monto;
        if (gastoPublicidad < 0) {
            gastoPublicidad = 0;
        }
        return true;
    }

    // =====================================================================
    // Cálculos (se recorre la lista de trabajos cada vez)
    // =====================================================================

    /**
     * Suma el costo de envío de todos los trabajos del mes.
     * Recorre la lista de la posición 0 hasta la última y va acumulando.
     */
    public double calcularGastoEnvios() {
        double suma = 0;
        for (int i = 0; i < trabajos.tamanio(); i++) {
            suma = suma + trabajos.obtener(i).getCostoEnvio();
        }
        return suma;
    }

    /**
     * Suma el costo de materiales de todos los trabajos del mes.
     */
    public double calcularGastoMateriales() {
        double suma = 0;
        for (int i = 0; i < trabajos.tamanio(); i++) {
            suma = suma + trabajos.obtener(i).getCostoMateriales();
        }
        return suma;
    }

    /**
     * Gastos totales = publicidad + envíos + materiales.
     */
    public double calcularGastosTotales() {
        return gastoPublicidad + calcularGastoEnvios() + calcularGastoMateriales();
    }

    /**
     * Ingresos = suma de lo que paga cada cliente (totalPagar).
     */
    public double calcularIngresos() {
        double suma = 0;
        for (int i = 0; i < trabajos.tamanio(); i++) {
            suma = suma + trabajos.obtener(i).getTotalPagar();
        }
        return suma;
    }

    /**
     * Ganancia = ingresos - gastos totales. Puede ser negativa (pérdida).
     */
    public double calcularGanancia() {
        return calcularIngresos() - calcularGastosTotales();
    }

    // =====================================================================
    // Getters
    // =====================================================================

    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve la lista de trabajos del mes. Sistema la usa para
     * insertar, eliminar y recorrer trabajos.
     */
    public ListaSimple<Trabajo> getTrabajos() {
        return trabajos;
    }

    public double getGastoPublicidad() {
        return gastoPublicidad;
    }

    /**
     * Cantidad de trabajos del mes (se usa al confirmar "eliminar mes").
     */
    public int cantidadTrabajos() {
        return trabajos.tamanio();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
