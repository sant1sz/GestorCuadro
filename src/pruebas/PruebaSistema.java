package pruebas;

import java.time.LocalDate;

import estructuras.Cola;
import logica.Sistema;
import modelo.Coincidencia;
import modelo.Mes;
import modelo.Trabajo;

/**
 * Pruebas automáticas de Sistema (CRUD, búsqueda y deshacer).
 * Imprime PASA o FALLA por cada prueba y un resumen al final.
 */
public class PruebaSistema {

    private static int pasadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        probarMeses();
        probarRegistrarYBuscar();
        probarEliminarConPosicionDesactualizada();
        probarModificar();
        probarDeshacerCadaTipo();
        probarCadenaDeshacer();
        probarOperacionesSobreMesEliminado();
        probarBusquedaSinTildes();
        probarLimpiarHistorial();

        System.out.println();
        System.out.println("===== RESUMEN =====");
        System.out.println("Pasaron: " + pasadas);
        System.out.println("Fallaron: " + fallidas);
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            pasadas++;
            System.out.println("  [PASA]  " + nombre);
        } else {
            fallidas++;
            System.out.println("  [FALLA] " + nombre);
        }
    }

    private static boolean igual(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static Trabajo crear(String nombre, double total, double materiales, double envio) {
        Trabajo t = new Trabajo(nombre, "cliente@correo.com", "3001234567", "Calle 10 # 20-30",
                "Medellin", "40x60", "foto.jpg", LocalDate.of(2027, 3, 15), total, materiales);
        t.setCostoEnvio(envio);
        return t;
    }

    /**
     * "Foto" en texto de TODO el sistema: cada mes en orden, su publicidad,
     * sus cálculos y cada trabajo completo (id, posición y todos los campos).
     * Si dos fotos son iguales, el sistema está exactamente igual.
     */
    private static String foto(Sistema s) {
        String texto = "";
        for (int i = 0; i < s.cantidadMeses(); i++) {
            Mes m = s.obtenerMes(i);
            texto = texto + "[" + i + "] " + m.getNombre()
                    + " pub=" + m.getGastoPublicidad()
                    + " env=" + m.calcularGastoEnvios()
                    + " mat=" + m.calcularGastoMateriales()
                    + " ing=" + m.calcularIngresos()
                    + " gan=" + m.calcularGanancia() + "\n";
            for (int j = 0; j < m.getTrabajos().tamanio(); j++) {
                texto = texto + "   (" + j + ") " + m.getTrabajos().obtener(j).toString() + "\n";
            }
        }
        return texto;
    }

    // Ids de los trabajos de un mes en orden, ej. "1,3,4"
    private static String ids(Mes m) {
        String texto = "";
        for (int j = 0; j < m.getTrabajos().tamanio(); j++) {
            if (j > 0) {
                texto = texto + ",";
            }
            texto = texto + m.getTrabajos().obtener(j).getId();
        }
        return texto;
    }

    // Nombres de los meses en orden, ej. "Enero,Febrero"
    private static String nombresMeses(Sistema s) {
        String texto = "";
        for (int i = 0; i < s.cantidadMeses(); i++) {
            if (i > 0) {
                texto = texto + ",";
            }
            texto = texto + s.obtenerMes(i).getNombre();
        }
        return texto;
    }

    // Pasa la cola a texto "mes#id@pos | ..." (la vacía al recorrerla)
    private static String textoCola(Cola<Coincidencia> cola) {
        String texto = "";
        while (!cola.estaVacia()) {
            Coincidencia c = cola.desencolar();
            if (!texto.isEmpty()) {
                texto = texto + " | ";
            }
            texto = texto + c.getMes().getNombre() + "#" + c.getTrabajo().getId() + "@" + c.getPosicion();
        }
        return texto;
    }

    // ------------------------------------------------------------------
    private static void probarMeses() {
        System.out.println("===== MESES =====");
        Sistema s = new Sistema();
        verificar("sistema nuevo: 0 meses", s.cantidadMeses() == 0);
        verificar("deshacer con pila vacia devuelve null", s.deshacer() == null);
        verificar("hayAccionesParaDeshacer es false al inicio", !s.hayAccionesParaDeshacer());

        verificar("agregarMes(Enero 2027) = true", s.agregarMes("Enero 2027"));
        verificar("agregarMes(Febrero 2027) = true", s.agregarMes("Febrero 2027"));
        verificar("agregarMes(Marzo 2027) = true", s.agregarMes("Marzo 2027"));
        verificar("no se repite: 'Enero 2027' = false", !s.agregarMes("Enero 2027"));
        verificar("no se repite: '  enero 2027 ' = false", !s.agregarMes("  enero 2027 "));
        verificar("no se repite: 'FEBRERO 2027' = false", !s.agregarMes("FEBRERO 2027"));
        verificar("nombre vacio = false", !s.agregarMes("   "));
        verificar("nombre null = false", !s.agregarMes(null));
        verificar("hay 3 meses", s.cantidadMeses() == 3);

        verificar("buscarMes ignora mayusculas y espacios", s.buscarMes(" marzo 2027") == s.obtenerMes(2));
        verificar("buscarMes de uno que no existe = null", s.buscarMes("Abril 2027") == null);
        verificar("buscarMes vacio = null", s.buscarMes("") == null);

        verificar("obtenerMes en orden: Enero, Febrero, Marzo",
                nombresMeses(s).equals("Enero 2027,Febrero 2027,Marzo 2027"));
        verificar("obtenerMesDesdeFinal: Marzo, Febrero, Enero",
                s.obtenerMesDesdeFinal(0).getNombre().equals("Marzo 2027")
                        && s.obtenerMesDesdeFinal(1).getNombre().equals("Febrero 2027")
                        && s.obtenerMesDesdeFinal(2).getNombre().equals("Enero 2027"));

        // Los intentos fallidos no apilaron nada: solo hay 3 acciones
        s.deshacer();
        s.deshacer();
        s.deshacer();
        verificar("los 3 intentos fallidos no se apilaron (tras 3 deshacer, pila vacia)",
                s.deshacer() == null && s.cantidadMeses() == 0);
    }

    // ------------------------------------------------------------------
    private static void probarRegistrarYBuscar() {
        System.out.println();
        System.out.println("===== REGISTRAR Y BUSCAR =====");
        Sistema s = new Sistema();
        s.agregarMes("Enero 2027");
        s.agregarMes("Febrero 2027");
        Mes ene = s.obtenerMes(0);
        Mes feb = s.obtenerMes(1);

        // Juan Perez 2 veces en Enero (con Ana en medio) y 1 vez en Febrero
        Trabajo j1 = crear("Juan Perez", 100000, 20000, 5000);
        Trabajo ana = crear("Ana Gomez", 200000, 30000, 0);
        Trabajo j2 = crear("Juan Perez", 150000, 25000, 8000);
        Trabajo j3 = crear("Juan Perez", 120000, 10000, 0);
        verificar("registrar 4 trabajos = true",
                s.registrarTrabajo(ene, j1) && s.registrarTrabajo(ene, ana)
                        && s.registrarTrabajo(ene, j2) && s.registrarTrabajo(feb, j3));
        verificar("ids autoincrementales 1, 2, 3, 4",
                j1.getId() == 1 && ana.getId() == 2 && j2.getId() == 3 && j3.getId() == 4);
        verificar("Enero tiene ids 1,2,3 y Febrero 4", ids(ene).equals("1,2,3") && ids(feb).equals("4"));
        verificar("registrar null = false", !s.registrarTrabajo(ene, null));
        verificar("registrar en mes que no esta en el sistema = false",
                !s.registrarTrabajo(new Mes("Otro"), crear("X", 1000, 0, 0)));

        // Búsqueda
        Cola<Coincidencia> r = s.buscarTrabajosPorNombre("juan");
        verificar("buscar 'juan' encuentra 3", r.tamanio() == 3);
        verificar("  en orden: Enero#1@0, Enero#3@2, Febrero#4@0",
                textoCola(r).equals("Enero 2027#1@0 | Enero 2027#3@2 | Febrero 2027#4@0"));
        verificar("buscar '  JUAN perez ' encuentra 3", s.buscarTrabajosPorNombre("  JUAN perez ").tamanio() == 3);
        verificar("buscar 'gomez' encuentra solo a Ana",
                textoCola(s.buscarTrabajosPorNombre("gomez")).equals("Enero 2027#2@1"));
        verificar("buscar '' devuelve cola vacia", s.buscarTrabajosPorNombre("").estaVacia());
        verificar("buscar '   ' devuelve cola vacia", s.buscarTrabajosPorNombre("   ").estaVacia());
        verificar("buscar null devuelve cola vacia", s.buscarTrabajosPorNombre(null).estaVacia());
        verificar("buscar 'pedro' devuelve cola vacia", s.buscarTrabajosPorNombre("pedro").estaVacia());

        // Eliminar SOLO una ocurrencia (la segunda: Juan #3 en Enero)
        Cola<Coincidencia> r2 = s.buscarTrabajosPorNombre("juan");
        r2.desencolar();
        Coincidencia segunda = r2.desencolar();
        verificar("eliminar la 2a coincidencia (Juan #3) = true", s.eliminarTrabajo(segunda));
        verificar("ahora 'juan' encuentra 2: Enero#1 y Febrero#4",
                textoCola(s.buscarTrabajosPorNombre("juan")).equals("Enero 2027#1@0 | Febrero 2027#4@0"));
        verificar("Enero queda con ids 1,2 y Febrero con 4", ids(ene).equals("1,2") && ids(feb).equals("4"));
        verificar("eliminar la misma coincidencia otra vez = false", !s.eliminarTrabajo(segunda));
        verificar("eliminar null = false", !s.eliminarTrabajo(null));
    }

    // ------------------------------------------------------------------
    private static void probarEliminarConPosicionDesactualizada() {
        System.out.println();
        System.out.println("===== POSICION DESACTUALIZADA EN LA COINCIDENCIA =====");
        Sistema s = new Sistema();
        s.agregarMes("Enero 2027");
        Mes ene = s.obtenerMes(0);
        s.registrarTrabajo(ene, crear("Juan", 1000, 0, 0));   // id 1, pos 0
        s.registrarTrabajo(ene, crear("Ana", 1000, 0, 0));    // id 2, pos 1
        s.registrarTrabajo(ene, crear("Juan", 1000, 0, 0));   // id 3, pos 2

        // Se buscan las dos coincidencias ANTES de borrar
        Cola<Coincidencia> r = s.buscarTrabajosPorNombre("juan");
        Coincidencia primera = r.desencolar();   // id 1, pos 0
        Coincidencia segunda = r.desencolar();   // id 3, pos 2 (quedará desactualizada)
        String antes = foto(s);

        s.eliminarTrabajo(primera);
        // Ahora el id 3 está en la posición 1, pero la coincidencia dice 2
        verificar("la coincidencia guarda pos 2 pero el trabajo ya esta en la 1",
                segunda.getPosicion() == 2 && ene.getTrabajos().indiceDe(segunda.getTrabajo()) == 1);
        verificar("eliminar con posicion desactualizada borra el trabajo correcto (id 3)",
                s.eliminarTrabajo(segunda) && ids(ene).equals("2"));

        // Deshacer las dos eliminaciones devuelve todo a su lugar
        s.deshacer();
        verificar("deshacer: id 3 vuelve a la posicion 1 (donde estaba al borrarlo)", ids(ene).equals("2,3"));
        s.deshacer();
        verificar("deshacer: id 1 vuelve a la posicion 0 -> 1,2,3", ids(ene).equals("1,2,3"));
        verificar("el sistema queda exactamente igual que antes", foto(s).equals(antes));
    }

    // ------------------------------------------------------------------
    private static void probarModificar() {
        System.out.println();
        System.out.println("===== MODIFICAR =====");
        Sistema s = new Sistema();
        s.agregarMes("Enero 2027");
        Mes ene = s.obtenerMes(0);
        s.registrarTrabajo(ene, crear("Ana", 100000, 10000, 0));       // id 1
        Trabajo juan = crear("Juan", 200000, 50000, 10000);
        s.registrarTrabajo(ene, juan);                                   // id 2
        s.registrarTrabajo(ene, crear("Luis", 300000, 20000, 0));      // id 3
        String antes = foto(s);
        double gananciaAntes = ene.calcularGanancia();

        // Main arma "datosNuevos" con lo que escribió el usuario
        Trabajo datos = juan.copiar();
        datos.setNombre("Juan Perez");
        datos.setTotalPagar(250000);
        datos.setCostoEnvio(15000);
        datos.setGuia("G-77");
        datos.setId(99);   // trae otro id: NO debe aplicarse

        Coincidencia c = s.buscarTrabajosPorNombre("juan").desencolar();
        verificar("modificarTrabajo = true", s.modificarTrabajo(c, datos));
        verificar("se modifico el MISMO objeto (sigue en la posicion 1)", ene.getTrabajos().obtener(1) == juan);
        verificar("los datos cambiaron",
                juan.getNombre().equals("Juan Perez") && igual(juan.getTotalPagar(), 250000)
                        && igual(juan.getCostoEnvio(), 15000) && juan.getGuia().equals("G-77"));
        verificar("el id NO cambio (sigue en 2 aunque datosNuevos traia 99)", juan.getId() == 2);
        verificar("el objeto datosNuevos no quedo dentro del mes", ene.getTrabajos().indiceDe(datos) == -1);
        verificar("los calculos del mes se actualizan (+50000 ingreso, +5000 envio)",
                igual(ene.calcularGanancia(), gananciaAntes + 50000 - 5000));
        verificar("modificar con datosNuevos null = false", !s.modificarTrabajo(c, null));
        verificar("modificar con coincidencia null = false", !s.modificarTrabajo(null, datos));

        String mensaje = s.deshacer();
        verificar("deshacer modificar devuelve el texto correcto",
                "Se deshizo: modificar trabajo de Juan (Enero 2027)".equals(mensaje));
        verificar("tras deshacer: nombre, montos, guia e id como antes",
                juan.getNombre().equals("Juan") && igual(juan.getTotalPagar(), 200000)
                        && igual(juan.getCostoEnvio(), 10000) && juan.getGuia().equals("") && juan.getId() == 2);
        verificar("tras deshacer: sistema exactamente igual que antes", foto(s).equals(antes));

        // Modificar un trabajo que ya fue eliminado = false
        s.eliminarTrabajo(c);
        verificar("modificar un trabajo ya eliminado = false", !s.modificarTrabajo(c, datos));
    }

    // ------------------------------------------------------------------
    private static void probarDeshacerCadaTipo() {
        System.out.println();
        System.out.println("===== DESHACER CADA TIPO DE ACCION =====");
        Sistema s = new Sistema();
        s.agregarMes("Enero 2027");
        s.agregarMes("Febrero 2027");
        s.agregarMes("Marzo 2027");
        Mes ene = s.obtenerMes(0);
        Mes feb = s.obtenerMes(1);
        s.registrarTrabajo(ene, crear("Ana", 100000, 10000, 5000));
        s.registrarTrabajo(ene, crear("Juan", 200000, 20000, 0));
        s.registrarTrabajo(ene, crear("Luis", 300000, 30000, 7000));
        s.registrarTrabajo(feb, crear("Sofia", 150000, 15000, 0));
        s.agregarGastoPublicidad(ene, 40000);
        String antes;
        String mensaje;

        // REGISTRAR_TRABAJO
        antes = foto(s);
        s.registrarTrabajo(ene, crear("Pedro", 50000, 5000, 0));
        mensaje = s.deshacer();
        verificar("deshacer REGISTRAR: mensaje", "Se deshizo: registrar trabajo de Pedro (Enero 2027)".equals(mensaje));
        verificar("deshacer REGISTRAR: sistema igual que antes", foto(s).equals(antes));

        // ELIMINAR_TRABAJO (el del medio)
        antes = foto(s);
        Coincidencia cJuan = s.buscarTrabajosPorNombre("juan").desencolar();
        s.eliminarTrabajo(cJuan);
        verificar("tras eliminar a Juan, Enero tiene ids 1,3", ids(ene).equals("1,3"));
        mensaje = s.deshacer();
        verificar("deshacer ELIMINAR_TRABAJO: mensaje", "Se deshizo: eliminar trabajo de Juan (Enero 2027)".equals(mensaje));
        verificar("deshacer ELIMINAR_TRABAJO: Juan vuelve a la posicion 1 (ids 1,2,3)", ids(ene).equals("1,2,3"));
        verificar("deshacer ELIMINAR_TRABAJO: sistema igual que antes", foto(s).equals(antes));

        // ELIMINAR_TRABAJO de la cabeza y del último
        antes = foto(s);
        s.eliminarTrabajo(s.buscarTrabajosPorNombre("ana").desencolar());
        s.eliminarTrabajo(s.buscarTrabajosPorNombre("luis").desencolar());
        verificar("eliminar cabeza y ultimo deja solo id 2", ids(ene).equals("2"));
        s.deshacer();
        s.deshacer();
        verificar("deshacer ambos: vuelven a cabeza y final, sistema igual", foto(s).equals(antes));

        // MODIFICAR_TRABAJO
        antes = foto(s);
        Coincidencia cLuis = s.buscarTrabajosPorNombre("luis").desencolar();
        Trabajo datos = cLuis.getTrabajo().copiar();
        datos.setCostoMateriales(99000);
        s.modificarTrabajo(cLuis, datos);
        mensaje = s.deshacer();
        verificar("deshacer MODIFICAR: mensaje", "Se deshizo: modificar trabajo de Luis (Enero 2027)".equals(mensaje));
        verificar("deshacer MODIFICAR: sistema igual que antes", foto(s).equals(antes));

        // AGREGAR_MES
        antes = foto(s);
        s.agregarMes("Abril 2027");
        mensaje = s.deshacer();
        verificar("deshacer AGREGAR_MES: mensaje", "Se deshizo: agregar mes Abril 2027".equals(mensaje));
        verificar("deshacer AGREGAR_MES: sistema igual que antes", foto(s).equals(antes));
        verificar("  y ya se puede volver a crear 'Abril 2027'", s.agregarMes("Abril 2027"));
        s.deshacer();

        // ELIMINAR_MES (el del medio, con trabajos)
        antes = foto(s);
        s.eliminarMes(feb);
        verificar("tras eliminar Febrero quedan Enero,Marzo", nombresMeses(s).equals("Enero 2027,Marzo 2027"));
        verificar("  y orden inverso Marzo,Enero",
                s.obtenerMesDesdeFinal(0).getNombre().equals("Marzo 2027")
                        && s.obtenerMesDesdeFinal(1).getNombre().equals("Enero 2027"));
        verificar("  y la busqueda ya no encuentra a Sofia", s.buscarTrabajosPorNombre("sofia").estaVacia());
        mensaje = s.deshacer();
        verificar("deshacer ELIMINAR_MES: mensaje", "Se deshizo: eliminar mes Febrero 2027".equals(mensaje));
        verificar("deshacer ELIMINAR_MES: Febrero vuelve a la posicion 1",
                nombresMeses(s).equals("Enero 2027,Febrero 2027,Marzo 2027") && s.obtenerMes(1) == feb);
        verificar("  con su trabajo (Sofia, id 4)", ids(feb).equals("4"));
        verificar("deshacer ELIMINAR_MES: sistema igual que antes", foto(s).equals(antes));

        // ELIMINAR_MES de la cabeza y del último
        antes = foto(s);
        s.eliminarMes(s.obtenerMes(0));
        s.eliminarMes(s.obtenerMes(1));
        verificar("eliminar primer y ultimo mes deja solo Febrero", nombresMeses(s).equals("Febrero 2027"));
        s.deshacer();
        s.deshacer();
        verificar("deshacer ambos: sistema igual que antes", foto(s).equals(antes));

        // AGREGAR_PUBLICIDAD
        antes = foto(s);
        double gananciaAntes = ene.calcularGanancia();
        verificar("agregar publicidad 25000 = true", s.agregarGastoPublicidad(ene, 25000));
        verificar("  publicidad = 65000 y ganancia baja 25000",
                igual(ene.getGastoPublicidad(), 65000) && igual(ene.calcularGanancia(), gananciaAntes - 25000));
        verificar("publicidad 0 = false", !s.agregarGastoPublicidad(ene, 0));
        verificar("publicidad negativa = false", !s.agregarGastoPublicidad(ene, -100));
        mensaje = s.deshacer();
        verificar("deshacer PUBLICIDAD: mensaje",
                "Se deshizo: agregar publicidad de $25.000 (Enero 2027)".equals(mensaje));
        verificar("deshacer PUBLICIDAD: publicidad 40000 y ganancia como antes",
                igual(ene.getGastoPublicidad(), 40000) && igual(ene.calcularGanancia(), gananciaAntes));
        verificar("deshacer PUBLICIDAD: sistema igual que antes (los invalidos no se apilaron)",
                foto(s).equals(antes));

        // Deshacer todo lo que queda: 3 meses + 4 registros + 1 publicidad = 8 acciones
        int deshechas = 0;
        while (s.deshacer() != null) {
            deshechas++;
        }
        verificar("quedaban 8 acciones iniciales (3 meses, 4 trabajos, 1 publicidad)", deshechas == 8);
        verificar("al deshacer todo el sistema queda vacio", s.cantidadMeses() == 0);
        verificar("deshacer con pila vacia devuelve null", s.deshacer() == null);
    }

    // ------------------------------------------------------------------
    private static void probarCadenaDeshacer() {
        System.out.println();
        System.out.println("===== CADENA: agregar mes -> 2 trabajos -> eliminar mes -> deshacer x4 =====");
        Sistema s = new Sistema();

        s.agregarMes("Marzo 2027");
        Mes mar = s.obtenerMes(0);
        s.registrarTrabajo(mar, crear("Juan", 100000, 20000, 5000));
        s.registrarTrabajo(mar, crear("Ana", 200000, 30000, 0));
        String conTrabajos = foto(s);
        verificar("paso 1-3: Marzo con trabajos 1,2", s.cantidadMeses() == 1 && ids(mar).equals("1,2"));

        s.eliminarMes(mar);
        verificar("paso 4: Marzo eliminado, 0 meses", s.cantidadMeses() == 0);
        verificar("  la busqueda no encuentra a nadie", s.buscarTrabajosPorNombre("a").estaVacia());

        String m1 = s.deshacer();
        verificar("deshacer 1: " + m1, "Se deshizo: eliminar mes Marzo 2027".equals(m1));
        verificar("  Marzo vuelve con sus 2 trabajos, todo igual",
                s.cantidadMeses() == 1 && s.obtenerMes(0) == mar && foto(s).equals(conTrabajos));

        String m2 = s.deshacer();
        verificar("deshacer 2: " + m2, "Se deshizo: registrar trabajo de Ana (Marzo 2027)".equals(m2));
        verificar("  Marzo queda solo con Juan (id 1)", ids(mar).equals("1"));
        verificar("  calculos: ingresos 100000, ganancia 75000",
                igual(mar.calcularIngresos(), 100000) && igual(mar.calcularGanancia(), 75000));

        String m3 = s.deshacer();
        verificar("deshacer 3: " + m3, "Se deshizo: registrar trabajo de Juan (Marzo 2027)".equals(m3));
        verificar("  Marzo queda sin trabajos", mar.cantidadTrabajos() == 0 && s.cantidadMeses() == 1);

        String m4 = s.deshacer();
        verificar("deshacer 4: " + m4, "Se deshizo: agregar mes Marzo 2027".equals(m4));
        verificar("  no queda ningun mes", s.cantidadMeses() == 0);

        verificar("deshacer 5: pila vacia -> null", s.deshacer() == null);

        // Los ids no se reutilizan después de deshacer un registro
        s.agregarMes("Abril 2027");
        Trabajo nuevo = crear("Luis", 1000, 0, 0);
        s.registrarTrabajo(s.obtenerMes(0), nuevo);
        verificar("el siguiente trabajo recibe id 3 (los ids no se reutilizan)", nuevo.getId() == 3);
    }

    // ------------------------------------------------------------------
    private static void probarOperacionesSobreMesEliminado() {
        System.out.println();
        System.out.println("===== OPERACIONES SOBRE UN MES ELIMINADO =====");
        Sistema s = new Sistema();
        s.agregarMes("Enero 2027");
        Mes ene = s.obtenerMes(0);
        s.registrarTrabajo(ene, crear("Juan", 1000, 0, 0));
        Coincidencia c = s.buscarTrabajosPorNombre("juan").desencolar();
        s.eliminarMes(ene);
        String antes = foto(s);

        verificar("eliminar otra vez el mismo mes = false", !s.eliminarMes(ene));
        verificar("eliminarMes(null) = false", !s.eliminarMes(null));
        verificar("registrar en mes eliminado = false", !s.registrarTrabajo(ene, crear("X", 1000, 0, 0)));
        verificar("publicidad en mes eliminado = false", !s.agregarGastoPublicidad(ene, 1000));
        verificar("eliminar trabajo de mes eliminado = false", !s.eliminarTrabajo(c));
        verificar("modificar trabajo de mes eliminado = false",
                !s.modificarTrabajo(c, c.getTrabajo().copiar()));
        verificar("nada de eso cambio el sistema", foto(s).equals(antes));
        verificar("el proximo deshacer es el de 'eliminar mes' (no se apilo nada mas)",
                "Se deshizo: eliminar mes Enero 2027".equals(s.deshacer()));
    }

    // ------------------------------------------------------------------
    private static void probarBusquedaSinTildes() {
        System.out.println();
        System.out.println("===== BUSQUEDA SIN TILDES =====");
        Sistema s = new Sistema();
        s.agregarMes("Enero 2027");
        Mes ene = s.obtenerMes(0);
        s.registrarTrabajo(ene, crear("Juan Pérez", 1000, 0, 0));      // id 1
        s.registrarTrabajo(ene, crear("María Gómez", 1000, 0, 0));     // id 2
        s.registrarTrabajo(ene, crear("Raúl Güiza", 1000, 0, 0));      // id 3
        s.registrarTrabajo(ene, crear("Ángela Ríos", 1000, 0, 0));     // id 4
        s.registrarTrabajo(ene, crear("Ana Peña", 1000, 0, 0));        // id 5
        s.registrarTrabajo(ene, crear("Ana Pena", 1000, 0, 0));        // id 6

        verificar("'perez' encuentra 'Juan Perez' con tilde",
                textoCola(s.buscarTrabajosPorNombre("perez")).equals("Enero 2027#1@0"));
        verificar("'PEREZ' (mayusculas) tambien",
                textoCola(s.buscarTrabajosPorNombre("PEREZ")).equals("Enero 2027#1@0"));
        verificar("'Pérez' (con tilde) tambien",
                textoCola(s.buscarTrabajosPorNombre("Pérez")).equals("Enero 2027#1@0"));
        verificar("'PÉREZ' (mayuscula con tilde) tambien",
                textoCola(s.buscarTrabajosPorNombre("PÉREZ")).equals("Enero 2027#1@0"));
        verificar("'  maria gomez ' encuentra a Maria (dos tildes)",
                textoCola(s.buscarTrabajosPorNombre("  maria gomez ")).equals("Enero 2027#2@1"));
        verificar("'guiza' encuentra 'Guiza' con dieresis",
                textoCola(s.buscarTrabajosPorNombre("guiza")).equals("Enero 2027#3@2"));
        verificar("'raul' encuentra 'Raul' con tilde en la u",
                textoCola(s.buscarTrabajosPorNombre("raul")).equals("Enero 2027#3@2"));
        verificar("'angela rios' encuentra 'Angela Rios' (A mayuscula con tilde)",
                textoCola(s.buscarTrabajosPorNombre("angela rios")).equals("Enero 2027#4@3"));
        verificar("la ñ no se cambia: 'peña' encuentra solo a Ana Peña",
                textoCola(s.buscarTrabajosPorNombre("peña")).equals("Enero 2027#5@4"));
        verificar("la ñ no se cambia: 'pena' encuentra solo a Ana Pena",
                textoCola(s.buscarTrabajosPorNombre("pena")).equals("Enero 2027#6@5"));
        verificar("el nombre guardado conserva sus tildes",
                s.buscarTrabajosPorNombre("perez").desencolar().getTrabajo().getNombre().equals("Juan Pérez"));
    }

    // ------------------------------------------------------------------
    private static void probarLimpiarHistorial() {
        System.out.println();
        System.out.println("===== LIMPIAR HISTORIAL =====");
        Sistema s = new Sistema();
        s.limpiarHistorial();
        verificar("limpiar con la pila vacia no falla", !s.hayAccionesParaDeshacer());

        s.agregarMes("Enero 2027");
        Mes ene = s.obtenerMes(0);
        s.registrarTrabajo(ene, crear("Juan", 100000, 20000, 0));
        s.registrarTrabajo(ene, crear("Ana", 200000, 30000, 5000));
        s.agregarGastoPublicidad(ene, 40000);
        String antes = foto(s);

        s.limpiarHistorial();
        verificar("tras limpiar no hay acciones para deshacer", !s.hayAccionesParaDeshacer());
        verificar("deshacer devuelve null", s.deshacer() == null);
        verificar("los datos no cambiaron (meses, trabajos, publicidad)", foto(s).equals(antes));

        // Lo que se haga después sí se puede deshacer, pero solo eso
        s.registrarTrabajo(ene, crear("Luis", 50000, 0, 0));
        verificar("una accion nueva si se apila", s.hayAccionesParaDeshacer());
        verificar("deshacerla devuelve el estado de despues de limpiar",
                s.deshacer() != null && foto(s).equals(antes));
        verificar("y ya no queda nada mas por deshacer", s.deshacer() == null);
        verificar("el siguiente id sigue contando (no se reinicia)",
                s.registrarTrabajo(ene, crear("Sofia", 1000, 0, 0))
                        && ene.getTrabajos().obtener(2).getId() == 4);
    }
}
