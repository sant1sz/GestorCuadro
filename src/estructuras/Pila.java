package estructuras;

/**
 * Pila genérica (LIFO: el último que entra es el primero que sale).
 * Se implementa con nodos simples: la cima es el primer nodo de la cadena
 * y cada nodo apunta al que está "debajo" de él.
 *
 * En el proyecto se usa para el historial de acciones (deshacer).
 *
 * Si la pila está vacía, desapilar y verCima devuelven null.
 *
 * @param <T> tipo de los datos guardados
 */
public class Pila<T> {

    // Nodo de arriba (null si la pila está vacía)
    private Nodo<T> cima;

    // Cantidad de elementos
    private int tamanio;

    /**
     * Crea una pila vacía.
     */
    public Pila() {
        this.cima = null;
        this.tamanio = 0;
    }

    /**
     * Pone un dato encima de la pila.
     * Pasos:
     * 1. Se crea un nodo nuevo con el dato.
     * 2. El nuevo apunta a la cima actual (queda encima de ella).
     *    Si la pila estaba vacía, la cima es null y el nuevo apunta a null.
     * 3. El nuevo pasa a ser la cima y se suma 1 al tamaño.
     */
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    /**
     * Quita el dato de la cima y lo devuelve (null si está vacía).
     * Pasos:
     * 1. Si está vacía, se devuelve null.
     * 2. Se guarda el dato de la cima.
     * 3. La cima baja al nodo de abajo (su siguiente).
     * 4. Se resta 1 al tamaño y se devuelve el dato guardado.
     */
    public T desapilar() {
        if (cima == null) {
            return null;
        }
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    /**
     * Devuelve el dato de la cima sin quitarlo (null si está vacía).
     */
    public T verCima() {
        if (cima == null) {
            return null;
        }
        return cima.getDato();
    }

    /**
     * Devuelve true si la pila no tiene elementos.
     */
    public boolean estaVacia() {
        return tamanio == 0;
    }

    /**
     * Devuelve cuántos elementos tiene la pila.
     */
    public int tamanio() {
        return tamanio;
    }
}
