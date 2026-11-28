package estructuras;

// Lista doblemente enlazada. Se usa para la lista de meses.
// Guarda la cabeza y la cola, así se puede recorrer en los dos sentidos.
// Las posiciones empiezan en 0. Si una posición no es válida se lanza
// IndexOutOfBoundsException.
public class ListaDoble<T> {

    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private int tamanio;

    public ListaDoble() {
        cabeza = null;
        cola = null;
        tamanio = 0;
    }

    // Como se guarda la cola, no hay que recorrer la lista.
    public void insertarAlFinal(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<T>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setAnterior(cola);
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamanio++;
    }

    // Inserta en la posición indicada (de 0 a tamanio) y corre los demás un lugar.
    public void insertarEn(int posicion, T dato) {
        if (posicion < 0 || posicion > tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        if (posicion == tamanio) {
            insertarAlFinal(dato);
            return;
        }
        NodoDoble<T> nuevo = new NodoDoble<T>(dato);
        if (posicion == 0) {
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
            cabeza = nuevo;
        } else {
            // el nuevo queda entre el nodo que hoy está en esa posición y su anterior;
            // se arreglan los 4 enlaces
            NodoDoble<T> actual = nodoEn(posicion);
            NodoDoble<T> anterior = actual.getAnterior();
            nuevo.setAnterior(anterior);
            nuevo.setSiguiente(actual);
            anterior.setSiguiente(nuevo);
            actual.setAnterior(nuevo);
        }
        tamanio++;
    }

    // Quita el elemento de la posición indicada y lo devuelve.
    public T eliminarEn(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        NodoDoble<T> eliminado = nodoEn(posicion);
        NodoDoble<T> anterior = eliminado.getAnterior();
        NodoDoble<T> siguiente = eliminado.getSiguiente();

        // enlace hacia adelante: si no hay anterior, el eliminado era la cabeza
        if (anterior != null) {
            anterior.setSiguiente(siguiente);
        } else {
            cabeza = siguiente;
        }

        // enlace hacia atrás: si no hay siguiente, el eliminado era la cola
        if (siguiente != null) {
            siguiente.setAnterior(anterior);
        } else {
            cola = anterior;
        }

        eliminado.setAnterior(null);
        eliminado.setSiguiente(null);
        tamanio--;
        return eliminado.getDato();
    }

    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        return nodoEn(posicion).getDato();
    }

    // Cuenta desde el final: 0 es el último. Recorre hacia atrás desde la cola.
    public T obtenerDesdeFinal(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        NodoDoble<T> actual = cola;
        for (int i = 0; i < posicion; i++) {
            actual = actual.getAnterior();
        }
        return actual.getDato();
    }

    // Devuelve la posición del dato o -1 si no está. Compara con == (el mismo objeto).
    public int indiceDe(T dato) {
        NodoDoble<T> actual = cabeza;
        int posicion = 0;
        while (actual != null) {
            if (actual.getDato() == dato) {
                return posicion;
            }
            actual = actual.getSiguiente();
            posicion++;
        }
        return -1;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    // Devuelve el nodo de una posición que ya fue validada.
    private NodoDoble<T> nodoEn(int posicion) {
        NodoDoble<T> actual = cabeza;
        for (int i = 0; i < posicion; i++) {
            actual = actual.getSiguiente();
        }
        return actual;
    }
}
