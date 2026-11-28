package modelo;

import estructuras.ListaSimple;

// Un mes de trabajo (ej. "Enero 2027") con sus trabajos y su gasto de publicidad.
// Los totales no se guardan: se calculan recorriendo la lista cada vez,
// así siempre cuadran aunque se modifique o elimine un trabajo.
public class Mes {

    private String nombre;
    private ListaSimple<Trabajo> trabajos;
    private double gastoPublicidad;

    public Mes(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del mes es obligatorio");
        }
        this.nombre = nombre.trim();
        this.trabajos = new ListaSimple<Trabajo>();
        this.gastoPublicidad = 0;
    }

    // Compara el nombre sin importar mayúsculas ni espacios al inicio/fin
    public boolean tieneNombre(String otroNombre) {
        if (otroNombre == null) {
            return false;
        }
        return nombre.equalsIgnoreCase(otroNombre.trim());
    }

    // Devuelve false si el monto no es mayor que 0
    public boolean agregarGastoPublicidad(double monto) {
        if (monto <= 0) {
            return false;
        }
        gastoPublicidad = gastoPublicidad + monto;
        return true;
    }

    // Solo se usa para deshacer: resta el mismo monto que se había sumado
    public boolean restarGastoPublicidad(double monto) {
        if (monto <= 0 || monto > gastoPublicidad) {
            return false;
        }
        gastoPublicidad = gastoPublicidad - monto;
        return true;
    }

    public double calcularGastoEnvios() {
        double suma = 0;
        for (int i = 0; i < trabajos.tamanio(); i++) {
            suma = suma + trabajos.obtener(i).getCostoEnvio();
        }
        return suma;
    }

    public double calcularGastoMateriales() {
        double suma = 0;
        for (int i = 0; i < trabajos.tamanio(); i++) {
            suma = suma + trabajos.obtener(i).getCostoMateriales();
        }
        return suma;
    }

    public double calcularGastosTotales() {
        return gastoPublicidad + calcularGastoEnvios() + calcularGastoMateriales();
    }

    public double calcularIngresos() {
        double suma = 0;
        for (int i = 0; i < trabajos.tamanio(); i++) {
            suma = suma + trabajos.obtener(i).getTotalPagar();
        }
        return suma;
    }

    // Puede dar negativo si el mes tuvo pérdida
    public double calcularGanancia() {
        return calcularIngresos() - calcularGastosTotales();
    }

    public String getNombre() {
        return nombre;
    }

    public ListaSimple<Trabajo> getTrabajos() {
        return trabajos;
    }

    public double getGastoPublicidad() {
        return gastoPublicidad;
    }

    public int cantidadTrabajos() {
        return trabajos.tamanio();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
