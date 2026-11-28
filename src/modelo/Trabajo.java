package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Un trabajo (pedido de un cuadro) de un cliente.
 *
 * Campos obligatorios: se reciben en el constructor.
 * Campos opcionales (transportadora, costoEnvio, fechaPago, guia): se ponen
 * con sus setters; si no se ponen, quedan vacíos / en 0 / en null.
 *
 * Validaciones: cada setter revisa su dato y, si es inválido, lanza
 * IllegalArgumentException. Main debe validar ANTES (con los métodos
 * estáticos esTextoValido, esCorreoValido, esCelularValido) para que la
 * excepción nunca llegue a pasar; así la regla vive en un solo lugar.
 *
 * Es "final" (nadie puede heredar de ella) porque el constructor llama a los
 * setters; así Java garantiza que esos setters son siempre los de esta clase.
 */
public final class Trabajo {

    // Formato de fecha que se usa en todo el programa: día/mes/año
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ----- Identificador (lo asigna Sistema al registrar) -----
    private int id;

    // ----- Obligatorios -----
    private String nombre;
    private String correo;
    private String celular;
    private String direccion;
    private String ciudad;
    private String tamanioCuadro;
    private String imagen;
    private LocalDate fechaEntrega;
    private double totalPagar;
    private double costoMateriales;

    // ----- Opcionales -----
    private String transportadora;
    private double costoEnvio;
    private LocalDate fechaPago;   // null = todavía no ha pagado
    private String guia;

    /**
     * Crea un trabajo con todos los datos obligatorios.
     * El id queda en 0 hasta que Sistema le asigne uno con setId.
     * Los opcionales arrancan vacíos: transportadora y guía en "",
     * costoEnvio en 0 y fechaPago en null (no pagado).
     * Se usan los setters para que cada dato pase por su validación.
     */
    public Trabajo(String nombre, String correo, String celular, String direccion,
                   String ciudad, String tamanioCuadro, String imagen,
                   LocalDate fechaEntrega, double totalPagar, double costoMateriales) {
        this.id = 0;
        setNombre(nombre);
        setCorreo(correo);
        setCelular(celular);
        setDireccion(direccion);
        setCiudad(ciudad);
        setTamanioCuadro(tamanioCuadro);
        setImagen(imagen);
        setFechaEntrega(fechaEntrega);
        setTotalPagar(totalPagar);
        setCostoMateriales(costoMateriales);
        this.transportadora = "";
        this.costoEnvio = 0;
        this.fechaPago = null;
        this.guia = "";
    }

    // =====================================================================
    // Validaciones (estáticas: Main las usa para validar lo que se escribe)
    // =====================================================================

    /**
     * Un texto obligatorio es válido si no es null y no está vacío
     * (los espacios solos no cuentan como texto).
     */
    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    /**
     * Un correo es válido si tiene texto y contiene '@' y '.'.
     */
    public static boolean esCorreoValido(String correo) {
        return esTextoValido(correo) && correo.contains("@") && correo.contains(".");
    }

    /**
     * Un celular es válido si tiene exactamente 10 caracteres y todos
     * son dígitos. Se revisa carácter por carácter.
     */
    public static boolean esCelularValido(String celular) {
        if (celular == null) {
            return false;
        }
        String limpio = celular.trim();
        if (limpio.length() != 10) {
            return false;
        }
        for (int i = 0; i < limpio.length(); i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // Lanza la excepción si un texto obligatorio viene vacío
    private static void exigirTexto(String texto, String campo) {
        if (!esTextoValido(texto)) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio");
        }
    }

    // =====================================================================
    // copiar y restaurarDesde (los usa "deshacer modificar")
    // =====================================================================

    /**
     * Devuelve un objeto Trabajo NUEVO con exactamente los mismos datos.
     * Es una "foto" del trabajo en este momento: si después se cambia el
     * original, la copia no cambia (y al revés), porque son dos objetos
     * distintos en memoria.
     * (Los String y LocalDate no se pueden modificar por dentro en Java,
     * así que compartirlos entre los dos objetos no causa problemas.)
     */
    public Trabajo copiar() {
        Trabajo copia = new Trabajo(nombre, correo, celular, direccion, ciudad,
                tamanioCuadro, imagen, fechaEntrega, totalPagar, costoMateriales);
        copia.id = this.id;
        copia.transportadora = this.transportadora;
        copia.costoEnvio = this.costoEnvio;
        copia.fechaPago = this.fechaPago;
        copia.guia = this.guia;
        return copia;
    }

    /**
     * Copia todos los campos de "otro" dentro de ESTE objeto.
     * No crea un objeto nuevo: este mismo trabajo (el que está guardado en
     * la lista del mes) vuelve a tener los datos que tenía "otro".
     */
    public void restaurarDesde(Trabajo otro) {
        if (otro == null) {
            throw new IllegalArgumentException("No hay datos para restaurar");
        }
        this.id = otro.id;
        this.nombre = otro.nombre;
        this.correo = otro.correo;
        this.celular = otro.celular;
        this.direccion = otro.direccion;
        this.ciudad = otro.ciudad;
        this.tamanioCuadro = otro.tamanioCuadro;
        this.imagen = otro.imagen;
        this.fechaEntrega = otro.fechaEntrega;
        this.totalPagar = otro.totalPagar;
        this.costoMateriales = otro.costoMateriales;
        this.transportadora = otro.transportadora;
        this.costoEnvio = otro.costoEnvio;
        this.fechaPago = otro.fechaPago;
        this.guia = otro.guia;
    }

    /**
     * true si ya tiene fecha de pago.
     */
    public boolean estaPagado() {
        return fechaPago != null;
    }

    // =====================================================================
    // Formatos para mostrar (también los usa Main)
    // =====================================================================

    /**
     * Convierte un valor en pesos a texto con formato colombiano:
     * 1250000 -> "$1.250.000", -50000 -> "-$50.000".
     * Pasos:
     * 1. Se redondea a pesos enteros (los pesos no se manejan con centavos).
     * 2. Se guarda si es negativo y se trabaja con el valor positivo.
     * 3. Se recorren los dígitos de derecha a izquierda y cada 3 dígitos
     *    se pone un punto adelante.
     */
    public static String formatearDinero(double valor) {
        long pesos = Math.round(valor);
        boolean negativo = pesos < 0;
        if (negativo) {
            pesos = -pesos;
        }
        String digitos = String.valueOf(pesos);
        String resultado = "";
        int contador = 0;
        for (int i = digitos.length() - 1; i >= 0; i--) {
            if (contador == 3) {
                resultado = "." + resultado;
                contador = 0;
            }
            resultado = digitos.charAt(i) + resultado;
            contador++;
        }
        if (negativo) {
            return "-$" + resultado;
        }
        return "$" + resultado;
    }

    /**
     * Convierte una fecha a texto dd/MM/yyyy. Si es null devuelve "-".
     */
    public static String formatearFecha(LocalDate fecha) {
        if (fecha == null) {
            return "-";
        }
        return fecha.format(FORMATO_FECHA);
    }

    // Muestra "-" cuando un texto opcional está vacío
    private static String textoOpcional(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "-";
        }
        return texto;
    }

