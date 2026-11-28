package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Un trabajo (pedido de un cuadro) de un cliente.
// Los datos obligatorios van en el constructor y los opcionales por setter.
// Los setters validan y lanzan IllegalArgumentException si el dato es inválido;
// Main valida antes con esTextoValido, esCorreoValido y esCelularValido.
public class Trabajo {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Lo asigna Sistema al registrar el trabajo
    private int id;

    // Obligatorios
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

    // Opcionales
    private String transportadora;
    private double costoEnvio;
    private LocalDate fechaPago;   // null = no ha pagado
    private String guia;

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

    // ---------- Validaciones ----------

    // No puede ser null ni quedar vacío (los espacios solos no cuentan)
    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean esCorreoValido(String correo) {
        return esTextoValido(correo) && correo.contains("@") && correo.contains(".");
    }

    // Exactamente 10 caracteres y todos dígitos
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

    private static void exigirTexto(String texto, String campo) {
        if (!esTextoValido(texto)) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio");
        }
    }

    // ---------- Copiar y restaurar (para deshacer "modificar") ----------

    // Crea un objeto NUEVO con los mismos datos: si después se cambia el
    // original, la copia sigue igual.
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

    // Pasa los datos de "otro" a este mismo objeto (no crea uno nuevo),
    // así el trabajo sigue en su lugar dentro de la lista del mes.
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

    public boolean estaPagado() {
        return fechaPago != null;
    }

    // ---------- Formatos para mostrar ----------

    // 1250000 -> "$1.250.000". Se redondea a pesos y se pone un punto
    // cada 3 dígitos, recorriendo los dígitos de derecha a izquierda.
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

    public static String formatearFecha(LocalDate fecha) {
        if (fecha == null) {
            return "-";
        }
        return fecha.format(FORMATO_FECHA);
    }

    private static String textoOpcional(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "-";
        }
        return texto;
    }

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

    // ---------- Getters y setters ----------

    public int getId() {
        return id;
    }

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

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getGuia() {
        return guia;
    }

    public void setGuia(String guia) {
        if (guia == null) {
            this.guia = "";
        } else {
            this.guia = guia.trim();
        }
    }
}
