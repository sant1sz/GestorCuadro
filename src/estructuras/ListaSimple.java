package estructuras;

// Lista simplemente enlazada. Se usa para los trabajos de cada mes.
// Las posiciones empiezan en 0. Si una posición no es válida se lanza
// IndexOutOfBoundsException.
public class ListaSimple<T> {

    private Nodo<T> cabeza;
    private int tamanio;

    public ListaSimple() {
        cabeza = null;
        tamanio = 0;
    }

    public void insertarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            // se avanza hasta el último nodo y se engancha el nuevo después
            Nodo<T> actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevo);
        }
        tamanio++;
    }

    // Inserta en la posición indicada (de 0 a tamanio) y corre los demás un lugar.
    public void insertarEn(int posicion, T dato) {
        if (posicion < 0 || posicion > tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (posicion == 0) {
            nuevo.setSiguiente(cabeza);
            cabeza = nuevo;
        } else {
            // se busca el nodo anterior y el nuevo queda entre él y su siguiente
            Nodo<T> anterior = cabeza;
            for (int i = 0; i < posicion - 1; i++) {
                anterior = anterior.getSiguiente();
            }
            nuevo.setSiguiente(anterior.getSiguiente());
            anterior.setSiguiente(nuevo);
        }
        tamanio++;
    }

    // Quita el elemento de la posición indicada y lo devuelve.
    public T eliminarEn(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        T datoEliminado;
        if (posicion == 0) {
            datoEliminado = cabeza.getDato();
            cabeza = cabeza.getSiguiente();
        } else {
            // el anterior "salta" al eliminado y apunta al siguiente de este
            Nodo<T> anterior = cabeza;
            for (int i = 0; i < posicion - 1; i++) {
                anterior = anterior.getSiguiente();
            }
            Nodo<T> eliminado = anterior.getSiguiente();
            datoEliminado = eliminado.getDato();
            anterior.setSiguiente(eliminado.getSiguiente());
        }
        tamanio--;
        return datoEliminado;
    }

    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < posicion; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    // Devuelve la posición del dato o -1 si no está.
    // Compara con == para encontrar ese objeto exacto y no otro con los mismos datos.
    public int indiceDe(T dato) {
        Nodo<T> actual = cabeza;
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
}
