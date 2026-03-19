package Sistema.Envios;

import Sistema.Exceptions.*;
import Sistema.Distribuidora;
import Sistema.Enums.EstadoPedido;
import Sistema.Enums.MetodoPago;
import Sistema.Personas.Empleado;
import Sistema.Personas.Persona;
import Sistema.PrintPads;
import Sistema.Vehiculos.*;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Envio {
    private static int contador = 1;
    private int id;
    private Pedido pedido;
    private Factura factura;
    private final DateTimeFormatter formatter;
    private String fechaEnvio;
    private Vehiculo vehiculoAsignado;

    private static final double PESO_MAX_AUTO = 200.0;
    private static final double PESO_MAX_CAMION = 500.0;

    public Envio(Pedido pedido, MetodoPago metodoPago){
        this.id = contador++;
        this.pedido = pedido;
        this.factura = new Factura(pedido.calculaTotalProductos(), metodoPago);
        this.formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        this.fechaEnvio = LocalDateTime.now().format(formatter);
    }

    public JSONObject toJSON() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("fechaEnvio", fechaEnvio);
        json.put("pedido", pedido.toJSON());
        json.put("vehiculoAsignado", vehiculoAsignado.toJSON());
        return json;
    }

    public static Envio fromJSON(JSONObject json) {

        JSONObject pedidoJSON = json.getJSONObject("pedido");
        Pedido pedido = Pedido.fromJSON(pedidoJSON);

        Factura factura = pedido.getFactura();

        int id = json.getInt("id");
        Envio envio = new Envio(pedido, factura.getMetodoPago());
        envio.setId(id);
        if (json.getInt("id") >= contador) {
            contador = json.getInt("id") + 1;
        }
        envio.setFechaEnvio(json.getString("fechaEnvio"));

        JSONObject vehiculoJSON = json.getJSONObject("vehiculoAsignado");
        if (vehiculoJSON.getString("tipo").equals("Auto")){
            Auto a = Auto.fromJSON(vehiculoJSON);
            envio.setVehiculoAsignado(a);
        }else if (vehiculoJSON.getString("tipo").equals("Camion")){
            Camion c = Camion.fromJSON(vehiculoJSON);
            envio.setVehiculoAsignado(c);
        } else if (vehiculoJSON.getString("tipo").equals("AutoParticular")) {
            AutoParticular a = AutoParticular.fromJSON(vehiculoJSON);
            envio.setVehiculoAsignado(a);
        } else if (vehiculoJSON.getString("tipo").equals("CamionParticular")) {
            CamionParticular c = CamionParticular.fromJSON(vehiculoJSON);
            envio.setVehiculoAsignado(c);
        } else {
            envio.setVehiculoAsignado(null);
        }

        return envio;
    }

    public int getId() {
        return id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public Factura getFactura() {
        return factura;
    }

    public String getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(String fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public void setVehiculoAsignado(Vehiculo vehiculoAsignado) {
        this.vehiculoAsignado = vehiculoAsignado;
    }

    public EstadoPedido getEstado() {
        return pedido.getEstadoPedido();
    }

    public Vehiculo getVehiculoAsignado() {
        return vehiculoAsignado;
    }

    public void setEstado(EstadoPedido estado) {
        pedido.setEstadoPedido(estado);
    }

    public String asignarVehiculo(Distribuidora distribuidora) throws ElementoNoEncontradoEx, AccionImposibleEx {
        StringBuilder sb;
        sb = new StringBuilder();
        // Validación 1: Verificar que exista un pedido asociado
        if (pedido == null) {
            throw new AccionImposibleEx("No es posible asignar un vehículo sin un pedido asociado");
        }

        // Validación 2: Verificar que no haya un vehículo ya asignado
        if (vehiculoAsignado != null) {
            throw new AccionImposibleEx("Este envío ya tiene un vehículo asignado: " +
                    vehiculoAsignado.getMarca() + " " + vehiculoAsignado.getModelo() +
                    " (Patente: " + vehiculoAsignado.getPatente() + ")");
        }

        // Calcular peso total del pedido
        double pesoTotal = pedido.calcularPesoTotal();

        // Validación 3: Verificar que el peso sea válido
        if (pesoTotal <= 0) {
            throw new AccionImposibleEx("El peso del pedido debe ser mayor a 0 kg");
        }

        // Validación 4: Verificar que el peso no exceda la capacidad máxima
        if (pesoTotal > PESO_MAX_CAMION) {
            throw new AccionImposibleEx(String.format(
                    "El peso del pedido (%.2f kg) excede la capacidad máxima de transporte (%.2f kg). " +
                            "Considere dividir el pedido en múltiples envíos",
                    pesoTotal, PESO_MAX_CAMION
            ));
        }

        // Asignación según peso
        try {
            if (pesoTotal <= PESO_MAX_AUTO) {
                asignarAuto(distribuidora, pesoTotal);
            } else {
                asignarCamion(distribuidora, pesoTotal);
            }


            sb.append(String.format("✓ Vehículo asignado exitosamente al envío #%d: %s %s (Patente: %s) - Peso del pedido: %.2f kg", id, vehiculoAsignado.getMarca(), vehiculoAsignado.getModelo(), vehiculoAsignado.getPatente(), pesoTotal));

        } catch (ElementoNoEncontradoEx e) {
            // Relanzar con mensaje más específico
            throw new ElementoNoEncontradoEx(e.getMessage() +
                    " Los vehículos podrían estar asignados a otros envíos o en mantenimiento");
        }
        return sb.toString();
    }

    private void asignarAuto(Distribuidora distribuidora, double pesoTotal) throws ElementoNoEncontradoEx {
        Vehiculo auto = distribuidora.obtenerAutoDisp();

        if (auto == null) {
            throw new ElementoNoEncontradoEx(String.format(
                    "No hay autos disponibles para este envío (peso: %.2f kg).",
                    pesoTotal
            ));
        }
        if (auto.getCargamax() < pesoTotal) {
            throw new ElementoNoEncontradoEx(String.format(
                    "El auto encontrado no tiene suficiente capacidad (%.2f kg) para el pedido (%.2f kg)",
                    auto.getCargamax(), pesoTotal
            ));
        }

        vehiculoAsignado = auto;
        auto.setDisponible(false);
    }

    private void asignarCamion(Distribuidora distribuidora, double pesoTotal) throws ElementoNoEncontradoEx {
        Vehiculo camion = distribuidora.obtenerCamionDisp();

        if (camion == null) {
            throw new ElementoNoEncontradoEx(String.format(
                    "No hay camiones disponibles para este envío (peso: %.2f kg).",
                    pesoTotal
            ));
        }

        // Verificación adicional de capacidad
        if (camion.getCargamax() < pesoTotal) {
            throw new ElementoNoEncontradoEx(String.format(
                    "El camión encontrado no tiene suficiente capacidad (%.2f kg) para el pedido (%.2f kg)",
                    camion.getCargamax(), pesoTotal
            ));
        }

        vehiculoAsignado = camion;
        camion.setDisponible(false);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("┌").append(PrintPads.padCenterSimple("[ ENVÍO ]",45)).append("┐\n");
        sb.append("│ ").append(PrintPads.padRight(("ID de Envío: " + id),44)).append("│\n");
        sb.append("│ ").append(PrintPads.padRight(("Fecha de Envío: " + fechaEnvio),44)).append("│\n");
        sb.append("│ ").append(PrintPads.padRight(("Estado del Envío: " + pedido.getEstadoPedido()),44)).append("│\n");
        sb.append("│").append("─".repeat(45)).append("│\n");
        sb.append(pedido.toString()).append("\n");

        if (factura != null) {
            sb.append("│  ▸ Factura Asociada:\n");
            sb.append("│────────────────────────────────────────────────────────────────────\n");
            sb.append(factura.toString()).append("\n");
        } else {
            sb.append("│  ▸ Factura Asociada: (No generada aún)\n");
        }

        sb.append("└────────────────────────────────────────────────────────────────────┘\n");

        return sb.toString();
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Envio envio = (Envio) o;
        return id == envio.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
