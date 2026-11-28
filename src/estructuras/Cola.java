package estructuras;

// Cola (FIFO): el primero que entra es el primero que sale.
// Se entra por "fin" y se sale por "frente". Se usa para los resultados de búsqueda.
// Si está vacía, desencolar y verFrente devuelven null.
public class Cola<T> {

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamanio;

    public Cola() {
        frente = null;
        fin = null;
        tamanio = 0;
    }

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

    public T desencolar() {
        if (frente == null) {
            return null;
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        // si la cola quedó vacía, fin tampoco debe apuntar al nodo que salió
        if (frente == null) {
            fin = null;
        }
        tamanio--;
        return dato;
    }

    public T verFrente() {
        if (frente == null) {
            return null;
        }
        return frente.getDato();
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    public int tamanio() {
        return tamanio;
    }
}
