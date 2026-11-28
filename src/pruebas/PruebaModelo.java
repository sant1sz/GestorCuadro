package pruebas;

import java.time.LocalDate;

import modelo.Accion;
import modelo.Coincidencia;
import modelo.Mes;
import modelo.TipoAccion;
import modelo.Trabajo;

/**
 * Pruebas automáticas del modelo (Trabajo, Mes, Accion, Coincidencia).
 * Imprime PASA o FALLA por cada prueba y un resumen al final.
 */
public class PruebaModelo {

    private static int pasadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        probarFormatos();
        probarValidaciones();
        probarCopiarYRestaurar();
        probarPublicidad();
        probarCalculosMes();
        probarAccion();
        probarCoincidencia();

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

    // Compara dos double con un margen pequeño (por errores de redondeo)
    private static boolean igual(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    // Crea un trabajo de ejemplo con datos válidos
    private static Trabajo crear(String nombre, double total, double materiales, double envio) {
        Trabajo t = new Trabajo(nombre, "cliente@correo.com", "3001234567", "Calle 10 # 20-30",
                "Medellin", "40x60", "foto.jpg", LocalDate.of(2027, 3, 15), total, materiales);
        t.setCostoEnvio(envio);
        return t;
    }

    // ------------------------------------------------------------------
    private static void probarFormatos() {
        System.out.println("===== FORMATOS =====");
        verificar("formatearDinero(0) = $0", Trabajo.formatearDinero(0).equals("$0"));
        verificar("formatearDinero(999) = $999", Trabajo.formatearDinero(999).equals("$999"));
        verificar("formatearDinero(1000) = $1.000", Trabajo.formatearDinero(1000).equals("$1.000"));
        verificar("formatearDinero(1250000) = $1.250.000",
                Trabajo.formatearDinero(1250000).equals("$1.250.000"));
        verificar("formatearDinero(123456789) = $123.456.789",
                Trabajo.formatearDinero(123456789).equals("$123.456.789"));
        verificar("formatearDinero(-50000) = -$50.000", Trabajo.formatearDinero(-50000).equals("-$50.000"));
        verificar("formatearDinero(1999.6) redondea a $2.000",
                Trabajo.formatearDinero(1999.6).equals("$2.000"));
        verificar("formatearFecha(15/03/2027)",
                Trabajo.formatearFecha(LocalDate.of(2027, 3, 15)).equals("15/03/2027"));
        verificar("formatearFecha(null) = -", Trabajo.formatearFecha(null).equals("-"));
    }

    // ------------------------------------------------------------------
    private static void probarValidaciones() {
        System.out.println();
        System.out.println("===== VALIDACIONES DE TRABAJO =====");
        verificar("correo valido", Trabajo.esCorreoValido("ana@mail.com"));
        verificar("correo sin @ invalido", !Trabajo.esCorreoValido("ana.mail.com"));
        verificar("correo sin . invalido", !Trabajo.esCorreoValido("ana@mailcom"));
        verificar("celular de 10 digitos valido", Trabajo.esCelularValido("3001234567"));
        verificar("celular de 9 digitos invalido", !Trabajo.esCelularValido("300123456"));
        verificar("celular con letra invalido", !Trabajo.esCelularValido("30012345a7"));
        verificar("texto solo espacios invalido", !Trabajo.esTextoValido("   "));
        verificar("texto null invalido", !Trabajo.esTextoValido(null));

        Trabajo t = crear("  Ana  ", 100000, 20000, 0);
        verificar("nombre se guarda sin espacios extra", t.getNombre().equals("Ana"));
        verificar("id arranca en 0", t.getId() == 0);
        verificar("opcionales por defecto: envio 0, sin pago, textos vacios",
                igual(t.getCostoEnvio(), 0) && t.getFechaPago() == null && !t.estaPagado()
                        && t.getTransportadora().equals("") && t.getGuia().equals(""));
        t.setId(5);
        verificar("setId(5)", t.getId() == 5);

        // Para probar que algo lanza excepción: se intenta dentro de un try;
        // si llega al catch, "lanzo" queda en true y la prueba pasa.
        boolean lanzo;

        lanzo = false;
        try {
            new Trabajo("Ana", "sin-arroba", "3001234567", "dir", "ciudad", "40x60",
                    "img.jpg", LocalDate.of(2027, 1, 1), 1000, 0);
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("constructor con correo invalido lanza excepcion", lanzo);

        lanzo = false;
        try {
            crear("Ana", 1000, 0, 0).setTotalPagar(0);
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("setTotalPagar(0) lanza excepcion", lanzo);

        lanzo = false;
        try {
            crear("Ana", 1000, 0, 0).setCostoMateriales(-1);
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("setCostoMateriales(-1) lanza excepcion", lanzo);

        lanzo = false;
        try {
            crear("Ana", 1000, 0, 0).setCostoEnvio(-1);
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("setCostoEnvio(-1) lanza excepcion", lanzo);

        lanzo = false;
        try {
            crear("Ana", 1000, 0, 0).setFechaEntrega(null);
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("setFechaEntrega(null) lanza excepcion", lanzo);

        lanzo = false;
        try {
            crear("Ana", 1000, 0, 0).setId(0);
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("setId(0) lanza excepcion", lanzo);

        System.out.println();
        System.out.println("  toString de ejemplo:");
        t.setTransportadora("Servientrega");
        t.setCostoEnvio(15000);
        t.setFechaPago(LocalDate.of(2027, 3, 10));
        t.setGuia("ABC123");
        System.out.println(t);
        System.out.println();
        String texto = t.toString();
        verificar("toString muestra fecha dd/MM/yyyy y dinero colombiano",
                texto.contains("15/03/2027") && texto.contains("$100.000") && texto.contains("$15.000")
                        && texto.contains("10/03/2027") && texto.contains("Servientrega"));
        verificar("toString de no pagado dice 'No pagado'",
                crear("Luis", 1000, 0, 0).toString().contains("No pagado"));
    }

    // ------------------------------------------------------------------
    private static void probarCopiarYRestaurar() {
        System.out.println();
        System.out.println("===== COPIAR Y RESTAURAR =====");
        Trabajo original = crear("Juan", 200000, 50000, 10000);
        original.setId(7);
        original.setTransportadora("Envia");
        original.setGuia("G-1");
        original.setFechaPago(LocalDate.of(2027, 3, 1));

        Trabajo copia = original.copiar();
        verificar("la copia es OTRO objeto (copia != original)", copia != original);
        verificar("la copia tiene los mismos datos (id, nombre, montos, opcionales)",
                copia.getId() == 7 && copia.getNombre().equals("Juan")
                        && igual(copia.getTotalPagar(), 200000) && igual(copia.getCostoMateriales(), 50000)
                        && igual(copia.getCostoEnvio(), 10000) && copia.getTransportadora().equals("Envia")
                        && copia.getGuia().equals("G-1") && copia.getFechaPago().equals(LocalDate.of(2027, 3, 1)));
        verificar("toString de copia y original son iguales", copia.toString().equals(original.toString()));

        // Cambiar el original NO cambia la copia
        original.setNombre("Juan Perez");
        original.setTotalPagar(999000);
        original.setCostoEnvio(0);
        original.setFechaPago(null);
        original.setGuia("");
        verificar("cambiar el original no cambia la copia",
                copia.getNombre().equals("Juan") && igual(copia.getTotalPagar(), 200000)
                        && igual(copia.getCostoEnvio(), 10000) && copia.estaPagado()
                        && copia.getGuia().equals("G-1"));

        // Cambiar la copia NO cambia el original
        Trabajo otraCopia = original.copiar();
        otraCopia.setCiudad("Bogota");
        verificar("cambiar la copia no cambia el original", original.getCiudad().equals("Medellin"));

        // restaurarDesde: el MISMO objeto vuelve a los datos de antes
        Trabajo referenciaAntes = original;
        original.restaurarDesde(copia);
        verificar("restaurarDesde no crea otro objeto", original == referenciaAntes);
        verificar("restaurarDesde devuelve todos los datos de la copia",
                original.toString().equals(copia.toString()));
        verificar("tras restaurar, original y copia siguen siendo independientes", sigueIndependiente(original, copia));
    }

    // Tras restaurar, cambiar el original no debe tocar la copia
    private static boolean sigueIndependiente(Trabajo original, Trabajo copia) {
        original.setNombre("Otro");
        boolean ok = copia.getNombre().equals("Juan");
        original.setNombre("Juan");
        return ok;
    }

    // ------------------------------------------------------------------
    private static void probarPublicidad() {
        System.out.println();
        System.out.println("===== PUBLICIDAD =====");
        Mes m = new Mes("Marzo 2027");
        verificar("publicidad arranca en 0", igual(m.getGastoPublicidad(), 0));
        verificar("agregar 50000 devuelve true", m.agregarGastoPublicidad(50000));
        verificar("publicidad = 50000", igual(m.getGastoPublicidad(), 50000));
        m.agregarGastoPublicidad(30000);
        verificar("acumula: 50000 + 30000 = 80000", igual(m.getGastoPublicidad(), 80000));
        verificar("agregar 0 devuelve false", !m.agregarGastoPublicidad(0));
        verificar("agregar -10 devuelve false", !m.agregarGastoPublicidad(-10));
        verificar("montos invalidos no cambian nada", igual(m.getGastoPublicidad(), 80000));
        verificar("restar 30000 (deshacer) devuelve true", m.restarGastoPublicidad(30000));
        verificar("queda 50000", igual(m.getGastoPublicidad(), 50000));
        verificar("restar mas de lo que hay devuelve false", !m.restarGastoPublicidad(60000));
        verificar("restar 0 devuelve false", !m.restarGastoPublicidad(0));
        verificar("sigue en 50000", igual(m.getGastoPublicidad(), 50000));

        // Deshacer en orden con decimales no debe fallar por redondeo
        Mes d = new Mes("Abril 2027");
        d.agregarGastoPublicidad(0.7);
        d.agregarGastoPublicidad(0.1);
        boolean r1 = d.restarGastoPublicidad(0.1);
        boolean r2 = d.restarGastoPublicidad(0.7);
        verificar("deshacer 0.7 + 0.1 en orden (decimales) vuelve a 0",
                r1 && r2 && igual(d.getGastoPublicidad(), 0));
    }

    // ------------------------------------------------------------------
    private static void probarCalculosMes() {
        System.out.println();
        System.out.println("===== CALCULOS DEL MES =====");
        Mes vacio = new Mes("Enero 2027");
        verificar("mes vacio: todo en 0",
                igual(vacio.calcularGastoEnvios(), 0) && igual(vacio.calcularGastoMateriales(), 0)
                        && igual(vacio.calcularIngresos(), 0) && igual(vacio.calcularGanancia(), 0)
                        && vacio.cantidadTrabajos() == 0);

        Mes m = new Mes("  Marzo 2027 ");
        verificar("nombre del mes sin espacios extra", m.getNombre().equals("Marzo 2027"));
        verificar("tieneNombre ignora mayusculas y espacios", m.tieneNombre(" marzo 2027"));
        verificar("tieneNombre con otro nombre es false", !m.tieneNombre("Abril 2027"));

        // 3 trabajos: total / materiales / envio
        Trabajo a = crear("Ana", 300000, 80000, 15000);
        Trabajo b = crear("Juan", 250000, 60000, 12000);
        Trabajo c = crear("Juan", 150000, 40000, 0);
        m.getTrabajos().insertarAlFinal(a);
        m.getTrabajos().insertarAlFinal(b);
        m.getTrabajos().insertarAlFinal(c);
        m.agregarGastoPublicidad(50000);

        verificar("cantidadTrabajos = 3", m.cantidadTrabajos() == 3);
        verificar("envios = 15000 + 12000 + 0 = 27000", igual(m.calcularGastoEnvios(), 27000));
        verificar("materiales = 80000 + 60000 + 40000 = 180000", igual(m.calcularGastoMateriales(), 180000));
        verificar("gastos totales = 50000 + 27000 + 180000 = 257000", igual(m.calcularGastosTotales(), 257000));
        verificar("ingresos = 300000 + 250000 + 150000 = 700000", igual(m.calcularIngresos(), 700000));
        verificar("ganancia = 700000 - 257000 = 443000", igual(m.calcularGanancia(), 443000));

        // Modificar un trabajo: el cálculo se actualiza solo
        b.setCostoEnvio(20000);
        verificar("tras modificar envio de Juan: envios = 35000", igual(m.calcularGastoEnvios(), 35000));
        verificar("  y ganancia = 700000 - 265000 = 435000", igual(m.calcularGanancia(), 435000));

        // Eliminar un trabajo: el cálculo se actualiza solo
        m.getTrabajos().eliminarEn(0);
        verificar("tras eliminar a Ana: ingresos = 400000", igual(m.calcularIngresos(), 400000));
        verificar("  materiales = 100000", igual(m.calcularGastoMateriales(), 100000));
        verificar("  ganancia = 400000 - (50000 + 20000 + 100000) = 230000", igual(m.calcularGanancia(), 230000));

        // Ganancia negativa
        Mes perdida = new Mes("Mayo 2027");
        perdida.getTrabajos().insertarAlFinal(crear("Luis", 100000, 90000, 20000));
        perdida.agregarGastoPublicidad(10000);
        verificar("ganancia negativa = 100000 - 120000 = -20000", igual(perdida.calcularGanancia(), -20000));
        verificar("  se muestra como -$20.000",
                Trabajo.formatearDinero(perdida.calcularGanancia()).equals("-$20.000"));

        boolean lanzo = false;
        try {
            new Mes("   ");
        } catch (IllegalArgumentException ex) {
            lanzo = true;
        }
        verificar("Mes con nombre vacio lanza excepcion", lanzo);
    }

    // ------------------------------------------------------------------
    private static void probarAccion() {
        System.out.println();
        System.out.println("===== ACCION =====");
        Mes m = new Mes("Marzo 2027");
        Trabajo t = crear("Juan", 100000, 0, 0);
        Trabajo copia = t.copiar();

        Accion reg = Accion.registrarTrabajo(m, t);
        Accion eli = Accion.eliminarTrabajo(m, t, 2);
        Accion mod = Accion.modificarTrabajo(m, t, copia);
        Accion am = Accion.agregarMes(m);
        Accion em = Accion.eliminarMes(m, 1);
        Accion pub = Accion.agregarPublicidad(m, 50000);

        verificar("registrarTrabajo: tipo y datos",
                reg.getTipo() == TipoAccion.REGISTRAR_TRABAJO && reg.getMes() == m && reg.getTrabajo() == t);
        verificar("eliminarTrabajo: guarda la posicion 2",
                eli.getTipo() == TipoAccion.ELIMINAR_TRABAJO && eli.getPosicion() == 2 && eli.getTrabajo() == t);
        verificar("modificarTrabajo: guarda la copia anterior",
                mod.getTipo() == TipoAccion.MODIFICAR_TRABAJO && mod.getCopiaAnterior() == copia);
        verificar("agregarMes: tipo y mes", am.getTipo() == TipoAccion.AGREGAR_MES && am.getMes() == m);
        verificar("eliminarMes: guarda la posicion 1",
                em.getTipo() == TipoAccion.ELIMINAR_MES && em.getPosicion() == 1);
        verificar("agregarPublicidad: guarda el monto",
                pub.getTipo() == TipoAccion.AGREGAR_PUBLICIDAD && igual(pub.getMonto(), 50000));

        verificar("descripcion registrar",
                reg.descripcion().equals("registrar trabajo de Juan (Marzo 2027)"));
        verificar("descripcion eliminar trabajo",
                eli.descripcion().equals("eliminar trabajo de Juan (Marzo 2027)"));
        t.setNombre("Juan Perez");
        verificar("descripcion modificar usa el nombre de antes",
                mod.descripcion().equals("modificar trabajo de Juan (Marzo 2027)"));
        verificar("descripcion agregar mes", am.descripcion().equals("agregar mes Marzo 2027"));
        verificar("descripcion eliminar mes", em.descripcion().equals("eliminar mes Marzo 2027"));
        verificar("descripcion publicidad",
                pub.descripcion().equals("agregar publicidad de $50.000 (Marzo 2027)"));
    }

    // ------------------------------------------------------------------
    private static void probarCoincidencia() {
        System.out.println();
        System.out.println("===== COINCIDENCIA =====");
        Mes m = new Mes("Marzo 2027");
        Trabajo t = crear("Juan Perez", 100000, 0, 0);
        t.setId(3);
        Coincidencia c = new Coincidencia(m, t, 4);
        verificar("getters de coincidencia",
                c.getMes() == m && c.getTrabajo() == t && c.getPosicion() == 4);
        verificar("toString = 'Marzo 2027 | #3 | Juan Perez'",
                c.toString().equals("Marzo 2027 | #3 | Juan Perez"));
    }
}
