package estructuras;

// Pila (LIFO): el último que entra es el primero que sale.
// La cima es el primer nodo. Se usa para el historial de deshacer.
// Si está vacía, desapilar y verCima devuelven null.
public class Pila<T> {

    private Nodo<T> cima;
    private int tamanio;

    public Pila() {
        cima = null;
        tamanio = 0;
    }

    // El nuevo nodo queda encima de la cima actual.
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    // Quita la cima y la cima pasa a ser el nodo de abajo.
    public T desapilar() {
        if (cima == null) {
            return null;
        }
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    public T verCima() {
        if (cima == null) {
            return null;
        }
        return cima.getDato();
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    public int tamanio() {
        return tamanio;
    }
}
