package estructuras;

/**
 * Lista doblemente enlazada genérica.
 * Cada nodo conoce al siguiente y al anterior, y la lista guarda tanto
 * la cabeza (primer nodo) como la cola (último nodo). Por eso se puede
 * recorrer del primero al último y del último al primero.
 *
 * En el proyecto se usa para la lista de meses (ver meses en orden inverso).
 *
 * Posiciones: empiezan en 0 (la cabeza es la posición 0).
 * Si se pide una posición inválida, se lanza IndexOutOfBoundsException.
 *
 * Regla que siempre se mantiene: para todo nodo X que tenga siguiente,
 * X.siguiente.anterior == X. Además cabeza.anterior == null y
 * cola.siguiente == null.
 *
 * @param <T> tipo de los datos guardados
 */
public class ListaDoble<T> {

    // Primer nodo (null si la lista está vacía)
    private NodoDoble<T> cabeza;

    // Último nodo (null si la lista está vacía)
    private NodoDoble<T> cola;

    // Cantidad de elementos
    private int tamanio;

    /**
     * Crea una lista vacía.
     */
    public ListaDoble() {
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

    /**
     * Agrega un dato al final de la lista.
     * Como guardamos la cola, no hace falta recorrer.
     * Pasos:
     * 1. Se crea el nodo nuevo.
     * 2. Si la lista está vacía, el nuevo es cabeza y cola a la vez.
     * 3. Si no: el nuevo apunta hacia atrás a la cola actual, la cola actual
     *    apunta hacia adelante al nuevo, y el nuevo pasa a ser la cola.
     * 4. Se suma 1 al tamaño.
     */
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

    /**
     * Inserta un dato en la posición indicada; los que estaban desde esa
     * posición en adelante se corren un lugar.
     * Posiciones válidas: de 0 a tamanio (tamanio = insertar al final).
     * Pasos:
     * 1. Se valida la posición.
     * 2. Si la posición es tamanio (incluye la lista vacía con posición 0),
     *    es lo mismo que insertar al final.
     * 3. Si la posición es 0 (y la lista no está vacía): el nuevo apunta
     *    hacia adelante a la cabeza, la cabeza apunta hacia atrás al nuevo,
     *    y el nuevo pasa a ser la cabeza.
     * 4. Si es en medio: se busca el nodo que HOY ocupa esa posición
     *    (llamado "actual") y su anterior. Se arreglan 4 enlaces:
     *      nuevo.anterior = anterior     nuevo.siguiente = actual
     *      anterior.siguiente = nuevo    actual.anterior = nuevo
     * 5. Se suma 1 al tamaño.
     */
    public void insertarEn(int posicion, T dato) {
        if (posicion < 0 || posicion > tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        if (posicion == tamanio) {
            // insertarAlFinal ya suma 1 al tamaño
            insertarAlFinal(dato);
            return;
        }
        NodoDoble<T> nuevo = new NodoDoble<T>(dato);
        if (posicion == 0) {
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
            cabeza = nuevo;
        } else {
            NodoDoble<T> actual = nodoEn(posicion);
            NodoDoble<T> anterior = actual.getAnterior();
            nuevo.setAnterior(anterior);
            nuevo.setSiguiente(actual);
            anterior.setSiguiente(nuevo);
            actual.setAnterior(nuevo);
        }
        tamanio++;
    }

    /**
     * Elimina el elemento de la posición indicada y lo devuelve.
     * Posiciones válidas: de 0 a tamanio - 1.
     * Pasos:
     * 1. Se valida la posición y se busca el nodo a eliminar.
     * 2. Enlace hacia adelante: si el eliminado tiene anterior, ese anterior
     *    ahora apunta al siguiente del eliminado; si no tiene anterior,
     *    era la cabeza, y la nueva cabeza es su siguiente.
     * 3. Enlace hacia atrás: si el eliminado tiene siguiente, ese siguiente
     *    ahora apunta hacia atrás al anterior del eliminado; si no tiene
     *    siguiente, era la cola, y la nueva cola es su anterior.
     *    (Si era el único elemento, cabeza y cola quedan en null.)
     * 4. Se desconecta el nodo eliminado (sus enlaces en null), se resta 1
     *    al tamaño y se devuelve el dato.
     */
    public T eliminarEn(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        NodoDoble<T> eliminado = nodoEn(posicion);
        NodoDoble<T> anterior = eliminado.getAnterior();
        NodoDoble<T> siguiente = eliminado.getSiguiente();

        // Arreglar el enlace que va hacia adelante
        if (anterior != null) {
            anterior.setSiguiente(siguiente);
        } else {
            cabeza = siguiente;
        }

        // Arreglar el enlace que va hacia atrás
        if (siguiente != null) {
            siguiente.setAnterior(anterior);
        } else {
            cola = anterior;
        }

        // Desconectar el nodo eliminado para que no apunte a la lista
        eliminado.setAnterior(null);
        eliminado.setSiguiente(null);

        tamanio--;
        return eliminado.getDato();
    }

    /**
     * Devuelve (sin quitarlo) el dato de la posición indicada,
     * contando desde la cabeza (0 = primero).
     */
    public T obtener(int posicion) {
        if (posicion < 0 || posicion >= tamanio) {
            throw new IndexOutOfBoundsException("Posicion invalida: " + posicion);
        }
        return nodoEn(posicion).getDato();
    }

    /**
     * Devuelve el dato de la posición indicada contando desde la COLA
     * (0 = último, 1 = penúltimo, ...). Sirve para mostrar en orden inverso.
     * Pasos: se valida la posición, se empieza en la cola y se retrocede
     * "posicion" veces usando el enlace anterior.
     */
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

    /**
     * Busca un dato y devuelve su posición (desde la cabeza), o -1 si no está.
     * Compara por referencia (==): busca ESE objeto exacto.
     */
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

    /**
     * Método auxiliar privado: devuelve el NODO de una posición ya validada.
     * Se avanza desde la cabeza "posicion" veces.
     */
    private NodoDoble<T> nodoEn(int posicion) {
        NodoDoble<T> actual = cabeza;
        for (int i = 0; i < posicion; i++) {
            actual = actual.getSiguiente();
        }
        return actual;
    }

    /**
     * Revisa que los enlaces estén bien en los dos sentidos.
     * Se usa en las pruebas: recorre hacia adelante comprobando que cada
     * siguiente apunte de vuelta con su anterior, que la cabeza no tenga
     * anterior, que el último nodo recorrido sea la cola y que la cantidad
     * de nodos sea igual al tamaño.
     */
    public boolean enlacesCorrectos() {
        if (cabeza == null || cola == null) {
            // Vacía: ambas deben ser null y el tamaño 0
            return cabeza == null && cola == null && tamanio == 0;
        }
        if (cabeza.getAnterior() != null || cola.getSiguiente() != null) {
            return false;
        }
        int contador = 1;
        NodoDoble<T> actual = cabeza;
        while (actual.getSiguiente() != null) {
            if (actual.getSiguiente().getAnterior() != actual) {
                return false;
            }
            actual = actual.getSiguiente();
            contador++;
        }
        return actual == cola && contador == tamanio;
    }
}
