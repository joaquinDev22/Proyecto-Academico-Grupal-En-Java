package Sistema;

import Sistema.Envios.Pedido;
import Sistema.Personas.Persona;
import Sistema.Vehiculos.Vehiculo;

import java.time.LocalDate;
import java.util.List;

public class Validaciones {


    /**
     * Valida que un nombre contenga solo letras y espacios
     */
    public static boolean esNombreValido(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }
        return nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+");
    }

    /**
     * Valida formato de DNI argentino (7-8 dígitos)
     */
    public static boolean esDniValido(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            return false;
        }
        return dni.matches("\\d{7,8}");
    }

    /**
     * Valida formato de teléfono argentino (10 dígitos)
     */
    public static boolean esTelefonoValido(String telefono) {
        if (telefono == null) {
            return false;
        }
        // Remover caracteres especiales
        String telefonoLimpio = telefono.replaceAll("[\\s\\-()]", "");
        return telefonoLimpio.matches("\\d{10}");
    }

    /**
     * Valida formato de patente argentina (ABC123 o AB123CD)
     */
    public static boolean esPatenteValida(String patente) {
        if (patente == null || patente.trim().isEmpty()) {
            return false;
        }
        String patenteUpper = patente.toUpperCase().trim();
        return patenteUpper.matches("[A-Z]{3}[0-9]{3}") ||
                patenteUpper.matches("[A-Z]{2}[0-9]{3}[A-Z]{2}");
    }

    /**
     * Valida requisitos de contraseña
     */
    public static boolean esContrasenaValida(String contrasena) {
        if (contrasena == null || contrasena.length() < 6 || contrasena.length() > 30) {
            return false;
        }

        boolean tieneLetra = contrasena.matches(".*[a-zA-Z].*");
        boolean tieneNumero = contrasena.matches(".*\\d.*");

        return tieneLetra && tieneNumero;
    }

    /**
     * Valida nombre de usuario
     */
    public static boolean esNombreUsuarioValido(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.length() < 3 || nombreUsuario.length() > 20) {
            return false;
        }
        return nombreUsuario.matches("[a-zA-Z0-9_]+");
    }

    /**
     * Formatea un nombre: Primera letra mayúscula, resto minúscula
     */
    public static String formatearNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "";
        }

        nombre = nombre.trim().toLowerCase();
        String[] palabras = nombre.split("\\s+");
        StringBuilder nombreFormateado = new StringBuilder();

        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                nombreFormateado.append(Character.toUpperCase(palabra.charAt(0)))
                        .append(palabra.substring(1))
                        .append(" ");
            }
        }

        return nombreFormateado.toString().trim();
    }

    /**
     * Limpia y formatea un teléfono
     */
    public static String limpiarTelefono(String telefono) {
        if (telefono == null) {
            return "";
        }
        return telefono.replaceAll("[\\s\\-()]", "");
    }

    /**
     * Valida que un número sea positivo
     */
    public static boolean esNumeroPositivo(double numero) {
        return numero > 0;
    }

    /**
     * Valida rango de salario
     */
    public static boolean esSalarioValido(double salario) {
        return salario >= 200000 && salario <= 10000000;
    }

    /// Validaciones de productos
    public static boolean nombreProductoValido(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }
        return nombre.matches("[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s]{2,40}");
    }
    public static boolean precioValido(double precio) {
        return precio > 0;
    }
    public static boolean esPesoValido(double peso) {
        return peso > 0 && peso<1000;
    }

    ///Validaciones comercio
    public static boolean direccionValida(String direccion) {
        if (direccion == null || direccion.trim().isEmpty()) {
            return false;
        }
        return direccion.matches("[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ\\s]+\\s+\\d+");
    }
    public static boolean zonaValida(String zona) {
        return zona != null && !zona.trim().isEmpty();
    }

    /// validaciones pedido
    public static boolean pedidoTieneProductos(List<?> productos) {
        return productos != null && !productos.isEmpty();
    }
    public static boolean pesoPedidoValido(double peso) {
        return peso > 0;
    }
    public static boolean montoPedidoValido(double total) {
        return total > 0;
    }
    public static boolean direccionDestinoValida(String dir) {
        return direccionValida(dir);
    }
    public static boolean fechaValida(LocalDate fecha) {
        if (fecha == null) return false;
        return !fecha.isAfter(LocalDate.now());
    }

    /// validaciones factura
    public static boolean metodoPagoValido(String metodo) {
        if (metodo == null) return false;
        return metodo.equalsIgnoreCase("efectivo") ||
                metodo.equalsIgnoreCase("debito") ||
                metodo.equalsIgnoreCase("credito") ||
                metodo.equalsIgnoreCase("transferencia");
    }
    public static boolean montoValido(double monto) {
        return monto > 0;
    }
    public static boolean pedidoFacturaValido(Pedido pedido) {
        return pedido != null;
    }

    /// validacions para envio
    public static boolean pedidoValido(Pedido pedido) {
        return pedido != null &&
                pedido.getProductos() != null &&
                !pedido.getProductos().isEmpty() &&
                pedido.calcularPesoTotal() > 0;
    }
    public static boolean estadoEnvioValido(String estado) {
        if (estado == null) return false;

        return estado.equalsIgnoreCase("pendiente") ||
                estado.equalsIgnoreCase("en camino") ||
                estado.equalsIgnoreCase("entregado");
    }
    public static boolean receptorValido(Persona p) {
        return p != null &&
                esNombreValido(p.getNombre()) &&
                esNombreValido(p.getApellido()) &&
                esDniValido(p.getDni());
    }
    public static boolean direccionEnvioValida(String dir) {
        return direccionDestinoValida(dir);
    }
    public static boolean vehiculoValido(Vehiculo v) {
        return v != null && v.isDisponible();
    }
    public static boolean choferValido(Persona p) {
        return p != null && esDniValido(p.getDni());
    }

    public static int ingresarCedulaValida() {
        String input;
        int cedula = -1;
        boolean esValida = false;

        do {
            System.out.print("║ Ingrese Cédula (7 u 8 dígitos numéricos): ");
            input = Entrada.sc.nextLine().trim();

            if (input.length() < 7 || input.length() > 8) {
                System.err.println("La cédula debe tener exactamente 7 u 8 dígitos.");
                continue; // Volver a pedir input
            }


            if (!input.matches("\\d+")) {
                System.err.println("La cédula/DNI solo debe contener caracteres numéricos (0-9).");
                continue; // Volver a pedir input
            }


            try {
                cedula = Integer.parseInt(input);
                esValida = true;

            } catch (NumberFormatException e) {
                // Captura si el número es demasiado grande o hay un error de parseo no capturado arriba
                System.err.println("Error de formato. El número ingresado es demasiado grande o inválido para ser un entero.");
            }

        } while (!esValida);

        return cedula;
    }
}
