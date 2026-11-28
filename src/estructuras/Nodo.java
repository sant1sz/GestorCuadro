package estructuras;

/**
 * Nodo simple genérico.
 * Guarda un dato y una referencia al nodo que sigue.
 * Lo usan ListaSimple, Pila y Cola.
 *
 * @param <T> tipo del dato que guarda el nodo
 */
public class Nodo<T> {

    // El dato que guarda este nodo (un Trabajo, una Accion, etc.)
    private T dato;

    // Referencia al siguiente nodo de la cadena (null si es el último)
    private Nodo<T> siguiente;

    /**
     * Crea un nodo con el dato dado y sin siguiente.
     */
    public Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public Nodo<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(Nodo<T> siguiente) {
        this.siguiente = siguiente;
    }
}