    /**
     * Toda la información del trabajo, una línea por campo.
     */
    @Override
    public String toString() {
        String pago;
        if (estaPagado()) {
            pago = formatearFecha(fechaPago);
        } else {
            pago = "No pagado";
        }
        return "Trabajo #" + id + "\n"
                + "  Nombre:              " + nombre + "\n"
                + "  Correo:              " + correo + "\n"
                + "  Celular:             " + celular + "\n"
                + "  Dirección:           " + direccion + "\n"
                + "  Ciudad:              " + ciudad + "\n"
                + "  Tamaño del cuadro:   " + tamanioCuadro + "\n"
                + "  Imagen:              " + imagen + "\n"
                + "  Fecha de entrega:    " + formatearFecha(fechaEntrega) + "\n"
                + "  Total a pagar:       " + formatearDinero(totalPagar) + "\n"
                + "  Costo de materiales: " + formatearDinero(costoMateriales) + "\n"
                + "  Transportadora:      " + textoOpcional(transportadora) + "\n"
                + "  Costo de envío:      " + formatearDinero(costoEnvio) + "\n"
                + "  Fecha de pago:       " + pago + "\n"
                + "  Guía:                " + textoOpcional(guia);
    }

    // =====================================================================
    // Getters y setters (los setters validan)
    // =====================================================================

    public int getId() {
        return id;
    }

    /**
     * Solo lo usa Sistema al registrar el trabajo. Debe ser positivo.
     */
    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El id debe ser positivo");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        exigirTexto(nombre, "nombre");
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (!esCorreoValido(correo)) {
            throw new IllegalArgumentException("El correo debe contener '@' y '.'");
        }
        this.correo = correo.trim();
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        if (!esCelularValido(celular)) {
            throw new IllegalArgumentException("El celular debe tener 10 digitos");
        }
        this.celular = celular.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        exigirTexto(direccion, "direccion");
        this.direccion = direccion.trim();
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        exigirTexto(ciudad, "ciudad");
        this.ciudad = ciudad.trim();
    }

    public String getTamanioCuadro() {
        return tamanioCuadro;
    }

    public void setTamanioCuadro(String tamanioCuadro) {
        exigirTexto(tamanioCuadro, "tamanio del cuadro");
        this.tamanioCuadro = tamanioCuadro.trim();
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        exigirTexto(imagen, "imagen");
        this.imagen = imagen.trim();
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("La fecha de entrega es obligatoria");
        }
        this.fechaEntrega = fechaEntrega;
    }

    public double getTotalPagar() {
        return totalPagar;
    }

    public void setTotalPagar(double totalPagar) {
        if (totalPagar <= 0) {
            throw new IllegalArgumentException("El total a pagar debe ser mayor que 0");
        }
        this.totalPagar = totalPagar;
    }

    public double getCostoMateriales() {
        return costoMateriales;
    }

    public void setCostoMateriales(double costoMateriales) {
        if (costoMateriales < 0) {
            throw new IllegalArgumentException("El costo de materiales no puede ser negativo");
        }
        this.costoMateriales = costoMateriales;
    }

    public String getTransportadora() {
        return transportadora;
    }

    /**
     * Opcional: null o vacío significa "sin transportadora".
     */
    public void setTransportadora(String transportadora) {
        if (transportadora == null) {
            this.transportadora = "";
        } else {
            this.transportadora = transportadora.trim();
        }
    }

    public double getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(double costoEnvio) {
        if (costoEnvio < 0) {
            throw new IllegalArgumentException("El costo de envio no puede ser negativo");
        }
        this.costoEnvio = costoEnvio;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    /**
     * Opcional: null significa que todavía no ha pagado.
     */
    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getGuia() {
        return guia;
    }

    /**
     * Opcional: null o vacío significa "sin guía".
     */
    public void setGuia(String guia) {
        if (guia == null) {
            this.guia = "";
        } else {
            this.guia = guia.trim();
        }
    }
}
