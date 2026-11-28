package estructuras;

/**
 * Lista simplemente enlazada genérica.
 * Cada nodo conoce solo al siguiente, así que se recorre hacia adelante,
 * empezando siempre por la cabeza.
 *
 * En el proyecto se usa para guardar los trabajos de cada mes.
 *
 * Posiciones: empiezan en 0 (la cabeza es la posición 0).
 * Si se pide una posición inválida, se lanza IndexOutOfBoundsException.
 *
 * @param <T> tipo de los datos guardados
 */
public class ListaSimple<T> {

    // Primer nodo de la lista (null si la lista está vacía)
    private Nodo<T> cabeza;

    // Cantidad de elementos que hay en la lista
    private int tamanio;

    /**
     * Crea una lista vacía.
     */
    public ListaSimple() {
        this.cabeza = null;
        this.tamanio = 0;
    }

    /**
     * Agrega un dato al final de la lista.
     * Pasos:
     * 1. Se crea un nodo nuevo con el dato.
     * 2. Si la lista está vacía, ese nodo pasa a ser la cabeza.
     * 3. Si no, se recorre desde la cabeza hasta el último nodo
     *    (el que tiene siguiente == null) y se engancha el nuevo ahí.
     * 4. Se suma 1 al tamaño.
     */
    public void insertarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo<T> actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevo);
        }
        tamanio++;
    }

    /**
     * Inserta un dato en la posición indicada; los que estaban desde esa
     * posición en adelante se corren un lugar.
     * Posiciones válidas: de 0 a tamanio (tamanio = insertar al final).
     * Pasos:
     * 1. Se valida la posición; si es inválida se lanza la excepción.
     * 2. Si la posición es 0, el nuevo nodo apunta a la cabeza actual
     *    y pasa a ser la nueva cabeza.
     * 3. Si no, se avanza hasta el nodo ANTERIOR a la posición (posicion - 1).
     *    El nuevo nodo apunta al siguiente de ese anterior, y el anterior
     *    apunta al nuevo. Así el nuevo queda "en medio".
     * 4. Se suma 1 al tamaño.
     */
    public void insertarEn(int posicion, T dato) {
        if (posicion < 0 || posicion > tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        Nodo<T> nuevo = new Nodo<T>(dato);
        if (posicion == 0) {
            nuevo.setSiguiente(cabeza);
            cabeza = nuevo;
        } else {
            Nodo<T> anterior = cabeza;
            for (int i = 0; i < posicion - 1; i++) {
                anterior = anterior.getSiguiente();
            }
            nuevo.setSiguiente(anterior.getSiguiente());
            anterior.setSiguiente(nuevo);
        }
        tamanio++;
    }

    /**
     * Elimina el elemento de la posición indicada y lo devuelve.
     * Posiciones válidas: de 0 a tamanio - 1.
     * Pasos:
     * 1. Se valida la posición (si la lista está vacía, toda posición es inválida).
     * 2. Si la posición es 0, se guarda el dato de la cabeza y la cabeza
     *    pasa a ser su siguiente (el primer nodo queda desconectado).
     * 3. Si no, se avanza hasta el nodo ANTERIOR al que se quiere borrar.
     *    El anterior "salta" al eliminado: su siguiente pasa a ser el
     *    siguiente del eliminado. Si el eliminado era el último, ese
     *    siguiente es null y el anterior queda como nuevo último.
     * 4. Se resta 1 al tamaño y se devuelve el dato eliminado.
     */
    public T eliminarEn(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        T datoEliminado;
        if (posicion == 0) {
            datoEliminado = cabeza.getDato();
            cabeza = cabeza.getSiguiente();
        } else {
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

    /**
     * Devuelve (sin quitarlo) el dato que está en la posición indicada.
     * Pasos: se valida la posición y se avanza desde la cabeza
     * "posicion" veces; se devuelve el dato del nodo donde se llegó.
     */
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

    /**
     * Busca un dato y devuelve su posición, o -1 si no está.
     * Compara por referencia (==): busca ESE objeto exacto, no uno parecido.
     * Así dos trabajos con el mismo nombre no se confunden.
     * Pasos: se recorre desde la cabeza llevando un contador de posición;
     * si el dato del nodo actual es el buscado, se devuelve el contador.
     */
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

    /**
     * Devuelve cuántos elementos tiene la lista.
     */
    public int tamanio() {
        return tamanio;
    }

    /**
     * Devuelve true si la lista no tiene elementos.
     */
    public boolean estaVacia() {
        return tamanio == 0;
    }
}
