package Sistema.Envios;

import Sistema.Distribuidora;
import Sistema.Enums.EstadoPedido;
import Sistema.Enums.MetodoPago;
import Sistema.Exceptions.ElementoNoEncontradoEx;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Pedido {


    private UUID id;
    private String clienteNombre;
    private final List<Producto> productos;
    private EstadoPedido estadoPedido;
    private LocalDateTime fechaCreacion;
    private Comercio comercio;
    private Factura factura;

    public Pedido(Comercio comercio) {
        this.id = UUID.randomUUID();
        this.clienteNombre = comercio.getDuenio().getNombre();
        this.productos = new ArrayList<>();
        this.estadoPedido = EstadoPedido.PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
        this.comercio = comercio;
        this.factura = null; // todavia no hay factura, hasta que se cree el metodo
    }

    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        JSONArray pedidos = new JSONArray();
        json.put("id", id);
        json.put("clienteNombre", clienteNombre);
        for (Producto producto : productos) {
            pedidos.put(producto.toJSON());
        }
        json.put("productos",pedidos);
        json.put("estadoPedido", estadoPedido);
        json.put("fechaCreacion", fechaCreacion);
        json.put("comercio", comercio.toJSON());
        json.put("factura", factura.toJSON());
        return json;
    }

    public static Pedido fromJSON(JSONObject json) {

        Comercio comercio = Comercio.fromJSON(json.getJSONObject("comercio"));

        Pedido pedido = new Pedido(comercio);

        pedido.id = UUID.fromString(json.getString("id"));

        pedido.fechaCreacion = LocalDateTime.parse(json.getString("fechaCreacion"));

        pedido.estadoPedido = EstadoPedido.valueOf(json.getString("estadoPedido"));

        JSONArray arr = json.getJSONArray("productos");
        for (int i = 0; i < arr.length(); i++) {
            JSONObject p = arr.getJSONObject(i);
            Producto prod = Producto.fromJSON(p);
            pedido.productos.add(prod);
        }

        if (!json.isNull("factura")) {
            pedido.factura = Factura.fromJSON(json.getJSONObject("factura"));
        }

        return pedido;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getClienteNombre() {
        return comercio.getDuenio().getNombre();
    }

    public void setClienteNombre(String clienteNombre) {
        comercio.setNombreDuenio(clienteNombre);
    }

    public EstadoPedido getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(EstadoPedido estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Comercio getComercio() {
        return comercio;
    }

    public void setComercio(Comercio comercio) {
        this.comercio = comercio;
    }

    public Factura getFactura() {
        return factura;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public String agregaProductoPedido(Distribuidora distribuidora, int idProducto, int cantidad) throws ElementoNoEncontradoEx {
        Producto p = distribuidora.buscarProductoPorId(idProducto);

        if (p.getStockDisponible() >= cantidad) {  // Cambiado >=
            int nuevoStock = p.getStockDisponible() - cantidad;
            p.setStockDisponible(nuevoStock);

            // Crear una copia del producto con la cantidad solicitada
            Producto productoEnPedido = new Producto(p.getNombre(), p.getPrecioUnitario(), p.getPeso(), p.getStockDisponible());

            productoEnPedido.setId(p.getId());
            productoEnPedido.setCantidad(cantidad);

            productos.add(productoEnPedido);

            return "El producto fue agregado de forma exitosa al pedido";
        } else {
            return "No hay stock suficiente del producto. Stock disponible: " + p.getStockDisponible();
        }
    }

    public String eliminaProductoPedido(Distribuidora distribuidora, int idProducto) throws ElementoNoEncontradoEx {
        Producto p = distribuidora.buscarProductoPorId(idProducto);

        // Buscar el producto en la lista y restaurar el stock
        for (Producto prod : productos) {
            if (prod.getId() == idProducto) {
                // Restaurar el stock
                int stockRestaurado = p.getStockDisponible() + prod.getCantidad();
                p.setStockDisponible(stockRestaurado);

                productos.remove(prod);
                return "El producto fue eliminado del pedido exitosamente";
            }
        }

        return "El producto no está en el pedido";
    }

    public double calculaTotalProductos() {
        double total = 0;
        for (Producto p : productos) {
            total += p.getPrecioTotal();
        }
        return total;
    }

    public void generaFactura(MetodoPago metodoPago) {
        double subtotal = calculaTotalProductos();
        this.factura = new Factura(subtotal, metodoPago);
    }

    /// Manu: funcion para calcular el peso total del pedido
    public double calcularPesoTotal() {
        double total = 0;
        for (Producto p : productos) {
            total += p.getPeso();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("\n┌────────────────────────────── PEDIDO ──────────────────────────────┐\n");
        sb.append("│  ID:               ").append(id).append("\n");
        sb.append("│  Cliente:          ").append(comercio.getDuenio().getNombre())
                .append(" ").append(comercio.getDuenio().getApellido()).append("\n");
        sb.append("│  Comercio:         ").append(comercio.getNombre()).append("\n");
        sb.append("│  Fecha creación:   ").append(fechaCreacion).append("\n");
        sb.append("│  Estado:           ").append(estadoPedido).append("\n");
        sb.append("├────────────────────────── PRODUCTOS DEL PEDIDO ────────────────────┤\n");

        if (productos.isEmpty()) {
            sb.append("│  (Sin productos cargados)                                           │\n");
        } else {
            for (Producto p : productos) {
                sb.append("│  • ").append(p.getNombre()).append("\n");
                sb.append("│      Cantidad:        ").append(p.getCantidad()).append("\n");
                sb.append("│      Precio Unit.:    $").append(String.format("%.2f", p.getPrecioUnitario())).append("\n");
                sb.append("│      Precio Total:    $").append(String.format("%.2f", p.getPrecioTotal())).append("\n");
            }
        }

        sb.append("├─────────────────────────────────────────────────────────────────────┤\n");
        sb.append("│  TOTAL PRODUCTOS:   $").append(String.format("%.2f", calculaTotalProductos())).append("\n");
        sb.append("└─────────────────────────────────────────────────────────────────────┘\n");

        return sb.toString();
    }

}

