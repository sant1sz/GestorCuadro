package modelo;

// Un resultado de buscar trabajos por nombre: en qué mes está, cuál trabajo
// es y en qué posición estaba cuando se buscó.
public class Coincidencia {

    private Mes mes;
    private Trabajo trabajo;
    private int posicion;

    public Coincidencia(Mes mes, Trabajo trabajo, int posicion) {
        this.mes = mes;
        this.trabajo = trabajo;
        this.posicion = posicion;
    }

    public Mes getMes() {
        return mes;
    }

    public Trabajo getTrabajo() {
        return trabajo;
    }

    public int getPosicion() {
        return posicion;
    }

    // Ej. "Marzo 2027 | #3 | Juan Perez"
    @Override
    public String toString() {
        return mes.getNombre() + " | #" + trabajo.getId() + " | " + trabajo.getNombre();
    }
}
