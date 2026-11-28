package pruebas;

import estructuras.Cola;
import estructuras.ListaDoble;
import estructuras.ListaSimple;
import estructuras.Pila;

/**
 * Pruebas automáticas de las estructuras (Nodo, ListaSimple, ListaDoble, Pila, Cola).
 * Prueba cada método, incluyendo casos borde, e imprime PASA o FALLA.
 */
public class PruebaEstructuras {

    private static int pasadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        probarListaSimple();
        probarListaDoble();
        probarPila();
        probarCola();

        System.out.println();
        System.out.println("===== RESUMEN =====");
        System.out.println("Pasaron: " + pasadas);
        System.out.println("Fallaron: " + fallidas);
    }

    // Imprime el resultado de una prueba y lleva la cuenta
    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            pasadas++;
            System.out.println("  [PASA]  " + nombre);
        } else {
            fallidas++;
            System.out.println("  [FALLA] " + nombre);
        }
    }

    // Convierte una ListaSimple en texto tipo "[a, b, c]" para comparar
    private static String texto(ListaSimple<Integer> lista) {
        String s = "[";
        for (int i = 0; i < lista.tamanio(); i++) {
            if (i > 0) {
                s = s + ", ";
            }
            s = s + lista.obtener(i);
        }
        return s + "]";
    }

    // Convierte una ListaDoble en texto recorriéndola hacia adelante
    private static String texto(ListaDoble<Integer> lista) {
        String s = "[";
        for (int i = 0; i < lista.tamanio(); i++) {
            if (i > 0) {
                s = s + ", ";
            }
            s = s + lista.obtener(i);
        }
        return s + "]";
    }

    // Convierte una ListaDoble en texto recorriéndola hacia atrás
    private static String textoInverso(ListaDoble<Integer> lista) {
        String s = "[";
        for (int i = 0; i < lista.tamanio(); i++) {
            if (i > 0) {
                s = s + ", ";
            }
            s = s + lista.obtenerDesdeFinal(i);
        }
        return s + "]";
    }

    // Revisa que los enlaces estén bien en los dos sentidos: obtener(i) recorre
    // desde la cabeza con "siguiente" y obtenerDesdeFinal recorre desde la cola
    // con "anterior". Si los enlaces están bien, el elemento i desde el inicio
    // es el mismo que el (tamanio - 1 - i) desde el final.
    private static <T> boolean enlacesBien(ListaDoble<T> lista) {
        int n = lista.tamanio();
        for (int i = 0; i < n; i++) {
            if (lista.obtener(i) != lista.obtenerDesdeFinal(n - 1 - i)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // LISTA SIMPLE
    // ------------------------------------------------------------------
    private static void probarListaSimple() {
        System.out.println("===== LISTA SIMPLE =====");
        ListaSimple<Integer> l = new ListaSimple<Integer>();

        // Lista vacía
        verificar("vacia: estaVacia() es true", l.estaVacia());
        verificar("vacia: tamanio() es 0", l.tamanio() == 0);
        verificar("vacia: indiceDe devuelve -1", l.indiceDe(5) == -1);
        verificar("vacia: obtener(0) lanza excepcion", lanzaObtener(l, 0));
        verificar("vacia: eliminarEn(0) lanza excepcion", lanzaEliminar(l, 0));
        verificar("vacia: insertarEn(1) lanza excepcion", lanzaInsertar(l, 1));

        // insertarEn(0) en lista vacía
        l.insertarEn(0, 10);
        verificar("insertarEn(0) en vacia -> [10]", texto(l).equals("[10]"));

        // Un solo elemento: eliminarlo deja la lista vacía
        Integer e = l.eliminarEn(0);
        verificar("eliminarEn(0) unico elemento devuelve 10", e == 10);
        verificar("tras eliminar unico, lista vacia", l.estaVacia() && texto(l).equals("[]"));

        // insertarAlFinal
        l.insertarAlFinal(1);
        l.insertarAlFinal(2);
        l.insertarAlFinal(3);
        verificar("insertarAlFinal 1,2,3 -> [1, 2, 3]", texto(l).equals("[1, 2, 3]"));
        verificar("tamanio() es 3", l.tamanio() == 3);
        verificar("estaVacia() es false", !l.estaVacia());

        // insertarEn: cabeza, medio y final
        l.insertarEn(0, 0);
        verificar("insertarEn(0) cabeza -> [0, 1, 2, 3]", texto(l).equals("[0, 1, 2, 3]"));
        l.insertarEn(2, 99);
        verificar("insertarEn(2) medio -> [0, 1, 99, 2, 3]", texto(l).equals("[0, 1, 99, 2, 3]"));
        l.insertarEn(5, 4);
        verificar("insertarEn(tamanio) final -> [0, 1, 99, 2, 3, 4]",
                texto(l).equals("[0, 1, 99, 2, 3, 4]"));
        verificar("insertarEn(-1) lanza excepcion", lanzaInsertar(l, -1));
        verificar("insertarEn(tamanio+1) lanza excepcion", lanzaInsertar(l, 7));

        // obtener
        verificar("obtener(0) es 0", l.obtener(0) == 0);
        verificar("obtener(ultimo) es 4", l.obtener(5) == 4);
        verificar("obtener(-1) lanza excepcion", lanzaObtener(l, -1));
        verificar("obtener(tamanio) lanza excepcion", lanzaObtener(l, 6));

        // eliminarEn: medio, cabeza y último
        verificar("eliminarEn(2) medio devuelve 99", l.eliminarEn(2) == 99);
        verificar("queda [0, 1, 2, 3, 4]", texto(l).equals("[0, 1, 2, 3, 4]"));
        verificar("eliminarEn(0) cabeza devuelve 0", l.eliminarEn(0) == 0);
        verificar("queda [1, 2, 3, 4]", texto(l).equals("[1, 2, 3, 4]"));
        verificar("eliminarEn(ultimo) devuelve 4", l.eliminarEn(3) == 4);
        verificar("queda [1, 2, 3]", texto(l).equals("[1, 2, 3]"));
        l.insertarAlFinal(5);
        verificar("insertarAlFinal tras borrar el ultimo -> [1, 2, 3, 5]",
                texto(l).equals("[1, 2, 3, 5]"));
        verificar("eliminarEn(-1) lanza excepcion", lanzaEliminar(l, -1));
        verificar("eliminarEn(tamanio) lanza excepcion", lanzaEliminar(l, 4));
        verificar("tamanio() sigue en 4 tras errores", l.tamanio() == 4);

        // indiceDe compara por referencia (==)
        ListaSimple<String> ls = new ListaSimple<String>();
        String juan1 = new String("Juan");
        String juan2 = new String("Juan");
        ls.insertarAlFinal(juan1);
        ls.insertarAlFinal(juan2);
        verificar("indiceDe(juan1) es 0", ls.indiceDe(juan1) == 0);
        verificar("indiceDe(juan2) es 1 (mismo texto, otro objeto)", ls.indiceDe(juan2) == 1);
        verificar("indiceDe(objeto que no esta) es -1", ls.indiceDe(new String("Juan")) == -1);
    }

    // ------------------------------------------------------------------
    // LISTA DOBLE
    // ------------------------------------------------------------------
    private static void probarListaDoble() {
        System.out.println();
        System.out.println("===== LISTA DOBLE =====");
        ListaDoble<Integer> l = new ListaDoble<Integer>();

        // Lista vacía
        verificar("vacia: estaVacia() es true", l.estaVacia());
        verificar("vacia: tamanio() es 0", l.tamanio() == 0);
        verificar("vacia: enlaces correctos", enlacesBien(l));
        verificar("vacia: indiceDe devuelve -1", l.indiceDe(5) == -1);
        verificar("vacia: obtener(0) lanza excepcion", lanzaObtener(l, 0));
        verificar("vacia: obtenerDesdeFinal(0) lanza excepcion", lanzaObtenerDesdeFinal(l, 0));
        verificar("vacia: eliminarEn(0) lanza excepcion", lanzaEliminar(l, 0));
        verificar("vacia: insertarEn(1) lanza excepcion", lanzaInsertar(l, 1));

        // insertarEn(0) en vacía y eliminar el único
        l.insertarEn(0, 10);
        verificar("insertarEn(0) en vacia -> [10]", texto(l).equals("[10]"));
        verificar("un elemento: enlaces correctos", enlacesBien(l));
        verificar("un elemento: obtenerDesdeFinal(0) es 10", l.obtenerDesdeFinal(0) == 10);
        verificar("eliminarEn(0) unico devuelve 10", l.eliminarEn(0) == 10);
        verificar("tras eliminar unico: vacia y enlaces correctos",
                l.estaVacia() && enlacesBien(l));

        // insertarAlFinal
        l.insertarAlFinal(1);
        l.insertarAlFinal(2);
        l.insertarAlFinal(3);
        verificar("insertarAlFinal 1,2,3 -> [1, 2, 3]", texto(l).equals("[1, 2, 3]"));
        verificar("inverso -> [3, 2, 1]", textoInverso(l).equals("[3, 2, 1]"));
        verificar("enlaces correctos", enlacesBien(l));

        // insertarEn: cabeza, medio y final
        l.insertarEn(0, 0);
        verificar("insertarEn(0) cabeza -> [0, 1, 2, 3]", texto(l).equals("[0, 1, 2, 3]"));
        verificar("  inverso -> [3, 2, 1, 0]", textoInverso(l).equals("[3, 2, 1, 0]"));
        verificar("  enlaces correctos", enlacesBien(l));
        l.insertarEn(2, 99);
        verificar("insertarEn(2) medio -> [0, 1, 99, 2, 3]", texto(l).equals("[0, 1, 99, 2, 3]"));
        verificar("  inverso -> [3, 2, 99, 1, 0]", textoInverso(l).equals("[3, 2, 99, 1, 0]"));
        verificar("  enlaces correctos", enlacesBien(l));
        l.insertarEn(5, 4);
        verificar("insertarEn(tamanio) final -> [0, 1, 99, 2, 3, 4]",
                texto(l).equals("[0, 1, 99, 2, 3, 4]"));
        verificar("  inverso -> [4, 3, 2, 99, 1, 0]", textoInverso(l).equals("[4, 3, 2, 99, 1, 0]"));
        verificar("  enlaces correctos", enlacesBien(l));
        verificar("insertarEn(-1) lanza excepcion", lanzaInsertar(l, -1));
        verificar("insertarEn(tamanio+1) lanza excepcion", lanzaInsertar(l, 7));

        // obtener y obtenerDesdeFinal
        verificar("obtener(0) es 0", l.obtener(0) == 0);
        verificar("obtener(ultimo) es 4", l.obtener(5) == 4);
        verificar("obtenerDesdeFinal(0) es 4", l.obtenerDesdeFinal(0) == 4);
        verificar("obtenerDesdeFinal(ultimo) es 0", l.obtenerDesdeFinal(5) == 0);
        verificar("obtener(-1) lanza excepcion", lanzaObtener(l, -1));
        verificar("obtener(tamanio) lanza excepcion", lanzaObtener(l, 6));
        verificar("obtenerDesdeFinal(-1) lanza excepcion", lanzaObtenerDesdeFinal(l, -1));
        verificar("obtenerDesdeFinal(tamanio) lanza excepcion", lanzaObtenerDesdeFinal(l, 6));

        // eliminarEn: medio, cabeza y último (revisando ambos sentidos)
        verificar("eliminarEn(2) medio devuelve 99", l.eliminarEn(2) == 99);
        verificar("  queda [0, 1, 2, 3, 4]", texto(l).equals("[0, 1, 2, 3, 4]"));
        verificar("  inverso [4, 3, 2, 1, 0]", textoInverso(l).equals("[4, 3, 2, 1, 0]"));
        verificar("  enlaces correctos", enlacesBien(l));
        verificar("eliminarEn(0) cabeza devuelve 0", l.eliminarEn(0) == 0);
        verificar("  queda [1, 2, 3, 4]", texto(l).equals("[1, 2, 3, 4]"));
        verificar("  inverso [4, 3, 2, 1]", textoInverso(l).equals("[4, 3, 2, 1]"));
        verificar("  enlaces correctos", enlacesBien(l));
        verificar("eliminarEn(ultimo) devuelve 4", l.eliminarEn(3) == 4);
        verificar("  queda [1, 2, 3]", texto(l).equals("[1, 2, 3]"));
        verificar("  inverso [3, 2, 1]", textoInverso(l).equals("[3, 2, 1]"));
        verificar("  enlaces correctos", enlacesBien(l));
        l.insertarAlFinal(5);
        verificar("insertarAlFinal tras borrar ultimo -> [1, 2, 3, 5] / inverso [5, 3, 2, 1]",
                texto(l).equals("[1, 2, 3, 5]") && textoInverso(l).equals("[5, 3, 2, 1]"));
        verificar("  enlaces correctos", enlacesBien(l));
        l.insertarEn(0, 7);
        l.eliminarEn(0);
        verificar("insertar y quitar en cabeza deja [1, 2, 3, 5] con enlaces bien",
                texto(l).equals("[1, 2, 3, 5]") && enlacesBien(l));
        verificar("eliminarEn(-1) lanza excepcion", lanzaEliminar(l, -1));
        verificar("eliminarEn(tamanio) lanza excepcion", lanzaEliminar(l, 4));
        verificar("tamanio() sigue en 4 tras errores", l.tamanio() == 4);

        // Vaciar toda la lista eliminando siempre el último
        while (!l.estaVacia()) {
            l.eliminarEn(l.tamanio() - 1);
        }
        verificar("vaciar eliminando el ultimo: vacia y enlaces correctos",
                l.estaVacia() && enlacesBien(l));
        l.insertarAlFinal(8);
        verificar("se puede volver a usar tras vaciar -> [8]",
                texto(l).equals("[8]") && enlacesBien(l));

        // Simulación de "deshacer eliminar mes": eliminar y reinsertar en su lugar
        ListaDoble<String> meses = new ListaDoble<String>();
        String ene = new String("Enero");
        String feb = new String("Febrero");
        String mar = new String("Marzo");
        meses.insertarAlFinal(ene);
        meses.insertarAlFinal(feb);
        meses.insertarAlFinal(mar);
        int pos = meses.indiceDe(feb);
        String quitado = meses.eliminarEn(pos);
        meses.insertarEn(pos, quitado);
        verificar("eliminar Febrero y reinsertarlo en su posicion original",
                meses.obtener(1) == feb && meses.tamanio() == 3 && enlacesBien(meses));
        verificar("indiceDe compara por referencia (otro 'Marzo' -> -1)",
                meses.indiceDe(new String("Marzo")) == -1 && meses.indiceDe(mar) == 2);
    }

    // ------------------------------------------------------------------
    // PILA
    // ------------------------------------------------------------------
    private static void probarPila() {
        System.out.println();
        System.out.println("===== PILA =====");
        Pila<Integer> p = new Pila<Integer>();

        verificar("vacia: estaVacia() es true", p.estaVacia());
        verificar("vacia: tamanio() es 0", p.tamanio() == 0);
        verificar("vacia: desapilar() devuelve null", p.desapilar() == null);
        verificar("vacia: verCima() devuelve null", p.verCima() == null);
        verificar("vacia: tamanio sigue en 0 tras desapilar vacia", p.tamanio() == 0);

        // Un solo elemento
        p.apilar(10);
        verificar("apilar(10): verCima es 10 y tamanio 1", p.verCima() == 10 && p.tamanio() == 1);
        verificar("desapilar() devuelve 10", p.desapilar() == 10);
        verificar("tras desapilar unico: vacia", p.estaVacia() && p.verCima() == null);

        // LIFO
        p.apilar(1);
        p.apilar(2);
        p.apilar(3);
        verificar("apilar 1,2,3: tamanio 3", p.tamanio() == 3);
        verificar("verCima es 3 (el ultimo apilado)", p.verCima() == 3);
        verificar("verCima no quita: tamanio sigue en 3", p.tamanio() == 3);
        verificar("desapilar -> 3", p.desapilar() == 3);
        verificar("desapilar -> 2", p.desapilar() == 2);
        p.apilar(4);
        verificar("apilar 4 en medio: desapilar -> 4", p.desapilar() == 4);
        verificar("desapilar -> 1", p.desapilar() == 1);
        verificar("al final queda vacia y desapilar da null", p.estaVacia() && p.desapilar() == null);
    }

    // ------------------------------------------------------------------
    // COLA
    // ------------------------------------------------------------------
    private static void probarCola() {
        System.out.println();
        System.out.println("===== COLA =====");
        Cola<Integer> c = new Cola<Integer>();

        verificar("vacia: estaVacia() es true", c.estaVacia());
        verificar("vacia: tamanio() es 0", c.tamanio() == 0);
        verificar("vacia: desencolar() devuelve null", c.desencolar() == null);
        verificar("vacia: verFrente() devuelve null", c.verFrente() == null);
        verificar("vacia: tamanio sigue en 0 tras desencolar vacia", c.tamanio() == 0);

        // Un solo elemento
        c.encolar(10);
        verificar("encolar(10): verFrente es 10 y tamanio 1", c.verFrente() == 10 && c.tamanio() == 1);
        verificar("desencolar() devuelve 10", c.desencolar() == 10);
        verificar("tras desencolar unico: vacia", c.estaVacia() && c.verFrente() == null);

        // Reusar después de vaciar (comprueba que 'fin' quedó en null)
        c.encolar(20);
        verificar("encolar tras vaciar: verFrente es 20", c.verFrente() == 20 && c.tamanio() == 1);
        c.desencolar();

        // FIFO
        c.encolar(1);
        c.encolar(2);
        c.encolar(3);
        verificar("encolar 1,2,3: tamanio 3", c.tamanio() == 3);
        verificar("verFrente es 1 (el primero encolado)", c.verFrente() == 1);
        verificar("verFrente no quita: tamanio sigue en 3", c.tamanio() == 3);
        verificar("desencolar -> 1", c.desencolar() == 1);
        c.encolar(4);
        verificar("encolar 4 en medio: desencolar -> 2", c.desencolar() == 2);
        verificar("desencolar -> 3", c.desencolar() == 3);
        verificar("desencolar -> 4", c.desencolar() == 4);
        verificar("al final queda vacia y desencolar da null", c.estaVacia() && c.desencolar() == null);
    }

    // ------------------------------------------------------------------
    // Auxiliares: devuelven true si la operación lanza IndexOutOfBoundsException
    // ------------------------------------------------------------------
    private static boolean lanzaObtener(ListaSimple<Integer> l, int pos) {
        try {
            l.obtener(pos);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }

    private static boolean lanzaEliminar(ListaSimple<Integer> l, int pos) {
        try {
            l.eliminarEn(pos);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }

    private static boolean lanzaInsertar(ListaSimple<Integer> l, int pos) {
        try {
            l.insertarEn(pos, 0);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }

    private static boolean lanzaObtener(ListaDoble<Integer> l, int pos) {
        try {
            l.obtener(pos);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }

    private static boolean lanzaObtenerDesdeFinal(ListaDoble<Integer> l, int pos) {
        try {
            l.obtenerDesdeFinal(pos);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }

    private static boolean lanzaEliminar(ListaDoble<Integer> l, int pos) {
        try {
            l.eliminarEn(pos);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }

    private static boolean lanzaInsertar(ListaDoble<Integer> l, int pos) {
        try {
            l.insertarEn(pos, 0);
            return false;
        } catch (IndexOutOfBoundsException ex) {
            return true;
        }
    }
}
