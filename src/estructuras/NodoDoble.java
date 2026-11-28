package estructuras;

/**
 * Nodo doble genérico.
 * Guarda un dato, una referencia al nodo siguiente y otra al nodo anterior.
 * Lo usa ListaDoble para poder recorrer en los dos sentidos.
 *
 * @param <T> tipo del dato que guarda el nodo
 */
public class NodoDoble<T> {

    // El dato que guarda este nodo (por ejemplo, un Mes)
    private T dato;

    // Referencia al nodo que va después (null si es el último)
    private NodoDoble<T> siguiente;

    // Referencia al nodo que va antes (null si es el primero)
    private NodoDoble<T> anterior;

    /**
     * Crea un nodo con el dato dado, sin siguiente ni anterior.
     */
    public NodoDoble(T dato) {
        this.dato = dato;
        this.siguiente = null;
        this.anterior = null;
    }

    public T getDato() {
        return dato;
    }

    public void setDato(T dato) {
        this.dato = dato;
    }

    public NodoDoble<T> getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoDoble<T> siguiente) {
        this.siguiente = siguiente;
    }

    public NodoDoble<T> getAnterior() {
        return anterior;
    }

    public void setAnterior(NodoDoble<T> anterior) {
        this.anterior = anterior;
    }
}
