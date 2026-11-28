package estructuras;

/**
 * Cola genérica (FIFO: el primero que entra es el primero que sale).
 * Se implementa con nodos simples y dos referencias:
 * - frente: el nodo que sale primero (el más antiguo).
 * - fin: el nodo que entró de último (por ahí se agregan los nuevos).
 *
 * En el proyecto se usa para los resultados de búsqueda de trabajos.
 *
 * Si la cola está vacía, desencolar y verFrente devuelven null.
 *
 * @param <T> tipo de los datos guardados
 */
public class Cola<T> {

    // Primer nodo, el que sale primero (null si está vacía)
    private Nodo<T> frente;

    // Último nodo, el que entró de último (null si está vacía)
    private Nodo<T> fin;

    // Cantidad de elementos
    private int tamanio;

    /**
     * Crea una cola vacía.
     */
    public Cola() {
        this.frente = null;
        this.fin = null;
        this.tamanio = 0;
    }

    /**
     * Agrega un dato al final de la cola (como llegar al final de una fila).
     * Pasos:
     * 1. Se crea un nodo nuevo.
     * 2. Si la cola está vacía, el nuevo es frente y fin a la vez.
     * 3. Si no, el fin actual apunta al nuevo y el nuevo pasa a ser el fin.
     * 4. Se suma 1 al tamaño.
     */
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (frente == null) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        tamanio++;
    }

    /**
     * Saca el dato del frente y lo devuelve (null si está vacía).
     * Pasos:
     * 1. Si está vacía, se devuelve null.
     * 2. Se guarda el dato del frente.
     * 3. El frente avanza al siguiente nodo.
     * 4. Si con eso la cola quedó vacía (frente null), el fin también
     *    se pone en null, para que no quede apuntando al nodo que salió.
     * 5. Se resta 1 al tamaño y se devuelve el dato guardado.
     */
    public T desencolar() {
        if (frente == null) {
            return null;
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    /**
     * Devuelve el dato del frente sin quitarlo (null si está vacía).
     */
    public T verFrente() {
        if (frente == null) {
            return null;
        }
        return frente.getDato();
    }

    /**
     * Devuelve true si la cola no tiene elementos.
     */
    public boolean estaVacia() {
        return tamanio == 0;
    }

    /**
     * Devuelve cuántos elementos tiene la cola.
     */
    public int tamanio() {
        return tamanio;
    }
}
