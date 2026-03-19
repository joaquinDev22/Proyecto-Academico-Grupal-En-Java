import Sistema.*;
import Sistema.Enums.EstadoPedido;
import Sistema.Enums.MetodoPago;
import Sistema.Enums.RolUsuario;
import Sistema.Envios.Comercio;
import Sistema.Envios.Envio;
import Sistema.Envios.Pedido;
import Sistema.Envios.Producto;
import Sistema.Exceptions.*;
import Sistema.Personas.*;
import Sistema.Vehiculos.*;

import java.util.ArrayList;
import java.util.InputMismatchException;


public class Main {
    private static final Distribuidora gestor = new Distribuidora();
    private static Usuario usuarioActual;

    public static void main(String[] args) {
        System.out.println(gestor.cargarJson());

        while (usuarioActual == null) {
            login();
            menu();
            System.out.println(gestor.guardarJson());
        }

    }

    /// Funciones de logueo y creacion de usuarios
    public static void login() {
        boolean valido = false;
        String usuario, contrasena;

        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║ ------------- Iniciar Sesion ------------- ║");
        System.out.println("╠════════════════════════════════════════════╝");
        System.out.print("║ - Ingrese su Usuario: ");
        usuario = Entrada.sc.nextLine();
        System.out.print("║ - Ingrese su Contrasena: ");
        contrasena = Entrada.sc.nextLine();

        usuarioActual = gestor.autenticar(usuario, contrasena);
        while (!valido) {
            if (usuarioActual == null) {
                System.out.println("╠══════════════════════════════════╗");
                System.out.println("║ Usuario o Contrasena incorrectos ║");
                System.out.println("╠══════════════════════════════════╝");
                System.out.print("║ - Ingrese su Usuario :");
                usuario = Entrada.sc.next();
                System.out.print("║ - Ingrese su Contrasena :");
                contrasena = Entrada.sc.next();
                usuarioActual = gestor.autenticar(usuario, contrasena);
            } else {
                System.out.println("╠════════════════════════════════════════╗");
                System.out.println("║ Sesion Iniciada, Bienvenido Al Sistema ║");
                System.out.println("╚════════════════════════════════════════╝");
                valido = true;
            }
        }
    }
    public static void crearUsuario() {
        try {
            System.out.println("╔═════════════════════════╗");
            System.out.println("║   CREAR NUEVO USUARIO   ║");
            System.out.println("╠═════════════════════════╝");

            // Validar nombre de usuario
            String nombreusuario;
            do {
                System.out.print("║Ingrese el nombre de usuario: ");
                nombreusuario = Entrada.sc.nextLine().trim();

                if (!Validaciones.esNombreUsuarioValido(nombreusuario)) {
                    System.out.println("╔═══════════════════════════════════════════════════════════════════════════════════╗");
                    System.out.println("║ El nombre de usuario debe tener 3-20 caracteres (letras, números y guiones bajos) ║");
                    System.out.println("╚═══════════════════════════════════════════════════════════════════════════════════╝");
                    nombreusuario = "";
                } else {
                    // Verificar si el usuario ya existe
                    try {
                        if (gestor.getUsuarios().getElemento(nombreusuario) != null) {
                            System.out.println("╔═══════════════════════════════════════╗");
                            System.out.println("║ Este nombre de usuario ya está en uso ║");
                            System.out.println("╚═══════════════════════════════════════╝");
                            nombreusuario = "";
                        }
                    } catch (Exception e) {
                        // Usuario no existe, podemos continuar
                    }
                }
            } while (nombreusuario.isEmpty());

            // Validar contraseña
            String contrasena;
            boolean contrasenaValida = false;
            do {
                System.out.print("║ Ingrese la contraseña: ");
                contrasena = Entrada.sc.nextLine();

                if (!Validaciones.esContrasenaValida(contrasena)) {
                    System.out.println("╔══════════════════════════════════════════════════════════════════════════╗");
                    System.out.println("║ La contraseña debe tener 6-30 caracteres, al menos una letra y un número ║");
                    System.out.println("╚══════════════════════════════════════════════════════════════════════════╝");
                } else {
                    // Confirmar contraseña
                    System.out.print("║ Confirme la contraseña: ");
                    String confirmacion = Entrada.sc.nextLine();

                    if (!contrasena.equals(confirmacion)) {
                        System.out.println("╔══════════════════════════════════════════════════╗");
                        System.out.println("║ Las contraseñas no coinciden. Intente nuevamente ║");
                        System.out.println("╚══════════════════════════════════════════════════╝");
                    } else {
                        contrasenaValida = true;
                    }
                }
            } while (!contrasenaValida);

            // Seleccionar rol
            RolUsuario rol = null;
            int opcionRol = 0;
            do {
                System.out.println("╔═════════════════════════════════════╗");
                System.out.println("║    SELECCIONE EL ROL DEL USUARIO    ║");
                System.out.println("╠─────────────────────────────────────╣");
                System.out.println("║  1. Administrador                   ║");
                System.out.println("║  2. Empleado                        ║");
                System.out.println("║  3. Particular                      ║");
                System.out.println("╠═════════════════════════════════════╝");
                System.out.print("║ Opcion: ");

                try {
                    String input = Entrada.sc.nextLine().trim();
                    opcionRol = Integer.parseInt(input);

                    if (opcionRol == 1) {
                        rol = RolUsuario.ADMINISTRADOR;
                    } else if (opcionRol == 2) {
                        rol = RolUsuario.EMPLEADO;
                    } else if (opcionRol == 3){
                        rol = RolUsuario.PARTICULAR;
                    }else {
                        System.out.println("╔════════════════════════════════════╗");
                        System.out.println("║ Opción inválida. Debe elegir 1 o 2 ║");
                        System.out.println("╚════════════════════════════════════╝");
                        opcionRol = 0;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("╔════════════════════════════════╗");
                    System.out.println("║ Debe ingresar un número válido ║");
                    System.out.println("╚════════════════════════════════╝");
                }
            } while (opcionRol == 0);

            // Mostrar resumen y confirmar
            StringBuilder sb;
            sb = new StringBuilder();
            int ancho  = 30;
            sb.append("╔").append("═".repeat(ancho)).append("╗\n");
            sb.append("║").append(PrintPads.padCenter("RESUMEN DEL NUEVO USUARIO",ancho)).append("║\n");
            sb.append("╠").append("─".repeat(ancho)).append("╣\n");
            sb.append("║").append(PrintPads.padRight("Usuario: " + nombreusuario,ancho)).append("║\n");
            sb.append("║").append(PrintPads.padRight("Contraseña: " + "*".repeat(contrasena.length()),ancho)).append("║\n");
            sb.append("║").append(PrintPads.padRight("Rol: " + rol,ancho)).append("║\n");
            sb.append("╚").append("═".repeat(ancho)).append("╝\n");

            System.out.println(sb);
            if (confirmar("¿Confirmar la creación del usuario?")) {
                // Crear y agregar el usuario
                Usuario u = gestor.crearUsuario(nombreusuario, contrasena, rol);
                gestor.agregarUsuario(u);
                assert rol != null;
                String repeat = "═".repeat(rol.toString().length());
                System.out.println("╔══════════" + "═".repeat(nombreusuario.length()) + "═══════════════════════════" + repeat +"╗");
                System.out.println("║ Usuario '" + nombreusuario +                      "' creado exitosamente como " + rol + "║");
                System.out.println("╚══════════" + "═".repeat(nombreusuario.length()) + "═══════════════════════════" + repeat +"╝");
                System.out.println("╔══════════════════════════════════════════════════╗");
                System.out.println("║ El usuario ya puede iniciar sesión en el sistema ║");
                System.out.println("╚══════════════════════════════════════════════════╝");
            } else {
                System.out.println("╔═══════════════════════════════════════════════╗");
                System.out.println("║ Operación cancelada. El usuario no fue creado ║");
                System.out.println("╚═══════════════════════════════════════════════╝");
            }

        } catch (ElementoDuplicadoEx ex) {
            System.out.println("╔═════════════════════════════════════════════════════════╗");
            System.out.println("║ Este nombre de usuario ya existe. Por favor, elija otro ║");
            System.out.println("╚═════════════════════════════════════════════════════════╝");
        } catch (ParametroNotNullEx ex) {
            System.out.println("╔═════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Validacion Fallida, motivo: " + ex.getMessage() + "║");
            System.out.println("╚═════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        } catch (Exception ex) {
            System.out.println("╔═══════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Fallo inesperado: " + ex.getMessage() + "║");
            System.out.println("╚═══════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void eliminarUsuario() {
        try {
            System.out.println("╔════════════════════════╗");
            System.out.println("║    ELIMINAR USUARIO    ║");
            System.out.println("╠════════════════════════╝");

            // Verificar si hay usuarios para eliminar
            if (gestor.getUsuarios().getElementos().size() <= 1) {
                System.out.println("╔══════════════════════════════════════════════╗");
                System.out.println("║ No se pueden eliminar usuarios               ║");
                System.out.println("║ Debe haber al menos un usuario en el sistema ║");
                System.out.println("╚══════════════════════════════════════════════╝");
                return;
            }

            // Validar nombre de usuario
            String nombreUsuario;
            do {
                System.out.print("║ Ingrese el nombre de usuario a eliminar: ");
                nombreUsuario = Entrada.sc.nextLine().trim();

                if (nombreUsuario.isEmpty()) {
                    System.out.println("╔═══════════════════════════════════════════╗");
                    System.out.println("║ El nombre de usuario no puede estar vacío ║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                }
            } while (nombreUsuario.isEmpty());

            // Verificar que el usuario no se elimine a sí mismo
            if (nombreUsuario.equals(usuarioActual.getNombreUsuario())) {
                System.out.println("╔═══════════════════════════════════════════════════════════════════════════════╗");
                System.out.println("║ No puede eliminar su propio usuario                                           ║");
                System.out.println("║ Debe iniciar sesión con otro usuario administrador para eliminar este usuario ║");
                System.out.println("╚═══════════════════════════════════════════════════════════════════════════════╝");
            }

            // Buscar el usuario antes de eliminar para mostrar información
            try {
                Usuario usuario = gestor.getUsuarios().getElemento(nombreUsuario);

                // Mostrar información del usuario encontrado
                StringBuilder sb;
                sb = new StringBuilder();
                int ancho = 30;

                sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                sb.append("║").append(PrintPads.padCenter("USUARIO ENCONTRADO",ancho)).append("║\n");
                sb.append("╠").append("─".repeat(ancho)).append("╣\n");
                sb.append("║").append(PrintPads.padRight("Usuario: " + usuario.getNombreUsuario(),ancho)).append("║\n");
                sb.append("║").append(PrintPads.padRight("Rol: " + usuario.getRol(),ancho)).append("║\n");
                String estado = usuario.isActivo() ? "Activo" : "Inactivo";
                sb.append("║").append(PrintPads.padRight("Estado: " + estado,ancho)).append("║\n");
                sb.append("╚").append("═".repeat(ancho)).append("╝\n");

                System.out.println(sb);

                // Advertencias especiales
                if (usuario.getRol().equals(RolUsuario.ADMINISTRADOR)) {
                    // Contar administradores activos
                    int adminActivos = 0;
                    for (Usuario u : gestor.getUsuarios().getElementos().values()) {
                        if (u.getRol().equals(RolUsuario.ADMINISTRADOR) && u.isActivo()) {
                            adminActivos++;
                        }
                    }

                    if (adminActivos <= 1 && usuario.isActivo()) {
                        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
                        System.out.println("║ ADVERTENCIA CRÍTICA: Este es el único administrador activo    ║");
                        System.out.println("║ Si lo elimina, podría perder acceso administrativo al sistema ║");
                        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
                    }
                }

                // Confirmación adicional para usuarios administradores
                if (usuario.getRol().equals(RolUsuario.ADMINISTRADOR)) {
                    System.out.println("╔════════════════════════════════════════════════════════════════════╗");
                    System.out.println("║ ADVERTENCIA: Está intentando eliminar un ADMINISTRADOR             ║");
                    System.out.println("║ Esta acción es irreversible y puede afectar la gestión del sistema ║");
                    System.out.println("╚════════════════════════════════════════════════════════════════════╝");

                    if (!confirmar("¿Está COMPLETAMENTE SEGURO que desea continuar?")) {
                        System.out.println("╔═══════════════════════════════════╗");
                        System.out.println("║ Operación cancelada por seguridad ║");
                        System.out.println("╚═══════════════════════════════════╝");
                    }
                }

                // Confirmación final
                if (confirmar("¿Confirmar eliminación del usuario '" + nombreUsuario + "'?")) {
                    gestor.eliminarUsuario(nombreUsuario);
                    System.out.println("╔═════════════════════════════════╗");
                    System.out.println("║ Usuario eliminado correctamente ║");
                    System.out.println("╚═════════════════════════════════╝");
                    System.out.println("╔═════════════" + "═".repeat(nombreUsuario.length()) + "════════════════════╗");
                    System.out.println("║ El usuario '" + nombreUsuario + "' ha sido removido del sistema ║");
                    System.out.println("╚═════════════" + "═".repeat(nombreUsuario.length()) + "════════════════════╝");

                    // Si se eliminó un administrador, recordar crear uno nuevo si es necesario
                    if (usuario.getRol().equals(RolUsuario.ADMINISTRADOR)) {
                        System.out.println("╔════════════════════════════════════════════════════════╗");
                        System.out.println("║ Recuerde que eliminó un usuario administrador          ║");
                        System.out.println("║ Considere crear un nuevo administrador si es necesario ║");
                        System.out.println("╚════════════════════════════════════════════════════════╝");
                    }
                } else {
                    System.out.println("╔═════════════════════╗");
                    System.out.println("║ Operación cancelada ║");
                    System.out.println("╚═════════════════════╝");
                }

            } catch (ElementoNoEncontradoEx e) {
                System.out.println("╔═════════════════════════════════" + "═".repeat(nombreUsuario.length()) + "═╗");
                System.out.println("║ No se encontró ningún usuario con ese nombre: " + nombreUsuario + " ║");
                System.out.println("╚═════════════════════════════════" + "═".repeat(nombreUsuario.length()) + "═╝");
                System.out.println("╔═════════════════════════════════════════════════════════════════════════════╗");
                System.out.println("║ Sugerencias:                                                                ║");
                System.out.println("║   • Verifique la ortografía del nombre de usuario                           ║");
                System.out.println("║   • Use la opción 'Listar Usuarios' para ver todos los usuarios registrados ║");
                System.out.println("║   • Los nombres de usuario distinguen mayúsculas y minúsculas               ║");
                System.out.println("╚═════════════════════════════════════════════════════════════════════════════╝");
            }

        } catch (Exception e) {
            System.out.println("╔══════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Problema inesperado: " + e.getMessage() + "║");
            System.out.println("╚══════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }
    public static void listarUsuarios() {
        StringBuilder sb;
        sb = new StringBuilder();
        int width = 48;

        try {
            sb.append("╔").append("═".repeat(width)).append("╗\n");
            sb.append("║").append(PrintPads.padCenter("LISTADO DE USUARIOS", width)).append("║\n");
            sb.append("╠").append("═".repeat(width)).append("╣\n");

            // Verificar si hay usuarios
            if (gestor.getUsuarios().getElementos().isEmpty()) {
                sb.append("║").append(PrintPads.padCenter(" No hay usuarios registrados en el sistema", width)).append("║\n");
                sb.append("╠").append("═".repeat(width)).append("╣\n");
                return;
            }

            int contadorTotal = 0;
            int contadorAdmin = 0;
            int contadorEmpleado = 0;
            int contadorActivos = 0;
            int contadorInactivos = 0;

            // Separar usuarios por rol
            ArrayList<Usuario> administradores = new ArrayList<>();
            ArrayList<Usuario> empleados = new ArrayList<>();

            for (Usuario usuario : gestor.getUsuarios().getElementos().values()) {
                contadorTotal++;

                if (usuario.isActivo()) {
                    contadorActivos++;
                } else {
                    contadorInactivos++;
                }

                if (usuario.getRol().equals(RolUsuario.ADMINISTRADOR)) {
                    administradores.add(usuario);
                    contadorAdmin++;
                } else {
                    empleados.add(usuario);
                    contadorEmpleado++;
                }
            }

            // Listar ADMINISTRADORES
            sb.append("║").append(PrintPads.padCenter("ADMINISTRADORES", width)).append("║\n");

            if (administradores.isEmpty()) {
                sb.append("║").append(PrintPads.padCenter(" No hay administradores registrados", width)).append("║\n");
                sb.append("╚").append("═".repeat(width)).append("╝\n");
            } else {
                for (Usuario usuario : administradores) {
                    String estado = usuario.isActivo() ? "Activo" : "Inactivo";

                    sb.append("║ ").append(PrintPads.padRight("- Usuario:" + usuario.getNombreUsuario(), width - 1)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Rol: Administrador | Estado: " + estado, width)).append("║\n");
                }
            }

            // Listar EMPLEADOS
            sb.append("╟").append("─".repeat(width)).append("╢\n");
            sb.append("║").append(PrintPads.padCenter("EMPLEADOS", width)).append("║\n");
            sb.append("╟").append("─".repeat(width)).append("╢\n");

            if (empleados.isEmpty()) {
                sb.append("║").append(PrintPads.padCenter(" No hay empleados registrados", width)).append("║\n");
                sb.append("╚").append("═".repeat(width)).append("╝\n");
            } else {

                for (Usuario usuario : empleados) {
                    String estado = usuario.isActivo() ? "Activo" : "Inactivo";

                    sb.append("║ ").append(PrintPads.padRight("- Usuario:" + usuario.getNombreUsuario(), width - 1)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Rol: Empleado | Estado: " + estado, width)).append("║\n");
                }
            }

            // Resumen
            sb.append("╟").append("─".repeat(width)).append("╢\n");
            sb.append("║").append(PrintPads.padRight(" RESUMEN: ", width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Total De Usuarios: " + contadorTotal, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Adminstradores: " + contadorAdmin, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Empleados: " + contadorEmpleado, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Usuarios Activos: " + contadorActivos, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Usuarios Inactivos: " + contadorInactivos, width)).append("║\n");
            sb.append("╚").append("═".repeat(width)).append("╝\n");

            System.out.println(sb);
        } catch (Exception e) {
            System.out.println("╔══════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al listar usuarios: " + e.getMessage() + "║");
            System.out.println("╚══════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }

    public static void menu() {
        if (usuarioActual.getRol().equals(RolUsuario.ADMINISTRADOR)) {
            menuAdmin();
        } else {
            menuEmpleado();
        }
    }

    /// Funciones de menu admin
    public static void menuAdmin() {
        boolean seguir = true;
        int opcion = 0;

        while (seguir) {
            boolean flag = true;

            while (flag) {
                try {
                    System.out.println("╔═══════════════════════════════════╗");
                    System.out.println("║        Menu Administrador         ║");
                    System.out.println("╠═══════════════════════════════════╣");
                    System.out.println("║ 1. Agregar Vehiculo               ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 2. Eliminar Vehiculo              ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 3. Listar Vehiculos               ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 4. Agregar Chofer                 ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 5. Agregar Chofer Particular      ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 6. Eliminar Chofer                ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 7. Listar Choferes                ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 8. Agregar Envios                 ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 9. Listar Envios Por Estado       ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 10. Modifica Precio Producto      ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 11. Agregar Producto              ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 12. Agregar Comercio              ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 13. Eliminar Comercio             ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 14. Lista de Comercio             ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 15. Agregar Usuario               ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 16. Eliminar Usuario              ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 17. Lista de Usuarios             ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 0. Cerrar Sesion (Guardar Datos)  ║");
                    System.out.println("╠═══════════════════════════════════╝");
                    System.out.print("║ Opcion: ");
                    opcion = Entrada.sc.nextInt();
                    Entrada.sc.nextLine();
                    flag = false;
                } catch (InputMismatchException e) {
                    System.out.println("La opcion ingresada debe ser un número entero");
                    Entrada.sc.nextLine(); // Limpiar el buffer
                }
            }

            switch (opcion) {
                case 1:
                    agregarVehiculo();
                    break;
                case 2:
                    eliminarVehiculo();
                    break;
                case 3:
                    listarVehiculos();
                    break;
                case 4:
                    agregarChoferEmpresa();
                    break;
                case 5:
                    agregarChoferParticular();
                    break;
                case 6:
                    eliminarChofer();
                    break;
                case 7:
                    listarEmpleados();
                    break;
                case 8:
                    agregarEnvio();
                    break;
                case 9:
                    listaEnviosPorEstado();
                    break;
                case 10:
                    cambiaPrecioProducto();
                    break;
                case 11:
                    agregarComercio();
                    break;
                case 12:
                    eliminarComercio();
                    break;
                case 13:
                    listarComercios();
                    break;
                case 14:
                    crearUsuario();
                    break;
                case 15:
                    eliminarUsuario();
                    break;
                case 16:
                    listarUsuarios();
                    break;
                case 0:
                    System.out.println("╔═════════════════════════════════════════╗");
                    System.out.println("║ Finalizando Sesion, Cerrando Sistema... ║");
                    System.out.println("╚═════════════════════════════════════════╝");
                    seguir = false;
                    usuarioActual = null;
                    break;
                default:
                    System.out.println("Opción inválida. Por favor, elija una opción del 0 al 7");
            }
            if (opcion != 0) {

                seguir = confirmar("Desea volver al menu principal?");

                if (!seguir) {
                    System.out.println("╔═════════════════════════════════════════╗");
                    System.out.println("║ Finalizando Sesion, Cerrando Sistema... ║");
                    System.out.println("╚═════════════════════════════════════════╝");
                    usuarioActual = null;
                }
            }
        }
    }
    public static void agregarComercio() {
        try {
            System.out.print("Nombre del comercio: ");
            String nombre = Entrada.sc.nextLine();

            System.out.print("Dirección: ");
            String direccion = Entrada.sc.nextLine();

            System.out.print("Zona: ");
            String zona = Entrada.sc.nextLine();

            System.out.println(gestor.agregarComercio(nombre, direccion, zona));

        } catch (Exception ex) {
            System.out.println("Hubo un problema al agregar el comercio: " + ex.getMessage());
        }
    }
    public static void eliminarComercio() {
        try {
            int id = -1;
            boolean valido = false;

            while (!valido) {
                System.out.print("Ingrese el ID del comercio a eliminar: ");
                try {
                    id = Integer.parseInt(Entrada.sc.nextLine().trim());
                    if (id <= 0) {
                        System.out.println(" El ID debe ser un número positivo.");
                    } else {
                        valido = true;
                    }
                } catch (NumberFormatException e) {
                    System.out.println(" Debe ingresar un número válido.");
                }
            }
            Comercio comercio = gestor.buscarComercioPorId(id);

            System.out.println("\n Comercio encontrado:");
            System.out.println(comercio);

            System.out.print("\n  ¿Está seguro que desea eliminar este comercio? (S/N): ");
            String conf = Entrada.sc.nextLine().trim().toUpperCase();

            if (conf.equals("S") || conf.equals("SI")) {
                System.out.println(gestor.eliminarComercio(id));
            } else {
                System.out.println(" Operación cancelada");
            }

        } catch (ElementoNoEncontradoEx ex) {
            System.out.println(ex.getMessage());
        } catch (Exception ex) {
            System.out.println(" Hubo un problema: " + ex.getMessage());
        }
    }
    public static void listarComercios() {
        System.out.println(gestor.listarComercios());
    }

    public static int elegirTipoChofer() {
        int tipo = 0;
        while (tipo == 0) {
            try {
                System.out.println("╔════════════════════════════════════════╗");
                System.out.println("║       TIPO DE CHOFER A AGREGAR         ║");
                System.out.println("╠────────────────────────────────────────╣");
                System.out.println("║  1. Chofer de Empresa                  ║");
                System.out.println("║  2. Chofer Particular                  ║");
                System.out.println("╠════════════════════════════════════════╝");
                System.out.print("║Seleccione una opción: ");

                String input = Entrada.sc.nextLine().trim();
                tipo = Integer.parseInt(input);

                if (tipo < 1 || tipo > 2) {
                    System.out.println("╔════════════════════════════════════╗");
                    System.out.println("║ Opción inválida. Debe elegir 1 o 2 ║");
                    System.out.println("╚════════════════════════════════════╝");
                    tipo = 0;
                }
            } catch (NumberFormatException e) {
                System.out.println("╔═══════════════════════════════════════════════╗");
                System.out.println("║ El valor ingresado debe ser una opcion valida ║");
                System.out.println("╚═══════════════════════════════════════════════╝");
            }
        }

        return tipo;
    }
    public static void agregarChoferParticular() {
        try {
            // Validar nombre
            String nombre;
            System.out.println("╔════════════════════════════╗");
            System.out.println("║ Agregar Chofer Particular  ║");
            System.out.println("╠════════════════════════════╝");
            do {
                System.out.println("║ Ingrese el nombre del chofer Particular:");
                nombre = Entrada.sc.nextLine().trim();
                if (!Validaciones.esNombreValido(nombre)) {
                    System.out.println("╔══════════════════════════════════════╗");
                    System.out.println("║ El nombre solo puede contener letras ║");
                    System.out.println("╚══════════════════════════════════════╝");
                    nombre = "";
                } else {
                    nombre = Validaciones.formatearNombre(nombre);
                }
            } while (nombre.isEmpty());

            // Validar apellido
            String apellido;
            do {
                System.out.println("║ Ingrese el apellido del chofer Particular:");
                apellido = Entrada.sc.nextLine().trim();
                if (!Validaciones.esNombreValido(apellido)) {
                    System.out.println("╔════════════════════════════════════════╗");
                    System.out.println("║ El apellido solo puede contener letras ║");
                    System.out.println("╚════════════════════════════════════════╝");
                    apellido = "";
                } else {
                    apellido = Validaciones.formatearNombre(apellido);
                }
            } while (apellido.isEmpty());

            // Validar DNI
            String dni;
            do {
                System.out.println("║ Ingrese el DNI del chofer Particular (7-8 dígitos):");
                dni = Entrada.sc.nextLine().trim();
                if (!Validaciones.esDniValido(dni)) {
                    System.out.println("╔══════════════════════════════════════════════════╗");
                    System.out.println("║ DNI inválido. Debe tener 7 u 8 dígitos numéricos ║");
                    System.out.println("╚══════════════════════════════════════════════════╝");
                    dni = "";
                }
            } while (dni.isEmpty());

            // Validar teléfono
            String telefono;
            do {
                System.out.println("║ Ingrese el teléfono del chofer (10 dígitos, ej: 2234567890):");
                telefono = Entrada.sc.nextLine().trim();
                if (!Validaciones.esTelefonoValido(telefono)) {
                    System.out.println("╔══════════════════════════════════════════╗");
                    System.out.println("║ Teléfono inválido. Debe tener 10 dígitos ║");
                    System.out.println("╚══════════════════════════════════════════╝");
                    telefono = "";
                } else {
                    telefono = Validaciones.limpiarTelefono(telefono);
                }
            } while (telefono.isEmpty());

            Persona chofer = gestor.crearEmpleadoParticular(nombre, apellido, dni, telefono);
            gestor.agregarParticular(chofer);

            System.out.println("╔═══════════════════════════════════════════" + "═".repeat(nombre.length()) + "═" + "═".repeat(apellido.length()) + "╗");
            System.out.println("║ Chofer particular agregado correctamente: " + nombre + " " + apellido + "║");
            System.out.println("╚═══════════════════════════════════════════" + "═".repeat(nombre.length()) + "═" + "═".repeat(apellido.length()) + "╝");
        } catch (ElementoDuplicadoEx | ParametroNotNullEx ex) {
            System.out.println("╔════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al agregar el chofer: " + ex.getMessage() + "║");
            System.out.println("╚════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void agregarChoferEmpresa() {
        Empleado chofer;
        try {
            // Validar nombre
            String nombre;
            System.out.println("╔════════════════════════════╗");
            System.out.println("║ Agregar chofer de Empresa  ║");
            System.out.println("╠════════════════════════════╝");
            do {
                System.out.print("║ Ingrese el nombre del chofer:");
                nombre = Entrada.sc.nextLine();
                if (!Validaciones.esNombreValido(nombre)) {
                    System.out.println("╔══════════════════════════════════════╗");
                    System.out.println("║ El nombre solo puede contener letras ║");
                    System.out.println("╚══════════════════════════════════════╝");
                    nombre = "";
                } else {
                    // Formatear: Primera letra mayúscula, resto minúscula
                    nombre = Validaciones.formatearNombre(nombre);
                }
            } while (nombre.isEmpty());

            // Validar apellido
            String apellido;
            do {
                System.out.print("║ Ingrese el apellido del chofer:");
                apellido = Entrada.sc.nextLine().trim();
                if (!Validaciones.esNombreValido(apellido)) {
                    System.out.println("╔════════════════════════════════════════╗");
                    System.out.println("║ El apellido solo puede contener letras ║");
                    System.out.println("╚════════════════════════════════════════╝");
                    apellido = "";
                } else {
                    // Formatear: Primera letra mayúscula, resto minúscula
                    apellido = Validaciones.formatearNombre(apellido);
                }
            } while (apellido.isEmpty());

            // Validar DNI
            String dni;
            do {
                System.out.print("║ Ingrese el DNI del chofer (7-8 dígitos):");
                dni = Entrada.sc.nextLine().trim();
                if (!Validaciones.esDniValido(dni)) {
                    System.out.println("╔══════════════════════════════════════════════════╗");
                    System.out.println("║ DNI inválido. Debe tener 7 u 8 dígitos numéricos ║");
                    System.out.println("╚══════════════════════════════════════════════════╝");
                    dni = "";
                }
            } while (dni.isEmpty());

            // Validar teléfono
            String telefono;
            do {
                System.out.print("║ Ingrese el teléfono del chofer (ej: 2234567890):");
                telefono = Entrada.sc.nextLine().trim();
                // Remover guiones, espacios y paréntesis si los hay
                telefono = telefono.replaceAll("[\\s\\-()]", "");
                if (!Validaciones.esTelefonoValido(telefono)) {
                    System.out.println("╔══════════════════════════════════════════╗");
                    System.out.println("║ Teléfono inválido. Debe tener 10 dígitos ║");
                    System.out.println("╚══════════════════════════════════════════╝");
                    telefono = "";
                }
            } while (telefono.isEmpty());

            // Validar horario
            int horario = 0;
            do {
                try {
                    System.out.println("╔══════════════════════════╗");
                    System.out.println("║ 1. Mañana (6:00 - 14:00) ║");
                    System.out.println("║ 2. Tarde (14:00 - 22:00) ║");
                    System.out.println("║ 3. Noche (22:00 - 6:00)  ║");
                    System.out.println("╠══════════════════════════╝");
                    System.out.print("║Seleccione el horario del chofer:");
                    String input = Entrada.sc.nextLine().trim();
                    horario = Integer.parseInt(input);
                    if (horario < 1 || horario > 3) {
                        System.out.println("╔═════════════════════════════════╗");
                        System.out.println("║ Opción inválida. Elija 1, 2 o 3 ║");
                        System.out.println("╚═════════════════════════════════╝");
                        horario = 0;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("╔════════════════════════════════╗");
                    System.out.println("║ Debe ingresar un número válido ║");
                    System.out.println("╚════════════════════════════════╝");
                }
            } while (horario == 0);

            // Validar salario
            double salario = 0;
            do {
                try {
                    System.out.print("║ Ingrese el salario del chofer (mínimo $200,000):");
                    String input = Entrada.sc.nextLine().trim();
                    salario = Double.parseDouble(input);
                    if (salario < 200000) {
                        System.out.println("╔════════════════════════════════════════════════════════════════════╗");
                        System.out.println("║ El salario debe ser al menos $200,000 (salario mínimo profesional) ║");
                        System.out.println("╚════════════════════════════════════════════════════════════════════╝");
                        salario = 0;
                    } else if (salario > 10000000) {
                        System.out.println("╔════════════════════════════════════════════════╗");
                        System.out.println("║ El salario parece excesivo. Verifique el monto ║");
                        System.out.println("╚════════════════════════════════════════════════╝");
                        salario = 0;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("╔════════════════════════════════╗");
                    System.out.println("║ Debe ingresar un número válido ║");
                    System.out.println("╚════════════════════════════════╝");
                }
            } while (salario == 0);

            chofer = gestor.crearEmpleado(nombre, apellido, dni, telefono, horario, salario);
            gestor.agregarEmpleado(chofer);

            System.out.println("╔═══════════════════════════════╗");
            System.out.println("║ Chofer agregado correctamente ║");
            System.out.println("╚═══════════════════════════════╝");

        } catch (ElementoDuplicadoEx | ParametroNotNullEx ex) {
            System.out.println("╔════════════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al agregar el chofer, motivo: " + ex.getMessage() + "║");
            System.out.println("╚════════════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void eliminarChofer() {
        try {
            // Validar DNI
            String dni;
            int tipo = elegirTipoChofer();
            System.out.println("╔══════════════════╗");
            System.out.println("║  Eliminar Chofer ║");
            System.out.println("╠══════════════════╝");
            do {
                System.out.println("║ Ingrese el DNI del chofer a eliminar (7-8 dígitos):");
                dni = Entrada.sc.nextLine().trim();
                if (!Validaciones.esDniValido(dni)) {
                    System.out.println("╔══════════════════════════════════════════════════╗");
                    System.out.println("║ DNI inválido. Debe tener 7 u 8 dígitos numéricos ║");
                    System.out.println("╚══════════════════════════════════════════════════╝");
                    dni = "";
                }
            } while (dni.isEmpty());

            // Buscar el chofer antes de eliminar para mostrar información
            if (tipo == 1) {
                try {
                    Empleado chofer = gestor.getRegEmpleados().getElemento(dni);

                    // Mostrar información del chofer encontrado
                    StringBuilder sb;
                    sb = new StringBuilder();
                    int ancho = 35;

                    sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                    sb.append("║").append(PrintPads.padRight(" - Chofer Encontrado:", ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Nombre:" + chofer.getNombre() + " " + chofer.getApellido(), ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - DNI: " + chofer.getDni(), ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Tel: " + chofer.getTelefono(), ancho)).append("║\n");
                    sb.append("╚").append("═".repeat(ancho)).append("╝\n");

                    // Confirmar eliminación
                    if (confirmar("¿Está seguro que desea eliminar este chofer?")) {
                        gestor.eliminarChofer(dni);
                        System.out.println("╔════════════════════════════════╗");
                        System.out.println("║ Chofer eliminado correctamente ║");
                        System.out.println("╚════════════════════════════════╝");
                    } else {
                        System.out.println("╔═════════════════════╗");
                        System.out.println("║ Operación cancelada ║");
                        System.out.println("╚═════════════════════╝");
                    }

                } catch (ElementoNoEncontradoEx e) {
                    System.out.println("╔══════════════════════════════════════════" + "═".repeat(dni.length()) + "╗");
                    System.out.println("║ No se encontró ningún chofer con el DNI: " + dni + "║");
                    System.out.println("╚══════════════════════════════════════════" + "═".repeat(dni.length()) + "╝");
                    System.out.println("╔════════════════════════════╗");
                    System.out.println("║ Verifique el DNI ingresado ║");
                    System.out.println("╚════════════════════════════╝");
                }
            } else {
                try {
                    Persona chofer = gestor.getRegistroParticulares().getElemento(dni);

                    // Mostrar información del chofer encontrado
                    StringBuilder sb;
                    sb =  new StringBuilder();
                    int ancho = 35;
                    sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                    sb.append("║").append(PrintPads.padRight(" - Chofer Encontrado:", ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Nombre:" + chofer.getNombre() + " " + chofer.getApellido(), ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - DNI: " + chofer.getDni(), ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Tel: " + chofer.getTelefono(), ancho)).append("║\n");
                    sb.append("╚").append("═".repeat(ancho)).append("╝\n");

                    // Confirmar eliminación
                    if (confirmar("¿Está seguro que desea eliminar este chofer?")) {
                        gestor.eliminarChofer(dni);
                        System.out.println("╔════════════════════════════════╗");
                        System.out.println("║ Chofer eliminado correctamente ║");
                        System.out.println("╚════════════════════════════════╝");
                    } else {
                        System.out.println("╔═════════════════════╗");
                        System.out.println("║ Operación cancelada ║");
                        System.out.println("╚═════════════════════╝");
                    }

                } catch (ElementoNoEncontradoEx e) {
                    System.out.println("╔══════════════════════════════════════════" + "═".repeat(dni.length()) + "╗");
                    System.out.println("║ No se encontró ningún chofer con el DNI: " + dni + "║");
                    System.out.println("╚══════════════════════════════════════════" + "═".repeat(dni.length()) + "╝");
                    System.out.println("╔════════════════════════════╗");
                    System.out.println("║ Verifique el DNI ingresado ║");
                    System.out.println("╚════════════════════════════╝");
                }
            }

        } catch (InputMismatchException e) {
            System.out.println("╔════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema en la entrada de datos: " + e.getMessage() + "║");
            System.out.println("╚════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }
    public static void listarEmpleados() {
        StringBuilder sb;
        sb = new StringBuilder();
        int width = 35;

        try {
            sb.append("╔").append("═".repeat(width)).append("╗\n");
            sb.append("║").append(PrintPads.padCenter("LISTADO DE CHOFERES", width)).append("║\n");
            sb.append("╠").append("═".repeat(width)).append("╣\n");

            // Verificar si hay empleados
            if (gestor.getRegEmpleados().getElementos().isEmpty()) {
                sb.append("║").append(PrintPads.padCenter("No hay choferes registrados en el sistema", width)).append("║\n");
                sb.append("╚").append("═".repeat(width)).append("╝");
            }

            int contadorEmpresa = 0;
            int contadorParticular = 0;

            // Listar empleados de la empresa
            sb.append("║").append(PrintPads.padCenter("CHOFERES DE LA EMPRESA", width)).append("║\n");

            for (Empleado emp : gestor.getRegEmpleados().getElementos().values()) {

                contadorEmpresa++;

                sb.append("╟").append("─".repeat(width)).append("╢\n");
                sb.append("║").append(PrintPads.padRight(" - Nombre:" + emp.getNombre() + " " + emp.getApellido(), width)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - DNI: " + emp.getDni(), width)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Tel: " + emp.getTelefono(), width)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Salario: " + String.format("%2f", emp.getSalario()), width)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Horario: " + emp.getHorario(), width)).append("║\n");
            }
            if (contadorEmpresa == 0) {
                sb.append("║").append(PrintPads.padCenter("No hay choferes de la empresa registrados en el sistema", width)).append("║\n");
            }

            // Listar choferes particulares
            sb.append("╟").append("─".repeat(width)).append("╢\n");
            sb.append("║").append(PrintPads.padCenter("CHOFERES PARTICULARES", width)).append("║\n");


            for (Persona per : gestor.getRegistroParticulares().getElementos().values()) {

                contadorParticular++;

                sb.append("╟").append("─".repeat(width)).append("╢\n");
                sb.append("║").append(PrintPads.padRight(" - Nombre:" + per.getNombre() + " " + per.getApellido(), width)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - DNI: " + per.getDni(), width)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Tel: " + per.getTelefono(), width)).append("║\n");

            }

            if (contadorParticular == 0) {
                sb.append("║").append(PrintPads.padCenter("No hay choferes particulares registrados en el sistema", width)).append("║\n");
            }
            int totalChoferes = contadorParticular + contadorEmpresa;

            // Resumen
            sb.append("╟").append("─".repeat(width)).append("╢\n");
            sb.append("║").append(PrintPads.padRight(" - RESUMEN:", width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Total de choferes:" + totalChoferes, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Choferes de empresa: " + contadorEmpresa, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Choferes particulares: " + contadorParticular, width)).append("║\n");
            sb.append("╚").append("═".repeat(width)).append("╝\n");

            System.out.println(sb);

        } catch (Exception e) {
            System.out.println("╔════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema  al listar empleados: " + e.getMessage() +"║");
            System.out.println("╚════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }

    /// Metodo auxiliar para confirmaciones
    public static boolean confirmar(String mensaje) {
        System.out.print(mensaje + " (s/n): ");
        String respuesta = Entrada.sc.nextLine().trim().toLowerCase();
        return respuesta.equals("s") || respuesta.equals("si");
    }

    /// Funciones de Vehiculos
    public static void agregarVehiculo() {
        boolean flag = false;
        int opc;

        while (!flag) {
            System.out.println("╔═════════════════════════════════╗");
            System.out.println("║ Seleccione el vehiculo a agregar║");
            System.out.println("╠═════════════════════════════════╣");
            System.out.println("║ 1. Camion de la empresa         ║");
            System.out.println("║ 2. Auto de la empresa           ║");
            System.out.println("║ 3. Camion particular            ║");
            System.out.println("║ 4. Auto Particular              ║");
            System.out.println("╟─────────────────────────────────╢");
            System.out.println("║ 0.Volver al menu                ║");
            System.out.println("╚═════════════════════════════════╝");

            try {
                String input = Entrada.sc.nextLine();
                opc = Integer.parseInt(input);
                switch (opc) {
                    case 1:
                        agregarCamionEmpresa();
                        flag = true;
                        break;
                    case 2:
                        agregarAutoEmpresa();
                        flag = true;
                        break;
                    case 3:
                        agregarCamionParticular();
                        flag = true;
                        break;
                    case 4:
                        agregarAutoParticular();
                        flag = true;
                        break;
                    case 0:
                        flag = true;
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("╔═════════════════════════════════╗");
                System.out.println("║ El valor ingresado no es valido ║");
                System.out.println("╚═════════════════════════════════╝");
            }
        }
    }
    public static String pedirPatente() {
        String patente;
        boolean valida;

        do {
            System.out.print("║ Ingrese la patente (Formato: ABC123 o AB123CD): ");
            patente = Entrada.sc.nextLine().trim().toUpperCase();
            valida = Validaciones.esPatenteValida(patente);
        } while (!valida);

        return patente;
    }
    public static String escogerMarcaCamion() {
        String marca = "";
        int opc;
        while (marca.isEmpty()) {
            try {
                System.out.println("╔══════════════════════╗");
                System.out.println("║ Seleccione una marca ║");
                System.out.println("╟──────────────────────╢");
                System.out.println("║ 1. Volvo             ║");
                System.out.println("║ 2. Scania            ║");
                System.out.println("║ 3. Iveco             ║");
                System.out.println("╚══════════════════════╝");
                String input = Entrada.sc.nextLine();
                opc = Integer.parseInt(input);
                switch (opc) {
                    case 1:
                        marca = "Volvo";
                        break;
                    case 2:
                        marca = "Scania";
                        break;
                    case 3:
                        marca = "Iveco";
                        break;
                    default:
                        System.out.println("╔═══════════════════════════════════╗");
                        System.out.println("║ El valor seleccionado no existe!! ║");
                        System.out.println("╚═══════════════════════════════════╝");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("╔═══════════════════════════════════╗");
                System.out.println("║  El valor ingresado no es valido  ║");
                System.out.println("╚═══════════════════════════════════╝");
            }
        }
        return marca;
    }
    public static String escogerModeloCamion(String marca) {
        String modelo = "";
        int opc;
        do {
            try {
                switch (marca) {
                    case "Volvo" -> {

                        System.out.println("╔═══════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Volvo ║");
                        System.out.println("╟───────────────────────────────╢");
                        System.out.println("║ 1. VM 220                     ║");
                        System.out.println("║ 2. VM 330                     ║");
                        System.out.println("║ 3. FH 540                     ║");
                        System.out.println("╚═══════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "VM 220";
                            case 2 -> "VM 330";
                            case 3 -> "FH 540";
                            default -> "";
                        };
                    }
                    case "Scania" -> {
                        System.out.println("╔════════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Scania ║");
                        System.out.println("╟────────────────────────────────╢");
                        System.out.println("║ 1. P280                        ║");
                        System.out.println("║ 2. P320                        ║");
                        System.out.println("║ 3. S500                        ║");
                        System.out.println("╚════════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "P280";
                            case 2 -> "P320";
                            case 3 -> "S500";
                            default -> "";
                        };
                    }
                    case "Iveco" -> {
                        System.out.println("╔═══════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Iveco ║");
                        System.out.println("╟───────────────────────────────╢");
                        System.out.println("║ 1. Daily 70C17                ║");
                        System.out.println("║ 2. Eurocargo 170E             ║");
                        System.out.println("║ 3. Tector 240E                ║");
                        System.out.println("╚═══════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "Daily 70C17";
                            case 2 -> "Eurocargo 170E";
                            case 3 -> "Tector 240E";
                            default -> "";
                        };
                    }
                }
                if (modelo.isEmpty()) {
                    System.out.println("╔════════════════════════════════╗");
                    System.out.println("║ La opcion no puede estar vacia ║");
                    System.out.println("╚════════════════════════════════╝");
                }
            } catch (NumberFormatException e) {
                System.out.println("╔════════════════════════════════════════════╗");
                System.out.println("║ El valor ingresado no es una opcion valida ║");
                System.out.println("╚════════════════════════════════════════════╝");
            }
        } while (modelo.isEmpty());
        return modelo;
    }
    public static String escogerMarcaAuto() {
        String marca = "";
        int opc;
        do {
            try {
                System.out.println("╔══════════════════════╗");
                System.out.println("║ Seleccione una marca ║");
                System.out.println("╟──────────────────────╢");
                System.out.println("║ 1. Renault           ║");
                System.out.println("║ 2. Peugeot           ║");
                System.out.println("║ 3. Fiat              ║");
                System.out.println("║ 4. Mercedes Benz     ║");
                System.out.println("╚══════════════════════╝");
                String input = Entrada.sc.nextLine();
                opc = Integer.parseInt(input);
                switch (opc) {
                    case 1:
                        marca = "Renault";
                        break;
                    case 2:
                        marca = "Peugeot";
                        break;
                    case 3:
                        marca = "Fiat";
                        break;
                    case 4:
                        marca = "Mercedes-Benz";
                        break;
                    default:
                        System.out.println("╔══════════════════════════════════════════════════╗");
                        System.out.println("║  El valor ingresado no es una opcion disponible  ║");
                        System.out.println("╚══════════════════════════════════════════════════╝");
                }
            } catch (NumberFormatException e) {
                System.out.println("╔═════════════════════════════════════════════╗");
                System.out.println("║  El valor ingresado no es un numero entero  ║");
                System.out.println("╚═════════════════════════════════════════════╝");
            }
        } while (marca.isEmpty());
        return marca;
    }
    public static String escogerModeloAuto(String marca) {
        String modelo = "";
        int opc;
        while (modelo.isEmpty()) {
            try {
                switch (marca) {
                    case "Renault" -> {
                        System.out.println("╔═════════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Renault ║");
                        System.out.println("╟─────────────────────────────────╢");
                        System.out.println("║ 1. Kangoo                       ║");
                        System.out.println("║ 2. Master                       ║");
                        System.out.println("║ 3. Traffic                      ║");
                        System.out.println("╚═════════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "Kangoo";
                            case 2 -> "Master";
                            case 3 -> "Trafic";
                            default -> "";
                        };
                    }
                    case "Peugeot" -> {
                        System.out.println("╔═════════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Peugeot ║");
                        System.out.println("╟─────────────────────────────────╢");
                        System.out.println("║ 1. Partner                      ║");
                        System.out.println("║ 2. Expert                       ║");
                        System.out.println("║ 3. Boxer                        ║");
                        System.out.println("╚═════════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "Partner";
                            case 2 -> "Expert";
                            case 3 -> "Boxer";
                            default -> "";
                        };
                    }
                    case "Fiat" -> {
                        System.out.println("╔═════════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Fiat    ║");
                        System.out.println("╟─────────────────────────────────╢");
                        System.out.println("║ 1. Fiorino                      ║");
                        System.out.println("║ 2. Ducato                       ║");
                        System.out.println("║ 3. Doblo Cargo                  ║");
                        System.out.println("╚═════════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "Fiorino";
                            case 2 -> "Ducato";
                            case 3 -> "Dobló Cargo";
                            default -> "";
                        };
                    }
                    case "Mercedes-Benz" -> {
                        System.out.println("╔═══════════════════════════════════════╗");
                        System.out.println("║ Seleccione un modelo de Mercedes Benz ║");
                        System.out.println("╟───────────────────────────────────────╢");
                        System.out.println("║ 1. Sprinter                           ║");
                        System.out.println("║ 2. Vito                               ║");
                        System.out.println("║ 3. Citan                              ║");
                        System.out.println("╚═══════════════════════════════════════╝");
                        String input = Entrada.sc.nextLine();
                        opc = Integer.parseInt(input);
                        modelo = switch (opc) {
                            case 1 -> "Sprinter";
                            case 2 -> "Vito";
                            case 3 -> "Citan";
                            default -> "";
                        };
                    }
                }
                if (modelo.isEmpty()) {
                    System.out.println("╔════════════════════════════════╗");
                    System.out.println("║ La opcion no puede estar vacia ║");
                    System.out.println("╚════════════════════════════════╝");
                }
            } catch (NumberFormatException e) {
                System.out.println("╔════════════════════════════════════════════╗");
                System.out.println("║ El valor ingresado no es una opcion valida ║");
                System.out.println("╚════════════════════════════════════════════╝");
            }
        }
        return modelo;
    }
    public static void agregarCamionEmpresa() {
        try {
            String patente = pedirPatente();
            while (gestor.getRegVehiculos().getElementos().containsKey(patente)) {
                System.out.println("╔════════════════════════════════════════════════╗");
                System.out.println("║ El dominio ingresado ya lo posee otro vehiculo ║");
                System.out.println("╚════════════════════════════════════════════════╝");
                patente = pedirPatente();
            }
            String marca = escogerMarcaCamion();
            String modelo = escogerModeloCamion(marca);

            Camion v = gestor.crearCamionEmpresa(patente, marca, modelo);

            gestor.agregarVehiculo(v);
            System.out.println("╔══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╗");
            System.out.println("║ Vehículo agregado correctamente: " + marca + " " + modelo + " - " + patente + "║");
            System.out.println("╚══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╝");

        } catch (MarcaModeloNoValida | ParametroNotNullEx | ElementoDuplicadoEx ex) {
            System.out.println("╔══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al agregar el vehiculo: " + ex.getMessage() + "║");
            System.out.println("╚══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void agregarAutoEmpresa() {
        try {
            String patente = pedirPatente();
            while (gestor.getRegVehiculos().getElementos().containsKey(patente)) {
                System.out.println("╔═══════════════════════════════════╗");
                System.out.println("║ Un vehículo ya posee esta patente ║");
                System.out.println("╚═══════════════════════════════════╝");
                patente = pedirPatente();
            }
            String marca = escogerMarcaAuto();
            String modelo = escogerModeloAuto(marca);

            Auto v = gestor.crearAutoEmpresa(patente, marca, modelo);
            gestor.agregarVehiculo(v);
            System.out.println("╔══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╗");
            System.out.println("║ Vehículo agregado correctamente: " + marca + " " + modelo + " - " + patente + "║");
            System.out.println("╚══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╝");

        } catch (MarcaModeloNoValida | ParametroNotNullEx | ElementoDuplicadoEx ex) {
            System.out.println("╔══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al agregar el vehiculo: " + ex.getMessage() + "║");
            System.out.println("╚══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void agregarCamionParticular() {
        try {
            String patente = pedirPatente();
            while (gestor.getRegVehiculos().getElementos().containsKey(patente)) {
                System.out.println("╔═══════════════════════════════════╗");
                System.out.println("║ Un vehículo ya posee esta patente ║");
                System.out.println("╚═══════════════════════════════════╝");
                patente = pedirPatente();
            }
            System.out.println("║ Ingrese el numero de cedula: ");
            int cedula = Entrada.sc.nextInt();
            Entrada.sc.nextLine();
            String marca = escogerMarcaCamion();
            String modelo = escogerModeloCamion(marca);

            CamionParticular v = gestor.crearCamionParticular(patente, cedula, marca, modelo);
            gestor.agregarVehiculo(v);
            System.out.println("╔══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╗");
            System.out.println("║ Vehículo agregado correctamente: " + marca + " " + modelo + " - " + patente + "║");
            System.out.println("╚══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╝");
        } catch (MarcaModeloNoValida | ParametroNotNullEx | ElementoDuplicadoEx ex) {
            System.out.println("╔══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al agregar el vehiculo: " + ex.getMessage() + "║");
            System.out.println("╚══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void agregarAutoParticular() {
        try {
            String patente = pedirPatente();
            while (gestor.getRegVehiculos().getElementos().containsKey(patente)) {
                System.out.println("╔═══════════════════════════════════╗");
                System.out.println("║ Un vehículo ya posee esta patente ║");
                System.out.println("╚═══════════════════════════════════╝");
                patente = pedirPatente();
            }
            System.out.println("║ Ingrese el numero de licencia: ");
            int nroLicencia = Entrada.sc.nextInt();
            Entrada.sc.nextLine();
            String marca = escogerMarcaAuto();
            String modelo = escogerModeloAuto(marca);

            AutoParticular v = gestor.crearAutoParticular(patente, nroLicencia, marca, modelo);
            gestor.agregarVehiculo(v);
            System.out.println("╔══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╗");
            System.out.println("║ Vehículo agregado correctamente: " + marca + " " + modelo + " - " + patente + "║");
            System.out.println("╚══════════════════════════════════" + "═".repeat(marca.length()) + "═" + "═".repeat(modelo.length()) + "═" + "═".repeat(patente.length()) + "╝");
        } catch (MarcaModeloNoValida | ParametroNotNullEx | ElementoDuplicadoEx ex) {
            System.out.println("╔══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al agregar el vehiculo: " + ex.getMessage() + "║");
            System.out.println("╚══════════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
        }
    }
    public static void eliminarVehiculo() {
        StringBuilder sb;
        sb = new StringBuilder();
        int ancho = 30;
        try {
            sb.append("╔").append("═".repeat(ancho)).append("╗\n");
            sb.append("║").append(PrintPads.padCenter("ELIMINAR VEHÍCULO",ancho)).append("║\n");
            sb.append("╚").append("═".repeat(ancho)).append("╝\n");
            // Verificar si hay vehículos
            if (gestor.getRegVehiculos().getElementos().isEmpty()) {
                sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                sb.append("║").append(PrintPads.padCenter("No hay vehículos registrados en el sistema",ancho)).append("║\n");
                sb.append("╚").append("═".repeat(ancho)).append("╝\n");
            }

            // Validar patente
            String patente;
            do {
                System.out.println(sb);
                System.out.print("║ Ingrese la patente del vehículo a eliminar (Formato: ABC123 o AB123CD): ");
                patente = Entrada.sc.nextLine().toUpperCase().trim();

                if (patente.isEmpty()) {
                    sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                    sb.append("║").append(PrintPads.padCenter("La patente no puede estar vacía",ancho)).append("║\n");
                    sb.append("╚").append("═".repeat(ancho)).append("╝\n");
                } else if (!Validaciones.esPatenteValida(patente)) {
                    sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                    sb.append("║").append(PrintPads.padCenter("Formato de patente inválido",ancho)).append("║\n");
                    sb.append("╚").append("═".repeat(ancho)).append("╝\n");
                    patente = "";
                }
            } while (patente.isEmpty());

            // Buscar el vehículo antes de eliminar para mostrar información
            try {
                Vehiculo vehiculo = gestor.getRegVehiculos().getElemento(patente);

                // Mostrar información del vehículo encontrado
                sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                sb.append("║").append(PrintPads.padRight("Vehículo encontrado:",ancho)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Tipo: " + vehiculo.getClass().getSimpleName(),ancho)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Marca: " + vehiculo.getMarca(),ancho)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Modelo: " + vehiculo.getModelo(),ancho)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Patente: " + vehiculo.getPatente(),ancho)).append("║\n");
                sb.append("║").append(PrintPads.padRight(" - Disponible: " + (vehiculo.isDisponible() ? "Sí" : "No"),ancho)).append("║\n");
                sb.append("╚").append("═".repeat(ancho)).append("╝\n");
                System.out.println(sb);

                // Confirmar eliminación
                if (confirmar("¿Está seguro que desea eliminar este vehículo?")) {
                    gestor.eliminarVehiculo(patente);
                    sb.append("║").append(PrintPads.padCenter("Vehículo eliminado correctamente",ancho)).append("║\n");
                    sb.append("║").append(PrintPads.padCenter("El vehículo " + vehiculo.getMarca() + " " + vehiculo.getModelo() + " con patente " + patente + " ha sido removido del sistema",ancho)).append("║\n");
                } else {
                    sb.append("║").append(PrintPads.padCenter("Formato de patente inválido",ancho)).append("║\n");
                    System.out.println("Operación cancelada");
                }

            } catch (ElementoNoEncontradoEx e) {
                sb.append("╔").append("═".repeat(ancho)).append("╗\n");
                sb.append("║").append(PrintPads.padCenter("No se encontró ningún vehículo con la patente: " + patente, ancho)).append("║\n");
                sb.append("╠").append("═".repeat(ancho)).append("╣\n");
                sb.append("║").append(PrintPads.padCenter("Verifique la patente ingresada o use la opción 'Listar Vehículos' para ver los registrados",ancho)).append("║\n");
                sb.append("╚").append("═".repeat(ancho)).append("╝\n");
            }

        } catch (InputMismatchException e) {
            System.out.println("╔══════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema en la entrada de datos: " + e.getMessage() + "║");
            System.out.println("╚══════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
            Entrada.sc.nextLine();
        } catch (Exception e) {
            System.out.println("╔══════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema inesperado: " + e.getMessage() +"║");
            System.out.println("╚══════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }
    public static void listarVehiculos() {
        StringBuilder sb;
        sb = new StringBuilder();
        int width = 35;

        try {
            sb.append("╔").append("═".repeat(width)).append("╗\n");
            sb.append("║").append(PrintPads.padCenter("LISTADO DE VEHICULOS", width)).append("║\n");
            sb.append("╠").append("═".repeat(width)).append("╣\n");

            // Verificar si hay vehículos
            if (gestor.getRegVehiculos().getElementos().isEmpty()) {
                sb.append("║").append(PrintPads.padCenter("No hay vehiculos registrados en el sistema", width)).append("║\n");
                sb.append("╚").append("═".repeat(width)).append("╝");
                return;
            }

            int contadorTotal = 0;
            int contadorCamionesEmpresa = 0;
            int contadorAutosEmpresa = 0;
            int contadorCamionesParticulares = 0;
            int contadorAutosParticulares = 0;

            // ========== VEHÍCULOS DE LA EMPRESA ==========
            sb.append("║").append(PrintPads.padCenter("VEHICULOS DE LA EMPRESA", width)).append("║\n");
            sb.append("╟").append("─".repeat(width)).append("╢\n");

            // Listar Camiones de Empresa
            sb.append("║").append(PrintPads.padCenter("Camiones: ", width)).append("║\n");
            boolean hayCamionesEmpresa = false;

            for (Object obj : gestor.getRegVehiculos().getElementos().values()) {
                if (obj instanceof Camion camion) {
                    hayCamionesEmpresa = true;
                    contadorCamionesEmpresa++;
                    contadorTotal++;

                    sb.append("╟").append("─".repeat(width)).append("╢\n");
                    sb.append("║").append(PrintPads.padRight(" - Marca:" + camion.getMarca(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Modelo:" + camion.getModelo(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Patente:" + camion.getPatente(), width)).append("║\n");
                }
            }

            if (!hayCamionesEmpresa) {
                sb.append("║").append(PrintPads.padCenter("No hay camiones de empresa registrados", width)).append("║\n");
            }

            // Listar Autos de Empresa
            sb.append("║").append(PrintPads.padCenter("Autos: ", width)).append("║\n");
            boolean hayAutosEmpresa = false;

            for (Object obj : gestor.getRegVehiculos().getElementos().values()) {
                if (obj instanceof Auto auto) {
                    hayAutosEmpresa = true;
                    contadorAutosEmpresa++;
                    contadorTotal++;

                    sb.append("╟").append("─".repeat(width)).append("╢\n");
                    sb.append("║").append(PrintPads.padRight(" - Marca:" + auto.getMarca(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Modelo:" + auto.getModelo(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Patente:" + auto.getPatente(), width)).append("║\n");
                }
            }

            if (!hayAutosEmpresa) {
                sb.append("║").append(PrintPads.padCenter("No hay autos de empresa registrados", width)).append("║\n");
            }

            // ========== VEHÍCULOS PARTICULARES ==========
            sb.append("╟").append("─".repeat(width)).append("╢\n");
            sb.append("║").append(PrintPads.padCenter("VEHICULOS PARTICULARES", width)).append("║\n");

            // Listar Camiones Particulares
            sb.append("║").append(PrintPads.padCenter("Camiones: ", width)).append("║\n");
            boolean hayCamionesParticulares = false;

            for (Object obj : gestor.getRegVehiculos().getElementos().values()) {
                if (obj instanceof CamionParticular camion) {
                    hayCamionesParticulares = true;
                    contadorCamionesParticulares++;
                    contadorTotal++;

                    sb.append("╟").append("─".repeat(width)).append("╢\n");
                    sb.append("║").append(PrintPads.padRight(" - Marca:" + camion.getMarca(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Modelo:" + camion.getModelo(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Patente:" + camion.getPatente(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Cedula:" + camion.getNroCedula(), width)).append("║\n");
                }
            }

            if (!hayCamionesParticulares) {
                sb.append("║").append(PrintPads.padCenter("No hay camiones particulares registrados", width)).append("║\n");
            }

            // Listar Autos Particulares
            System.out.println("║  Autos:");
            boolean hayAutosParticulares = false;

            for (Object obj : gestor.getRegVehiculos().getElementos().values()) {
                if (obj instanceof AutoParticular auto) {
                    hayAutosParticulares = true;
                    contadorAutosParticulares++;
                    contadorTotal++;

                    sb.append("╟").append("─".repeat(width)).append("╢\n");
                    sb.append("║").append(PrintPads.padRight(" - Marca:" + auto.getMarca(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Modelo:" + auto.getModelo(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Patente:" + auto.getPatente(), width)).append("║\n");
                    sb.append("║").append(PrintPads.padRight(" - Licencia:" + auto.getPatente(), width)).append("║\n");
                }
            }

            if (!hayAutosParticulares) {
                sb.append("║").append(PrintPads.padCenter("No hay autos particulares registrados", width)).append("║\n");
            }

            sb.append("╟").append("─".repeat(width)).append("╢\n");
            sb.append("║").append(PrintPads.padRight(" - RESUMEN:", width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Total de vehiculos:" + contadorTotal, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Camiones de empresa: " + contadorCamionesEmpresa, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Autos de empresa: " + contadorAutosEmpresa, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Camiones particulares: " + contadorCamionesParticulares, width)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Autos particulares: " + contadorAutosParticulares, width)).append("║\n");
            sb.append("╚").append("═".repeat(width)).append("╝\n");

            System.out.println(sb);
        } catch (Exception e) {
            System.out.println("╔═══════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al listar vehículos: " + e.getMessage() + "║");
            System.out.println("╚═══════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }

    /// Funciones de Envios
    public static Pedido crearPedido() {
        int opcion, producto, cantidad;
        boolean seguir = false, flag = false;
        Pedido p = null;

        while (!flag) {
            try {
                System.out.println(gestor.listarComercios());
                System.out.print("║ Seleccione una opción: ");
                opcion = Entrada.sc.nextInt();
                Entrada.sc.skip("\\R");

                Comercio c = gestor.buscarComercioPorOpcion(opcion);
                p = new Pedido(c);

                System.out.println(gestor.listarProductosDisponibles());

                while (!seguir) {
                    try {
                        System.out.print("║ Seleccione un producto (ID): ");
                        producto = Entrada.sc.nextInt();
                        System.out.println(gestor.buscarProductoPorId(producto));

                        System.out.print("║ Ingrese la cantidad: ");
                        cantidad = Entrada.sc.nextInt();
                        Entrada.sc.skip("\\R");

                        String resultado = p.agregaProductoPedido(gestor, producto, cantidad);
                        System.out.println(resultado);

                        seguir = !confirmar("¿Desea agregar otro producto?");
                    } catch (ElementoNoEncontradoEx e) {
                        System.out.println("╔═════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
                        System.out.println("║ Hubo un problema al buscar el producto: " + e.getMessage() + "║");
                        System.out.println("╚═════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
                    } catch (InputMismatchException e) {
                        System.out.println("╔════════════════════════════════╗");
                        System.out.println("║ Debe ingresar un número válido ║");
                        System.out.println("╚════════════════════════════════╝");
                        Entrada.sc.nextLine();
                    }
                }
                flag = true;
            } catch (InputMismatchException e) {
                System.out.println("╔════════════════════════════════╗");
                System.out.println("║ Debe ingresar un número válido ║");
                System.out.println("╚════════════════════════════════╝");
                Entrada.sc.nextLine();
            } catch (ElementoNoEncontradoEx e) {
                System.out.println("╔═════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
                System.out.println("║ Hubo un problema al buscar el comercio: " + e.getMessage() + "║");
                System.out.println("╚═════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
            }
        }
        return p;
    }
    public static Envio crearEnvio() {
        int opcion;
        boolean flag = false, flag1 = false;
        Pedido pedido;
        MetodoPago metodoPago = null;
        Envio envio = null;

        pedido = crearPedido();

        if (pedido == null || pedido.getProductos().isEmpty()) {
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║   No se puede crear un envío sin productos   ║");
            System.out.println("╚══════════════════════════════════════════════╝");
        }

           while (!flag){
               try {
                   System.out.println("╔═════════════════════════════════╗");
                   System.out.println("║    SELECCIONE MÉTODO DE PAGO    ║");
                   System.out.println("╠─────────────────────────────────╣");
                   System.out.println("║  1. Efectivo                    ║");
                   System.out.println("║  2. Transferencia               ║");
                   System.out.println("║  3. Tarjeta                     ║");
                   System.out.println("╠═════════════════════════════════╝");
                   System.out.print("║ Seleccione el método de pago: ");
                   opcion = Entrada.sc.nextInt();
                   Entrada.sc.skip("\\R");

                   switch (opcion) {
                       case 1:
                           metodoPago = MetodoPago.EFECTIVO;
                           flag = true;
                           break;
                       case 2:
                           metodoPago = MetodoPago.TRANSFERENCIA;
                           flag = true;
                           break;
                       case 3:
                           metodoPago = MetodoPago.TARJETA;
                           flag = true;
                           break;
                       default:
                           System.out.println("╔═════════════════════════════════════╗");
                           System.out.println("║ La opción seleccionada no es válida ║");
                           System.out.println("╚═════════════════════════════════════╝");
                   }
               } catch (InputMismatchException e) {
                   System.out.println("╔═══════════════════════════════════════════════╗");
                   System.out.println("║ La opción ingresada debe ser un número entero ║");
                   System.out.println("╚═══════════════════════════════════════════════╝");
                   Entrada.sc.nextLine();  // Limpiar buffer
               }
           }
           assert pedido != null;
           pedido.generaFactura(metodoPago);

           try {
               envio = gestor.crearEnvio(pedido, metodoPago);

               // Intentar asignar vehículo
               try {
                   System.out.println(envio.asignarVehiculo(gestor));
                   System.out.println("╔═══════════════════════════╗");
                   System.out.println("║ Envío creado exitosamente ║");
                   System.out.println("╚═══════════════════════════╝");
                   System.out.println("╔══════════════════════════════" + "═".repeat(envio.getId()) + "╗");
                   System.out.println("║ Vehículo asignado al pedido: " + envio.getId() + "║");
                   System.out.println("╚══════════════════════════════" + "═".repeat(envio.getId()) + "╝");
               } catch (ElementoNoEncontradoEx | AccionImposibleEx e) {
                   System.out.println("╔══════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
                   System.out.println("║ Hubo un problema al asignar el vehiculo: " + e.getMessage() + "║");
                   System.out.println("╚══════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
               }

           } catch (ParametroNotNullEx ex) {
               System.out.println("╔═════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╗");
               System.out.println("║ Hubo un problema al crear el envío: " + ex.getMessage() + "║");
               System.out.println("╚═════════════════════════════════════" + "═".repeat(ex.getMessage().length()) + "╝");
           }
        return envio;
    }
    public static void agregarEnvio() {
        boolean flag = false;
        while(!flag) {
            Envio e = crearEnvio();
            try {
                gestor.agregarEnvio(e);
                flag = true;
            } catch (ElementoDuplicadoEx ex) {
                System.out.println("╔═══════════════════════════════════════╗");
                System.out.println("║ El envio que intenta cargar ya existe ║");
                System.out.println("╚═══════════════════════════════════════╝");
            }
        }
    }
    //metodo para listar envios en base a un estado y no mostrar todos
    public static void listaEnviosPorEstado(){
        System.out.println("╔═══════════════════════════════╗");
        System.out.println("║ Seleccione el estado a listar ║");
        System.out.println("╠───────────────────────────────╣");
        System.out.println("║ 1. Pendientes                 ║");
        System.out.println("║ 2. Enviados                   ║");
        System.out.println("║ 3. Entregados                 ║");
        System.out.println("║ 4. Cancelados                 ║");
        System.out.println("╠═══════════════════════════════╝");
        System.out.print("║ Opción: ");

        int op = Integer.parseInt(Entrada.sc.nextLine());
        EstadoPedido estado = null;

        switch (op) {
            case 1 -> estado = EstadoPedido.PENDIENTE;
            case 2 -> estado = EstadoPedido.ENVIADO;
            case 3 -> estado = EstadoPedido.ENTREGADO;
            case 4 -> estado = EstadoPedido.CANCELADO;
            default -> System.out.println("Opción inválida.");
        }

        System.out.println("\n──────── Envíos en estado: " + estado + " ────────");

        boolean encontrado = false;
        for (Envio e : gestor.getRegEnvios()) {
            if (e.getEstado() == estado) {
                System.out.println(e);
                encontrado = true;
            }
        }
        if (!encontrado) {
            System.out.println("╔═══════════════════════════════╗");
            System.out.println("║ No hay envíos con ese estado. ║");
            System.out.println("╚═══════════════════════════════╝");
        }
    }
    /// Funcion de producto
    public static void agregaProducto() {

             try {
                 System.out.print("Nombre del producto: ");
                 String nombre = Entrada.sc.nextLine().trim();

                 System.out.print("Precio: ");
                 double precio = Entrada.sc.nextDouble();

                 System.out.print("Peso (kg): ");
                 double peso = Entrada.sc.nextDouble();

                 System.out.print("Stock disponible: ");
                 int stock = Entrada.sc.nextInt();
                 Entrada.sc.nextLine(); // limpiar buffer

                 // Crear el producto (usa validaciones del constructor)
                 Producto p = new Producto(nombre, precio, peso, stock);

                 System.out.println(gestor.agregarProducto(p));
                 System.out.println(p);
             } catch (ElementoDuplicadoEx ex) {
                 System.out.println(" El producto ya existe");

             } catch (InputMismatchException ex) {
                 System.out.println(" Entrada inválida. Debe ingresar números válidos para precio, peso y stock.");
                 Entrada.sc.nextLine(); // limpiar buffer para evitar loop

             } catch (Exception ex) {
                 System.out.println(" Ocurrió un error inesperado: " + ex.getMessage());
             }
         }
    public static void cambiaPrecioProducto(){
        try {
            listarProductos();
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║  Modificar El precio Del Producto   ║");
            System.out.println("╠═════════════════════════════════════╝");
            System.out.print("║ ID del producto: ");
            int idProd = Entrada.sc.nextInt();

            System.out.print("║ Nuevo precio: ");
            double nuevoPrecio = Entrada.sc.nextDouble();
            Entrada.sc.nextLine();

            System.out.println(gestor.modificarPrecioProducto(idProd, nuevoPrecio));
        }catch (ParametroNotNullEx | ElementoNoEncontradoEx ex){
            System.out.println("╔════════════════════════════╗");
            System.out.println("║ No se encontro el producto ║");
            System.out.println("╚════════════════════════════╝");
        }

    }


    /// Funciones de menu empleado
    public static void menuEmpleado() {
        boolean seguir = true;
        int opcionE = 0;

        while (seguir) {
            boolean flag = true;

            while (flag) {
                try {
                    System.out.println("╔═══════════════════════════════════╗");
                    System.out.println("║          Menu Empleado            ║");
                    System.out.println("╠═══════════════════════════════════╣");
                    System.out.println("║ 1. Modificar Estado Pedido        ║");
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 2. Visualizar Envios              ║");
                    if (usuarioActual.getRol().equals(RolUsuario.EMPLEADO)) {
                        System.out.println("╠───────────────────────────────────╣");
                        System.out.println("║ 3. Listar Productos               ║");
                        System.out.println("╠───────────────────────────────────╣");
                        System.out.println("║ 4. Actualizar Stock               ║");
                        System.out.println("╠───────────────────────────────────╣");
                        System.out.println("║ 5. Menu Mantenimiento Vehiculos   ║");
                    }
                    System.out.println("╠───────────────────────────────────╣");
                    System.out.println("║ 0. Cerrar Sesion (Guardar Datos)  ║");
                    System.out.println("╠═══════════════════════════════════╝");
                    System.out.print("║ Opcion: ");
                    opcionE = Entrada.sc.nextInt();
                    Entrada.sc.nextLine();
                    flag = false;
                } catch (InputMismatchException e) {
                    System.out.println("╔═══════════════════════════════════════════════╗");
                    System.out.println("║ La opcion ingresada debe ser un numero entero ║");
                    System.out.println("╚═══════════════════════════════════════════════╝");
                    Entrada.sc.nextLine();
                }
            }

            switch (opcionE) {
                case 1:
                    modificarEstadoEnvio();
                    break;
                case 2:
                    verEnvios();
                    break;
                case 3:
                    listarProductos();
                    break;
                case 4:
                    actualizarStock();
                    break;
                case 5:
                    realizarMantenimento();
                    break;
                case 0:
                    System.out.println("╔═══════════════════════════════════════════╗");
                    System.out.println("║ Finalizando Sesion, Cerrando Sistema...   ║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                    seguir = false;
                    usuarioActual = null;
                    break;
                default:
                    System.out.println("╔═════════════════════════════════════════════════════════╗");
                    System.out.println("║ Opción inválida. Por favor, elija una opción del 0 al 5 ║");
                    System.out.println("╚═════════════════════════════════════════════════════════╝");
            }
            if (opcionE != 0) {

                seguir = confirmar("Desea volver al menu principal?");

                if (!seguir) {
                    System.out.println("╔═════════════════════════════════════════╗");
                    System.out.println("║ Finalizando Sesion, Cerrando Sistema... ║");
                    System.out.println("╚═════════════════════════════════════════╝");
                    usuarioActual = null;
                }
            }
        }
    }
    public static void modificarEstadoEnvio() {
        try {
            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║         MODIFICAR ENVÍO            ║");
            System.out.println("╠════════════════════════════════════╝");
            System.out.print("║ Ingresa ID del Envío a modificar: ");

            int id = Entrada.sc.nextInt();
            Entrada.sc.skip("\\R"); // Consumir el salto de línea

            Envio envio = gestor.buscarEnvio(id);

            // --- INICIO: Nueva Lógica de Menú de Estados ---
            EstadoPedido[] estados = EstadoPedido.values();
            int opcion = -1;
            String nuevoEstadoStr = "";

            System.out.println("║ Seleccione el nuevo estado para el Envío #" + id + ":");

            // Mostrar opciones de estados
            for (int i = 0; i < estados.length; i++) {
                // El menú se muestra desde 1 en adelante
                System.out.printf("║   [%d] %s%n", i + 1, estados[i]);
            }
            System.out.println("╠════════════════════════════════════╝");

            // Leer y validar entrada numérica
            while (opcion < 1 || opcion > estados.length) {
                try {
                    System.out.print("║ Ingrese el número de la opción: ");
                    // Lee la opción numérica
                    opcion = Entrada.sc.nextInt();
                    Entrada.sc.nextLine(); // Consumir el salto de línea

                    if (opcion >= 1 && opcion <= estados.length) {
                        // Mapea el número de opcion al valor del enum
                        EstadoPedido nuevoEstado = estados[opcion - 1];
                        nuevoEstadoStr = nuevoEstado.name();
                    } else {
                        System.out.println("╔═════════════════════════════════════════════════════════════════╗");
                        System.out.println("║ Opción inválida. Ingrese un número entre 1 y " + estados.length + "║");
                        System.out.println("╚═════════════════════════════════════════════════════════════════╝");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("╔═══════════════════════════════════════════════╗");
                    System.out.println("║ La opción ingresada debe ser un número entero ║");
                    System.out.println("╚═══════════════════════════════════════════════╝");
                    Entrada.sc.nextLine(); // Limpiar el buffer de entrada para evitar bucles infinitos
                }
            }

            // Llamada a la función del gestor con el estado convertido a String (como estaba antes)
            gestor.modificarEstadoPedido(nuevoEstadoStr, envio);
            System.out.println("║ Estado del envío #" + id + " actualizado a: " + nuevoEstadoStr);

        } catch (ElementoNoEncontradoEx | AccionImposibleEx | InputMismatchException e) {
            System.out.println("╔════════════════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema al modificar el estado del envio: " + e.getMessage());
            System.out.println("╚════════════════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }
    public static void verEnvios() {
        try {
            System.out.println(gestor.mostrarEnvios());
        } catch (AccionImposibleEx e) {
            System.out.println("╔════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║" + e.getMessage() + "║");
            System.out.println("╚════════════════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");
        }
    }
    public static void listarProductos() {
        System.out.println(gestor.listarProductosDisponibles());
    }
    public static void actualizarStock() {
        boolean seguir = false;
        listarProductos();

        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║ Actualizando Stock de Productos... ║");
        System.out.println("╠════════════════════════════════════╝");

        while (!seguir) {
            try {
                System.out.print("║Ingresa el id del producto:");
                int id = Entrada.sc.nextInt();

                System.out.print("║Ingresa el stock:");
                int stock = Entrada.sc.nextInt();
                Entrada.sc.nextLine();
                System.out.println(gestor.aumentarStock(id, stock));
                seguir = true;
            } catch (ParametroNotNullEx | ElementoNoEncontradoEx | InputMismatchException e) {
                System.out.println("╔═══════════════════════════════════════════════╗");
                System.out.println("║ La opción ingresada debe ser un número entero ║");
                System.out.println("╚═══════════════════════════════════════════════╝");
                Entrada.sc.nextLine();
            }
        }
    }

    public static void realizarMantenimento() {
        try {
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║        MENÚ DE MANTENIMIENTO DE VEHÍCULOS     ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║  1. Enviar vehículo a mantenimiento           ║");
            System.out.println("║  2. Finalizar mantenimiento                   ║");
            System.out.println("║  0. Volver al menú anterior                   ║");
            System.out.println("╚═══════════════════════════════════════════════╝");

            int opcion = 0;
            boolean opcionValida = false;

            while (!opcionValida) {
                try {
                    System.out.print("║ Seleccione una opción: ");
                    opcion = Entrada.sc.nextInt();
                    Entrada.sc.skip("\\R");

                    if (opcion >= 0 && opcion <= 2) {
                        opcionValida = true;
                    } else {

                        System.out.println("╔═════════════════════════════════════╗");
                        System.out.println("║ La opción seleccionada no es válida ║");
                        System.out.println("╚═════════════════════════════════════╝");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("╔═══════════════════════════════════════════════╗");
                    System.out.println("║ La opción ingresada debe ser un número entero ║");
                    System.out.println("╚═══════════════════════════════════════════════╝");
                    Entrada.sc.nextLine(); // Limpiar buffer
                }
            }

            if (opcion == 0) {
                System.out.println("║ Volviendo al menú anterior...");
            }

            // Verificar si hay vehículos
            if (gestor.getRegVehiculos().getElementos().isEmpty()) {
                System.out.println("No hay vehículos registrados en el sistema");
                return;
            }

            // Mostrar vehículos según la opción elegida
            if (opcion == 1) {
                // Mostrar solo vehículos disponibles
                System.out.println( mostrarVehiculosDisponibles());
            } else {
                // Mostrar solo vehículos en mantenimiento
                System.out.println(mostrarVehiculosEnMantenimiento());
            }

            // Validar patente
            String patente;
            do {
                System.out.print("║ Ingrese la patente del vehículo: ");
                patente = Entrada.sc.nextLine().toUpperCase().trim();

                if (patente.isEmpty()) {
                    System.out.println("╔═════════════════════════════════╗");
                    System.out.println("║ La patente no puede estar vacía ║");
                    System.out.println("╚═════════════════════════════════╝");
                } else if (!Validaciones.esPatenteValida(patente)) {
                    System.out.println("Formato de patente inválido (use ABC123 o AB123CD)");
                    patente = "";
                }
            } while (patente.isEmpty());

            // Ejecutar la acción correspondiente
            if (opcion == 1) {
                enviarVehiculoAMantenimiento(patente);
            } else {

                finalizarMantenimientoVehiculo(patente);
            }

        } catch (Exception e) {
            System.out.println("╔══════════════════════════════" + "═".repeat(e.getMessage().length()) + "╗");
            System.out.println("║ Hubo un problema inesperado: " + e.getMessage() + "║");
            System.out.println("╚══════════════════════════════" + "═".repeat(e.getMessage().length()) + "╝");

        }
    }
    private static void enviarVehiculoAMantenimiento(String patente) {
        try {
            Vehiculo v = gestor.buscarVehiculoPorPatente(patente);

            // Verificar que sea un vehículo de empresa
            if (!(v instanceof Auto) && !(v instanceof Camion)) {
                System.out.println("Solo los vehículos de la empresa pueden enviarse a mantenimiento");
                return;
            }

            Mantenimiento m = (Mantenimiento) v;

            // Verificar si ya está en mantenimiento
            if (m.isNecesitaMantenimiento()) {
                System.out.println("El vehículo ya está en mantenimiento");
                return;
            }

            // Confirmar acción
            String tipo = v instanceof Auto ? "Auto" : "Camión";
            System.out.println("\n║ Vehículo: " + tipo + " " + v.getMarca() + " " + v.getModelo());
            System.out.println("║ Patente: " + patente);

            if (confirmar("¿Confirmar envío a mantenimiento?")) {
                m.enviarAMantenimiento();
                System.out.println("Vehículo enviado a mantenimiento exitosamente");
                System.out.println("║ El vehículo no estará disponible hasta finalizar el mantenimiento");
            } else {
                System.out.println("✗ Operación cancelada");
            }

        } catch (ElementoNoEncontradoEx e) {
            System.out.println("✗ No se encontró ningún vehículo con la patente: " + patente);
        } catch (IllegalStateException e) {
            System.out.println("✗ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Error al enviar vehículo a mantenimiento: " + e.getMessage());
        }
    }
    private static void finalizarMantenimientoVehiculo(String patente) {
        try {
            Vehiculo v = gestor.buscarVehiculoPorPatente(patente);

            // Verificar que sea un vehículo de empresa
            if (!(v instanceof Auto) && !(v instanceof Camion)) {
                System.out.println("✗ Solo los vehículos de la empresa tienen mantenimiento");
                return;
            }

            Mantenimiento m = (Mantenimiento) v;

            // Verificar si está en mantenimiento
            if (!m.isNecesitaMantenimiento()) {
                System.out.println("⚠️  El vehículo no está en mantenimiento");
                return;
            }

            // Confirmar acción
            String tipo = v instanceof Auto ? "Auto" : "Camión";
            System.out.println("\n║ Vehículo: " + tipo + " " + v.getMarca() + " " + v.getModelo());
            System.out.println("║ Patente: " + patente);

            if (confirmar("¿Confirmar finalización de mantenimiento?")) {
                m.finalizarMantenimiento();
                System.out.println("\n✓ Mantenimiento finalizado exitosamente");
                System.out.println("║ El vehículo volvió a estar disponible");
            } else {
                System.out.println("✗ Operación cancelada");
            }

        } catch (ElementoNoEncontradoEx e) {
            System.out.println("✗ No se encontró ningún vehículo con la patente: " + patente);
        } catch (IllegalStateException e) {
            System.out.println("✗ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("✗ Error al finalizar mantenimiento: " + e.getMessage());
        }
    }
    private static boolean mostrarVehiculosEnMantenimiento() {
        System.out.println("\n╔═══════════════════════════════════════════════╗");
        System.out.println("║        VEHÍCULOS EN MANTENIMIENTO             ║");
        System.out.println("╠═══════════════════════════════════════════════╣");

        boolean hayEnMantenimiento = false;

        for (Vehiculo v : gestor.getRegVehiculos().getElementos().values()) {
            if (v instanceof Auto || v instanceof Camion) {
                Mantenimiento m = (Mantenimiento) v;
                if (m.isNecesitaMantenimiento()) {
                    hayEnMantenimiento = true;
                    String tipo = v instanceof Auto ? "Auto" : "Camión";
                    System.out.println("║ • " + tipo + " - " + v.getMarca() + " " + v.getModelo());
                    System.out.println("║   Patente: " + v.getPatente());
                    System.out.println("╟───────────────────────────────────────────────╢");
                }
            }
        }

        if (!hayEnMantenimiento) {
            System.out.println("║  No hay vehículos en mantenimiento           ║");
        }

        System.out.println("╚═══════════════════════════════════════════════╝");
        return hayEnMantenimiento;
    }
    private static boolean mostrarVehiculosDisponibles() {
        System.out.println("\n╔═══════════════════════════════════════════════╗");
        System.out.println("║        VEHÍCULOS DISPONIBLES                  ║");
        System.out.println("╠═══════════════════════════════════════════════╣");

        boolean hayDisponibles = false;

        for (Vehiculo v : gestor.getRegVehiculos().getElementos().values()) {
            // Solo vehículos de empresa (Auto y Camion) pueden ir a mantenimiento
            if ((v instanceof Auto || v instanceof Camion) && v.isDisponible()) {
                Mantenimiento m = (Mantenimiento) v;
                if (!m.isNecesitaMantenimiento()) {
                    hayDisponibles = true;
                    String tipo = v instanceof Auto ? "Auto" : "Camión";
                    System.out.println("║ • " + tipo + " - " + v.getMarca() + " " + v.getModelo());
                    System.out.println("║   Patente: " + v.getPatente());
                    System.out.println("╟───────────────────────────────────────────────╢");
                }
            }
        }

        if (!hayDisponibles) {
            System.out.println("║  No hay vehículos disponibles para           ║");
            System.out.println("║  enviar a mantenimiento                       ║");
        }

        System.out.println("╚═══════════════════════════════════════════════╝");
        return hayDisponibles;
    }
}