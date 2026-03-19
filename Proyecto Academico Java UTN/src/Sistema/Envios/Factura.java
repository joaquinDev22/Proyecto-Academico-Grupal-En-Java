package Sistema.Envios;


import Sistema.Enums.MetodoPago;
import Sistema.Exceptions.AccionImposibleEx;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Factura {
    private UUID id;
    private String fecha;
    private final DateTimeFormatter format;
    private double subtotal;
    private double impuesto;
    private double total;
    private boolean pagada;
    private MetodoPago metodoPago;
    public static final double IVA_PORC = 0.21;

    public Factura(double subtotal, MetodoPago metodoPago) {
        this.id = UUID.randomUUID();
        this.format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        this.fecha = LocalDateTime.now().format(format);
        this.subtotal = subtotal;
        this.impuesto = this.subtotal * IVA_PORC;
        this.total = this.subtotal + this.impuesto;
        this.pagada = true;
        this.metodoPago = metodoPago;
    }

    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("fecha", fecha);
        json.put("subtotal", subtotal);
        json.put("impuesto", impuesto);
        json.put("total", total);
        json.put("pagada", pagada);
        json.put("metodoPago", metodoPago);
        return json;
    }

    public static Factura fromJSON(JSONObject json) {
        Factura f = new Factura(json.getDouble("subtotal"), MetodoPago.valueOf(json.getString("metodoPago")));

        f.setId(UUID.fromString(json.getString("id")));
        f.setFecha(json.getString("fecha"));
        f.setImpuesto(json.getDouble("impuesto"));
        f.setTotal(json.getDouble("total"));
        f.setPagada(json.getBoolean("pagada"));

        return f;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public boolean isPagada() {
        return pagada;
    }

    public void setPagada(boolean pagada) {
        this.pagada = pagada;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getImpuesto() {
        return impuesto;
    }

    public void setImpuesto(double impuesto) {
        this.impuesto = impuesto;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    /// Manu: marca la factura como pagada y marca el metodo de pago(si corresponde)
    public String registrarPago(MetodoPago metodoPago) throws AccionImposibleEx {
        if (!this.pagada) {
            this.pagada = true;
            this.metodoPago = metodoPago;
            return recargoTarjeta();
        } else {
            throw new AccionImposibleEx("La factura ya fue pagada. ");
        }
    }

    /// Manu: aplica descuento porcentual sobre el subtotal y despues recalcula Impuesto y Total
    public void aplicaDescuento(double porcentaje) throws AccionImposibleEx {
        if (porcentaje < 0 || porcentaje > 1) {
            throw new AccionImposibleEx("Porcentaje invalido");
        }
        this.subtotal = this.subtotal * (1 - porcentaje);
        this.impuesto = this.subtotal * IVA_PORC;
        this.total = this.subtotal + this.impuesto;
    }

    /// Aplicar un recargo del 5% si paga con tarjeta
    public String recargoTarjeta() {
        if (metodoPago == MetodoPago.TARJETA) {
            double recargo = total * 0.05;
            total += recargo;
            return "\uD83D\uDCB3 Se aplico un recargo del 5% por pago con tarjeta.\n Nuevo total: $%.2f%n" + total;
        } else {
            return "El recargo no aplica para el metodo de pago utilizado";
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("\n┌────────────────────────────── FACTURA ─────────────────────────────┐\n");
        sb.append("│  ID:               ").append(id).append("\n");
        sb.append("│  Fecha:            ").append(fecha).append("\n");
        sb.append("│  Subtotal:         $").append(String.format("%.2f", subtotal)).append("\n");
        sb.append("│  IVA (21%):        $").append(String.format("%.2f", impuesto)).append("\n");
        sb.append("│  Método de Pago:   ").append(metodoPago).append("\n");
        sb.append("│  Total:            $").append(String.format("%.2f", total)).append("\n");
        sb.append("│  Estado:           ").append(pagada ? "Pagada ✅" : "Pendiente ❌").append("\n");
        sb.append("└────────────────────────────────────────────────────────────────────┘\n");

        return sb.toString();
    }
}
