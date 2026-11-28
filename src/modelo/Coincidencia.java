package modelo;

/**
 * Un resultado de "buscar trabajo por nombre".
 * Guarda en qué mes se encontró, cuál trabajo es y en qué posición de la
 * lista de trabajos de ese mes estaba cuando se buscó.
 *
 * Sistema mete las coincidencias en una Cola en el orden en que las
 * encuentra, y Main las muestra numeradas en ese mismo orden.
 */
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

    /**
     * Línea corta para listar resultados, ej. "Marzo 2027 | #3 | Juan Perez".
     */
    @Override
    public String toString() {
        return mes.getNombre() + " | #" + trabajo.getId() + " | " + trabajo.getNombre();
    }
}
