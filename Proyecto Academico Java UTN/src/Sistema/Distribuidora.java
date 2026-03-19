package Sistema;

import Sistema.Enums.EstadoPedido;
import Sistema.Enums.Horario;
import Sistema.Enums.MetodoPago;
import Sistema.Enums.RolUsuario;
import Sistema.Envios.*;
import Sistema.Exceptions.*;
import Sistema.Personas.*;
import Sistema.Vehiculos.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.*;

public class Distribuidora {
    private final Registro<Vehiculo> regVehiculos;
    private final Registro<Empleado> regEmpleados;
    private final Registro<Persona> regParticulares;

    private final HashSet<Envio> regEnvios;

    private HashMap<String, ArrayList<String>> marcaModeloAuto;
    private HashMap<String, ArrayList<String>> marcaModeloCamion;
    private HashMap<String, ArrayList<String>> zonasDirecciones;
    private ArrayList<Comercio> comercios;
    private HashSet<Producto> productos;

    private final Registro<Usuario> Usuarios;

    public Distribuidora() {
        regEnvios = new HashSet<>();

        regVehiculos = new Registro<>();
        regEmpleados = new Registro<>();
        regParticulares = new Registro<>();

        Usuarios = new Registro<>();
        productos = new HashSet<>();
        comercios = new ArrayList<>();

        try {
            String contenido = JSONUtiles.downloadJSON("DatosParaValidaciones/Marcas_y_Modelos");
            String zonas = JSONUtiles.downloadJSON("DatosParaValidaciones/Zonas_y_Direcciones");
            String prod = JSONUtiles.downloadJSON("DatosParaValidaciones/Productos");
            String com = JSONUtiles.downloadJSON("DatosParaValidaciones/Comercios");

            JSONObject obj = new JSONObject(contenido);
            JSONObject zn = new JSONObject(zonas);
            JSONObject pr = new JSONObject(prod);
            JSONObject c = new JSONObject(com);

            JSONObject auto = obj.getJSONObject("MarcaModeloAuto");
            JSONObject camion = obj.getJSONObject("MarcaModeloCamion");
            JSONObject zona = zn.getJSONObject("Zonas");
            JSONArray comercio = c.getJSONArray("Comercios");
            JSONArray arrproducto = pr.getJSONArray("Productos");

            zonasDirecciones = jsonToHashMap(zona);
            marcaModeloAuto = jsonToHashMap(auto);
            marcaModeloCamion = jsonToHashMap(camion);
            comercios = jsonToArrayList(comercio);
            productos = jsonToHashSet(arrproducto);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /// Funciones de Deserializacion de Json
    private static HashMap<String, ArrayList<String>> jsonToHashMap(JSONObject obj) {
        HashMap<String, ArrayList<String>> map = new HashMap<>();
        for (String key : obj.keySet()) {
            JSONArray array = obj.getJSONArray(key);
            ArrayList<String> modelos = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                modelos.add(array.getString(i).trim().toLowerCase());
            }
            map.put(key, modelos);
        }
        return map;
    }
    private static HashSet<Producto> jsonToHashSet(JSONArray arr) {
        HashSet<Producto> lista = new HashSet<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            int id = obj.getInt("id");
            String nombre = obj.getString("nombre");
            double precioUnitario = obj.getDouble("precioUnitario");
            double peso = obj.getDouble("peso");
            int stock = obj.getInt("stockDisponible");

            Producto p = new Producto(nombre, precioUnitario, peso, stock);
            p.setId(id);
            lista.add(p);
        }
        return lista;
    }
    private static HashSet<Envio> jsontoHashSet(JSONArray arr) {
        HashSet<Envio> lista = new HashSet<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            Envio envio = Envio.fromJSON(obj);
            lista.add(envio);
        }
        return lista;
    }
    private static ArrayList<Comercio> jsonToArrayList(JSONArray arr) {
        ArrayList<Comercio> lista = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {

            JSONObject obj = arr.getJSONObject(i);
            String nombre = obj.getString("nombre");
            String direccion = obj.getString("direccion");
            String zona = obj.getString("zona");
            JSONObject duenio = obj.getJSONObject("duenio");
            String nombreD = duenio.getString("nombre");
            String apellido = duenio.getString("apellido");
            String dni = duenio.getString("dni");
            String telefono = duenio.getString("telefono");

            Persona p = new Persona(nombreD,apellido,dni,telefono);
            Comercio c = new Comercio(nombre,p,direccion,zona);

            lista.add(c);
        }
        return lista;
    }
    public <T extends JSONable> JSONArray registroToJSON(Registro<T> registro) {
        JSONArray array = new JSONArray();
        for (Map.Entry<String, T> entry : registro.getElementos().entrySet()) {
            JSONObject obj = entry.getValue().toJSON();
            array.put(obj);
        }
        return array;
    }
    public JSONArray registroToJSON(HashSet<Envio> registros) {
        JSONArray array = new JSONArray();
        for (Envio envio : registros) {
            array.put(envio.toJSON());
        }
        return array;
    }
    private boolean esJSONArrayValido(String json) {
        if (json == null) return false;

        json = json.trim();

        if (json.isEmpty()) return false;
        if (json.equals("null")) return false;

        // Debe empezar con "[" para ser JSONArray
        return json.startsWith("[") && json.endsWith("]");
    }
    private boolean esJSONObjectConArray(String json, String keyEsperada) {
        if (json == null) return false;

        json = json.trim();
        if (json.isEmpty()) return false;
        if (json.equalsIgnoreCase("null")) return false;

        try {
            JSONObject obj = new JSONObject(json);
            return obj.has(keyEsperada) && obj.get(keyEsperada) instanceof JSONArray;
        } catch (Exception e) {
            return false;
        }
    }
    private void cargarChofers(JSONArray arr) throws ElementoDuplicadoEx {
        for (int i = 0; i < arr.length(); i++) {

                JSONObject obj = arr.getJSONObject(i);
                String nombre = obj.getString("nombre");
                String apellido = obj.getString("apellido");
                String dni = obj.getString("dni");
                String telefono = obj.getString("telefono");
                String horarioStr = obj.getString("horario");
                double salario = obj.getDouble("salario");

                Horario horario = Horario.valueOf(horarioStr);
                Empleado empleado = new Empleado(nombre, apellido, dni, telefono, horario, salario);

                regEmpleados.agregar(dni, empleado);
        }
    }
    private void cargarChofersParticulares(JSONArray arr) throws ElementoDuplicadoEx{
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            String nombre = obj.getString("nombre");
            String apellido = obj.getString("apellido");
            String dni = obj.getString("dni");
            String telefono = obj.getString("telefono");

            Persona persona = new Persona(nombre, apellido, dni, telefono);
            regParticulares.agregar(dni, persona);

        }
    }
    private void cargarVehiculos(JSONArray arr) throws ElementoDuplicadoEx{
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            String tipo = obj.getString("tipo");
            String patente = obj.getString("patente");
            String marca = obj.getString("marca");
            String modelo = obj.getString("modelo");
            boolean disponible = obj.getBoolean("disponible");

            Vehiculo vehiculo = null;

            // Crear el vehículo según su tipo
            switch (tipo) {
                case "Auto":
                    vehiculo = new Auto(patente, marca, modelo);
                    break;
                case "Camion":
                    vehiculo = new Camion(patente, marca, modelo);
                    break;
                case "AutoParticular":
                    int nroLicencia = obj.getInt("nroLicencia");
                    vehiculo = new AutoParticular(patente, nroLicencia, null, marca, modelo);
                    break;
                case "CamionParticular":
                    int nroCedula = obj.getInt("nroCedula");
                    vehiculo = new CamionParticular(patente, nroCedula, marca, modelo);
                    break;
            }

            if (vehiculo != null) {
                // Establecer disponibilidad
                vehiculo.setDisponible(disponible);
                regVehiculos.agregar(patente, vehiculo);
            }
        }
    }
    private void cargarProductos(JSONObject obj) {
        productos.clear();
        JSONArray arr = obj.getJSONArray("Productos");

        for (int i = 0; i < arr.length(); i++) {
            JSONObject productoJSON = arr.getJSONObject(i);
            Producto p = Producto.fromJSON(productoJSON);
            productos.add(p);
        }
    }
    private void cargarComercios(JSONObject obj) throws ElementoDuplicadoEx {
        JSONArray arr = obj.getJSONArray("Comercios");

        for (int i = 0; i < arr.length(); i++) {
            JSONObject c = arr.getJSONObject(i);

            String nombre = c.getString("nombre");
            String direccion = c.getString("direccion");
            String zona = c.getString("zona");

            // DESERIALIZAR DUEÑO
            JSONObject d = c.getJSONObject("duenio");
            Persona duenio = new Persona(
                    d.getString("nombre"),
                    d.getString("apellido"),
                    d.getString("dni"),
                    d.getString("telefono")
            );

            Comercio comercio = new Comercio(nombre, duenio,direccion, zona);

            // Si tenés validación de duplicados acá:
            if (comercios.contains(comercio)) {
                throw new ElementoDuplicadoEx("El comercio ya existe: " + nombre);
            }

            comercios.add(comercio);
        }
    }
    private String cargarEnvios(JSONArray arr) {
        if (arr == null || arr.length() == 0) {
            return "No hay envíos para cargar";
        }

        int cargadosExitosamente = 0;
        int errores = 0;

        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.getJSONObject(i);
            Envio e = Envio.fromJSON(obj);

            if (e != null) {
                regEnvios.add(e);
                cargadosExitosamente++;
            } else {
                return "Envío " + i + " no pudo ser deserializado (resultado null)";
            }
        }
        return "Envios cargados exitosamente";
    }
    private void cargarUsuarios(JSONArray arr) throws ElementoDuplicadoEx {
        for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
            String nombreUsuario = obj.getString("nombreUsuario");
            String contrasena = obj.getString("contrasena");
            String rolStr = obj.getString("rol");
            boolean activo = obj.getBoolean("activo");

            RolUsuario rol = RolUsuario.valueOf(rolStr);
            Usuario usuario = new Usuario(nombreUsuario, contrasena, rol);
            usuario.setActivo(activo);

            Usuarios.agregar(nombreUsuario, usuario);
        }
    }
    public String cargarJson() {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("Cargando datos guardados...");

            // Cargar usuarios
            String usuariosJSON = JSONUtiles.downloadJSON("DatosDelSistema/Usuarios");
            if (esJSONArrayValido(usuariosJSON)) {
                JSONArray arrUsuarios = new JSONArray(usuariosJSON);
                cargarUsuarios(arrUsuarios);
            }

            // Cargar chofers de empresa primero
            String chofersJSON = JSONUtiles.downloadJSON("DatosDelSistema/Chofers");
            if (esJSONArrayValido(chofersJSON)) {
                JSONArray arrChofers = new JSONArray(chofersJSON);
                cargarChofers(arrChofers);
            }

            // Cargar chofers particulares
            String chofersParticularJSON = JSONUtiles.downloadJSON("DatosDelSistema/ChofersParticular");
            if (esJSONArrayValido(chofersParticularJSON)) {
                JSONArray arrChofersParticular = new JSONArray(chofersParticularJSON);
                cargarChofersParticulares(arrChofersParticular);
            }

            // Cargar vehículos (después de los choferes)
            String vehiculosJSON = JSONUtiles.downloadJSON("DatosDelSistema/Vehiculos");
            if (esJSONArrayValido(vehiculosJSON)) {
                JSONArray arrVehiculos = new JSONArray(vehiculosJSON);
                cargarVehiculos(arrVehiculos);
            }

            // Cargar productos
            String productosJSON = JSONUtiles.downloadJSON("DatosParaValidaciones/Productos");
            if (esJSONObjectConArray(productosJSON, "Productos")) {
                JSONObject obj = new JSONObject(productosJSON);
                cargarProductos(obj);
            }

            // Cargar comercios
            String comerciosJSON = JSONUtiles.downloadJSON("DatosParaValidaciones/Comercios");
            if (esJSONObjectConArray(comerciosJSON, "Comercios")) {
                JSONObject arrComercios = new JSONObject(comerciosJSON);
                cargarComercios(arrComercios);
            }
            //
            String enviosJSON = JSONUtiles.downloadJSON("DatosDelSistema/Envios");

            if (esJSONArrayValido(enviosJSON)) {
                JSONArray arrEnvios = new JSONArray(enviosJSON);
                cargarEnvios(arrEnvios);
            }



            sb.append(" ✓ Datos cargados exitosamente\n");
            sb.append("╔").append("═".repeat(45)).append("╗\n");
            sb.append("║").append(PrintPads.padCenter("RESUMEN DE CARGA ",45)).append("║\n");
            sb.append("╠").append("═".repeat(45)).append("╣\n");
            sb.append("║").append(PrintPads.padRight(" • Usuarios: " + String.format("%-24s", Usuarios.getElementos().size()),45)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Choferes empresa: " + String.format("%-18s", regEmpleados.getElementos().size()),45)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Choferes particulares: " + String.format("%-13s", regParticulares.getElementos().size()),45)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Vehículos: " + String.format("%-23s", regVehiculos.getElementos().size()),45)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Productos: " + String.format("%-23s", productos.size()),45)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Comercios: " + String.format("%-23s", comercios.size()),45)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" • Envíos: " + String.format("%-26s", regEnvios.size()),45)).append("║\n");
            sb.append("╚").append("═".repeat(45)).append("╝\n");

        } catch (JSONException e) {
            sb.append("Hubo al procesar JSON: ").append(e.getMessage()).append("\n");
            e.printStackTrace();
        } catch (Exception e) {
            sb.append("No hay datos previos para cargar o hubo un error");
            sb.append("   Motivo: ").append(e.getMessage()).append("\n");
        }
        return sb.toString();
    }

    /// Funciones de Empleados
    public void agregarEmpleado(Empleado empleado) throws ElementoDuplicadoEx {
        regEmpleados.agregar(empleado.getDni(), empleado);
    }
    public void agregarParticular(Persona persona) throws ElementoDuplicadoEx {
        regParticulares.agregar(persona.getDni(), persona);
    }
    public Empleado crearEmpleado(String nombre, String apellido, String dni, String telefono, int horario, double salario) throws ParametroNotNullEx {
        if (nombre == null || apellido == null || dni == null || telefono == null || horario <= 0 || salario <= 0) {
            throw new ParametroNotNullEx("Ningun campo puede estar vacio");
        } else {
            if (horario == 1) {
                return new Empleado(nombre, apellido, dni, telefono, Horario.MANIANA, salario);
            } else if (horario == 2) {
                return new Empleado(nombre, apellido, dni, telefono, Horario.TARDE, salario);
            } else if (horario == 3) {
                return new Empleado(nombre, apellido, dni, telefono, Horario.NOCHE, salario);
            } else {
                return new Empleado(nombre, apellido, dni, telefono, Horario.NO_ASIGNADO, salario);
            }
        }
    }
    public Persona crearEmpleadoParticular(String nombre, String apellido, String dni, String telefono) throws ParametroNotNullEx {
        if (nombre == null || apellido == null || dni == null || telefono == null) {
            throw new ParametroNotNullEx("Ningun campo puede estar vacio");
        } else {
            return new Persona(nombre, apellido, dni, telefono);
        }
    }
    public void eliminarChofer(String dni) throws ElementoNoEncontradoEx {
        if (regEmpleados.getElementos().containsKey(dni)) {
            regEmpleados.eliminar(dni);
        } else if (regParticulares.getElementos().containsKey(dni)) {
            regParticulares.eliminar(dni);
        } else {
            throw new ElementoNoEncontradoEx("El empleado no existe");
        }
    }
    public Registro<Empleado> getRegEmpleados() {
        return regEmpleados;
    }
    public Registro<Persona> getRegistroParticulares() {
        return regParticulares;
    }

    /// Funciones de Vehiculos
    public Auto crearAutoEmpresa(String patente, String marca, String modelo) throws ParametroNotNullEx, MarcaModeloNoValida {
        if (patente == null || marca == null || modelo == null) {
            throw new ParametroNotNullEx("Ningun campo puede quedar vacio");
        } else {
            if (marcaModeloAuto.containsKey(marca)) {
                    return new Auto(patente, marca, modelo);
            } else {
                throw new MarcaModeloNoValida("La marca ingresada no es valida");
            }
        }
    }
    public AutoParticular crearAutoParticular(String patente, int nroLicencia, String marca, String modelo) throws ParametroNotNullEx, MarcaModeloNoValida {
        if (patente == null || marca == null || modelo == null) {
            throw new ParametroNotNullEx("Ningun campo puede quedar vacio");
        } else {
            if (marcaModeloAuto.containsKey(marca)) {
                    return new AutoParticular(patente, nroLicencia, null, marca, modelo);
            } else {
                throw new MarcaModeloNoValida("La marca ingresada no es valida");
            }
        }
    }
    public Camion crearCamionEmpresa(String patente, String marca, String modelo) throws ParametroNotNullEx, MarcaModeloNoValida {
        if (patente == null || marca == null || modelo == null) {
            throw new ParametroNotNullEx("Ningun campo puede quedar vacio");
        } else {
            if (marcaModeloCamion.containsKey(marca)) {
                    return new Camion(patente, marca, modelo);
            } else {
                throw new MarcaModeloNoValida("La marca ingresada no es valida");
            }
        }
    }
    public CamionParticular crearCamionParticular(String patente, int nroCedula, String marca, String modelo) throws ParametroNotNullEx, MarcaModeloNoValida {
        if (patente == null || marca == null || modelo == null) {
            throw new ParametroNotNullEx("Ningun campo puede quedar vacio");
        } else {
            if (marcaModeloCamion.containsKey(marca)) {
                    return new CamionParticular(patente, nroCedula, marca, modelo);
            } else {
                throw new MarcaModeloNoValida("La marca ingresada no es valida");
            }
        }
    }
    public void agregarVehiculo(Vehiculo vehiculo) throws ElementoDuplicadoEx {
        regVehiculos.agregar(vehiculo.getPatente(), vehiculo);
    }
    public void eliminarVehiculo(String patente) throws ElementoNoEncontradoEx {
        if (regVehiculos.getElementos().containsKey(patente)) {
            regVehiculos.eliminar(patente);
        } else {
            throw new ElementoNoEncontradoEx("El vehiculo ingresado no existe");
        }
    }
    public Vehiculo buscarVehiculoPorPatente(String patente) throws ElementoNoEncontradoEx {
        if (regVehiculos.getElementos().containsKey(patente)) {
            return regVehiculos.getElemento(patente);
        }else{
            throw new ElementoNoEncontradoEx("El vehiculo ingresado no existe");
        }
    }
    public String enviarVehiculoAMantenimiento(String patente) throws ElementoNoEncontradoEx, IllegalStateException {
        Vehiculo v = buscarVehiculoPorPatente(patente);
            if (v instanceof Auto) {
                ((Auto) v).enviarAMantenimiento();
            } else {
                ((Camion) v).enviarAMantenimiento();
            }
        return "Vehículo " + patente + " enviado a mantenimiento.";
    }
    public String finalizarMantenimientoVehiculo(String patente) throws ElementoNoEncontradoEx {
        Vehiculo v = buscarVehiculoPorPatente(patente);

        if(v instanceof Auto){
            ((Auto) v).enviarAMantenimiento();
        }else{
            ((Camion) v).enviarAMantenimiento();
        }

        return "Vehículo " + patente + " volvió a estar disponible.";
    }
    public Registro<Vehiculo> getRegVehiculos() {
        return regVehiculos;
    }
    public Vehiculo obtenerAutoDisp() {
        for (Vehiculo v : regVehiculos.getElementos().values()) {
            if (v instanceof Auto && v.isDisponible()) {
                return (Auto) v;
            } else if (v instanceof AutoParticular && v.isDisponible()) {
                return (AutoParticular) v;
            }
        }
        return null;
    }
    public Vehiculo obtenerCamionDisp() {
        for (Vehiculo v : regVehiculos.getElementos().values()) {
            if (v instanceof Camion && v.isDisponible()) {
                return (Camion) v;
            }
            else if (v instanceof AutoParticular && v.isDisponible()) {
                return (CamionParticular) v;
            }
        }
        return null;
    }


    /// Funciones de Envios
     public String listarComercios(){
        StringBuilder sb = new StringBuilder();
        int contador = 1;
        sb.append("╔").append("═".repeat(40)).append("╗\n");
        sb.append("║").append(PrintPads.padCenter("LISTA DE COMERCIOS",40)).append("║\n");
        for(Comercio c : comercios){
            sb.append("╠").append("─".repeat(40)).append("╣\n");
            sb.append("║").append(PrintPads.padRight("  Opcion: " + contador++,40)).append("║\n");
            sb.append("╠").append("─".repeat(40)).append("╣\n");
            sb.append("║").append(PrintPads.padRight(" - Comercio:" + c.getNombre(),40)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" - Duenio:",40)).append("║\n");
            sb.append("║ ").append(PrintPads.padRight("    - Nombre: " + c.getDuenio().getNombre(),39)).append("║\n");
            sb.append("║ ").append(PrintPads.padRight("    - Apellido: " + c.getDuenio().getApellido(),39)).append("║\n");
            sb.append("║ ").append(PrintPads.padRight("    - Dni: " + c.getDuenio().getDni(),39)).append("║\n");
            sb.append("║ ").append(PrintPads.padRight("    - Telefono: " + c.getDuenio().getTelefono(),39)).append("║\n");
            sb.append("║").append(PrintPads.padRight(" - Direccion: " +c.getDireccion(),40)).append("║\n");;
            sb.append("║").append(PrintPads.padRight(" - Zona: " +c.getZona(),40)).append("║\n");;
        }
        sb.append("╚").append("═".repeat(40)).append("╝\n");
        return sb.toString();
    }
    public Comercio buscarComercioPorOpcion(int opcion) throws ElementoNoEncontradoEx {
        for(Comercio c : comercios){
            if(c.getOpcion() == opcion){
                return c;
            }
        }
        throw new ElementoNoEncontradoEx("Comercio no encontrado");
    }
    public Envio crearEnvio(Pedido pedido, MetodoPago metodoPago) throws ParametroNotNullEx {
        if (pedido == null || metodoPago == null) {
            throw new ParametroNotNullEx("Ningun campo puede quedar null");
        } else {
            return new Envio(pedido, metodoPago);
        }
    }
    public void agregarEnvio(Envio envio) throws ElementoDuplicadoEx {
        if (regEnvios.contains(envio)) {
            throw new ElementoDuplicadoEx("El envio ya existe");
        } else {
            regEnvios.add(envio);
        }
    }
    public Envio buscarEnvio(int id) throws ElementoNoEncontradoEx {
        Envio envio = null;
        for (Envio e : regEnvios) {
            if (e.getId() == id) {
                envio = e;
            } else {
                envio = null;
            }
        }
        if (envio == null) {
            throw new ElementoNoEncontradoEx("El envio no existe");
        } else {
            return envio;
        }
    }
    public void modificarEstadoPedido(String estadoPedido, Envio envio) throws ElementoNoEncontradoEx, AccionImposibleEx {
        if (!regEnvios.contains(envio)) {
            throw new ElementoNoEncontradoEx("El envio ingresado no existe. ");
        }
        EstadoPedido nuevoestado = EstadoPedido.valueOf(estadoPedido);
        if (envio.getEstado() == nuevoestado) {
            throw new AccionImposibleEx("El pedido ya esta en estado " + nuevoestado);
        }
        envio.setEstado(nuevoestado);
    }
    public String mostrarEnvios() throws AccionImposibleEx {
        StringBuilder sb = new StringBuilder();
        sb.append("Registro de envios").append("\n");
        for (Envio envio : regEnvios) {
            sb.append(envio.toString()).append("\n");
        }
        if(regEnvios.isEmpty()){
            throw new AccionImposibleEx("El registro de envios no tiene informacion cargada");
        }else{
            return sb.toString();
        }
    }
    public HashSet<Envio> getRegEnvios() {
        return regEnvios;
    }

    /// Funciones de Usuario
    public Usuario crearUsuario(String nombreUsuario, String contrasena, RolUsuario rol) throws ParametroNotNullEx {
        if (nombreUsuario == null || contrasena == null || rol == null) {
            throw new ParametroNotNullEx("Ningun campo puede quedar null");
        } else {
            return new Usuario(nombreUsuario, contrasena, rol);
        }
    }
    public Registro<Usuario> getUsuarios() {
        return Usuarios;
    }
    public Usuario autenticar(String nombreUsuario, String contrasena) {
        for (Usuario u : Usuarios.getElementos().values()) {
            if (u.getNombreUsuario().equals(nombreUsuario) && u.validarContrasena(contrasena)) {
                return u;
            }
        }
        return null;
    }
    public String agregarUsuario(Usuario usuario) throws ElementoDuplicadoEx {
        Usuarios.agregar(usuario.getNombreUsuario(), usuario);

        return "Usuario creado: " + usuario.getNombreUsuario();

    }
    public void eliminarUsuario(String nombreUsuario) throws ElementoNoEncontradoEx {
        if (Usuarios.getElementos().containsKey(nombreUsuario)) {
            Usuarios.getElementos().remove(nombreUsuario);
        } else {
            throw new ElementoNoEncontradoEx("El usuario no existe");
        }
    }

    /// Funciones de Producto
    public Producto crearProducto(String nombre ,double precioUnitario, double peso, int stockDisponible) throws ParametroNotNullEx {
        if(nombre == null || precioUnitario < 0 || peso < 0 || stockDisponible < 0) {
            throw new ParametroNotNullEx("Ningun campo puede quedar null");
        }else{
            return new Producto(nombre, precioUnitario, peso, stockDisponible);
        }
    }
    public String agregarProducto(Producto p) throws ElementoDuplicadoEx {
        if (productos.contains(p)) {
            throw new ElementoDuplicadoEx("El producto ya existe");
        }else{
            productos.add(p);
            return "El producto se agrego exitosamente";
        }
    }
    public String eliminarProducto(int id) throws ElementoNoEncontradoEx {
        if (productos.contains(id)) {
            productos.remove(id);
            return "El producto se elimino correctamente";
        }else{
            throw new ElementoNoEncontradoEx("El producto no existe");
        }
    }

    public Producto buscarProductoPorId(int id) throws ElementoNoEncontradoEx {
        for (Producto p : productos) {
            if (p.getId() == id) {
                return p;
            }
        }
        throw new ElementoNoEncontradoEx("El producto no existe");
    }
    public String listarProductosDisponibles() {
        StringBuilder sb = new StringBuilder();
        int width = 35;
        sb.append("╔").append("═".repeat(width)).append("╗\n");
        sb.append("║").append(PrintPads.padCenter("Productos Disponibles",width)).append("║").append("\n");
        sb.append("╠").append("═".repeat(width)).append("╣\n");

        for (Producto p : productos) {
            if (p.getStockDisponible() > 0) {
                sb.append("║").append(PrintPads.padRight("- Id: " + p.getId(),width)).append("║\n");
                sb.append("║").append(PrintPads.padRight("- Nombre: " + p.getNombre(),width)).append("║\n");
                sb.append("║").append(PrintPads.padRight("- Precio: " + p.getPrecioUnitario(),width)).append("║\n");
                sb.append("║").append(PrintPads.padRight("- Peso: " + p.getPeso(),width)).append("║\n");
                sb.append("║").append(PrintPads.padRight("- Stock: " + p.getStockDisponible(),width)).append("║\n");
            }
            sb.append("╟").append("─".repeat(width)).append("╢\n");
        }
        sb.append("╚").append("═".repeat(width)).append("╝");
        return sb.toString();
    }
    public String aumentarStock(int idProducto, int cantidad) throws ParametroNotNullEx, ElementoNoEncontradoEx {

        if (idProducto < 0 || cantidad <= 0) {
            throw new ParametroNotNullEx("Ningun campo puede estar vacio");
        }

        StringBuilder sb = new StringBuilder();
        Producto producto = buscarProductoPorId(idProducto); // lanza excepción si no existe

        int stockAnterior = producto.getStockDisponible();
        int nuevoStock = stockAnterior + cantidad;

        producto.setStockDisponible(nuevoStock);

        sb.append("Stock actualizado del producto ID ")
                .append(idProducto)
                .append(": ")
                .append(stockAnterior)
                .append(" → ")
                .append(nuevoStock)
                .append("\n");

        return sb.toString();
    }

    public String modificarPrecioProducto(int idProducto, double nuevoPrecio) throws ParametroNotNullEx, ElementoNoEncontradoEx {
        if (idProducto < 0 || nuevoPrecio <= 0) {
            throw new ParametroNotNullEx(" Los campos no pueden ser nulos o negativos.");
        }

        Producto producto = buscarProductoPorId(idProducto);

        double precioAnterior = producto.getPrecioUnitario();

        producto.setPrecioUnitario(nuevoPrecio);

        StringBuilder sb = new StringBuilder();
        int width = 42;

        sb.append("╔").append("═".repeat(width)).append("╗\n");
        sb.append("║").append(PrintPads.padCenter("PRECIO ACTUALIZADO", width)).append("║\n");
        sb.append("╠").append("═".repeat(width)).append("╣\n");
        sb.append("║").append(PrintPads.padRight("Producto ID: " + idProducto, width)).append("║\n");
        sb.append("║").append(PrintPads.padRight("Nombre: " + producto.getNombre(), width)).append("║\n");
        sb.append("║").append(PrintPads.padRight("Precio anterior: $" + String.format("%.2f", precioAnterior), width)).append("║\n");
        sb.append("║").append(PrintPads.padRight("Nuevo precio:   $" + String.format("%.2f", nuevoPrecio), width)).append("║\n");
        sb.append("╚").append("═".repeat(width)).append("╝");

        return sb.toString();
    }

    /// Funciones de comercio
    public Comercio buscarComercioPorId(int id) throws ElementoNoEncontradoEx {
        for (Comercio c : comercios) {
            if (c.getOpcion() == id) {
                return c;
            }
        }
        throw new ElementoNoEncontradoEx("El comercio con ID " + id + " no existe");
    }
    public String agregarComercio(String nombre, String direccion, String zona) throws Exception {

        for (Comercio c : comercios) {
            if (c.getDireccion().equalsIgnoreCase(direccion)) {
                throw new Exception("Ya existe un comercio en esa dirección.");
            }
        }
        Comercio nuevo = new Comercio(nombre, null, direccion, zona);
        comercios.add(nuevo);

        return "Comercio agregado correctamente:\n" + nuevo;
    }

    public String eliminarComercio(int id) throws ElementoNoEncontradoEx {

        for (Comercio c : comercios) {
            if (c.getOpcion() == id) {
                comercios.remove(c);
                return "El comercio se eliminó correctamente:\n" + c;
            }
        }

        throw new ElementoNoEncontradoEx("El comercio con ID " + id + " no existe.");
    }

    /// Guardar Json
    ///
    /// @return
    public String guardarJson() {
        StringBuilder sb = new StringBuilder();
        try {
            // Guardar como JSONArray directo (consistente con la carga)
            JSONArray vehiculos = registroToJSON(regVehiculos);
            JSONArray chofers = registroToJSON(regEmpleados);
            JSONArray chofersParticular = registroToJSON(regParticulares);
            JSONArray envios = registroToJSON(regEnvios);
            JSONArray usuarios = registroToJSON(Usuarios);
            JSONObject productosObj = productosToJSON();

            // Guardar cada uno
            JSONUtiles.uploadJSON(vehiculos, "DatosDelSistema/Vehiculos");
            JSONUtiles.uploadJSON(chofers, "DatosDelSistema/Chofers");
            JSONUtiles.uploadJSON(chofersParticular, "DatosDelSistema/ChofersParticular");
            JSONUtiles.uploadJSON(envios, "DatosDelSistema/Envios");
            JSONUtiles.uploadJSON(usuarios, "DatosDelSistema/Usuarios");
            JSONUtiles.uploadJSON(productosObj, "DatosDelSistema/Productos");

            sb.append("✓ Datos guardados exitosamente");
            sb.append("  • Vehículos: ").append(vehiculos.length());
            sb.append("  • Choferes empresa: ").append(chofers.length());
            sb.append("  • Choferes particulares: ").append(chofersParticular.length());
            sb.append("  • Envíos: ").append(envios.length());
            sb.append("  • Usuarios: ").append(usuarios.length());
            sb.append("  • Productos: ").append(productos.size());

        } catch (Exception e) {
            sb.append("Hubo un problema al guardar los datos: ").append(e.getMessage());
        }
        return sb.toString();
    }

    private JSONObject productosToJSON() {
        JSONArray array = new JSONArray();
        for (Producto p : productos) {
            array.put(p.toJSON());
        }
        JSONObject wrapper = new JSONObject(); // Objeto raíz que contiene el array
        wrapper.put("Productos", array);
        return wrapper;
    }

}