package Sistema.Envios;

import org.json.JSONObject;

import java.util.Objects;

public class Producto {
    private static int contador = 0;
    private int id;
    private String nombre;
    private int cantidad;
    private double precioUnitario;
    private double peso;
    private int stockDisponible;

    public Producto(String nombre, double precioUnitario, double peso, int stockDisponible) {
        this.id = contador++;
        this.nombre = nombre;
        this.cantidad = 0;
        this.precioUnitario = precioUnitario;
        this.peso = peso;
        this.stockDisponible = stockDisponible;
        cantidad = 0;
    }

    public static Producto fromJSON(JSONObject json) {
        Producto p = new Producto(
                json.getString("nombre"),
                json.getDouble("precioUnitario"),
                json.getDouble("peso"),
                json.getInt("stockDisponible")
        );
            p.setCantidad(json.getInt("cantidad"));
            p.setId(json.getInt("id"));
            // Actualizar el contador si es necesario
            if (json.getInt("id") >= contador) {
                contador = json.getInt("id") + 1;

        }
        return p;
    }

    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("nombre", nombre);
        json.put("precioUnitario", precioUnitario);
        json.put("peso", peso);
        json.put("stockDisponible", stockDisponible);
        json.put("cantidad", cantidad);
        return json;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String producto) {
        this.nombre = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int nuevoStockDisponible) {
        if (nuevoStockDisponible >= 0) {
            this.stockDisponible = nuevoStockDisponible;
        }
    }

    public double getPrecioTotal() {
        return precioUnitario * cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Producto producto = (Producto) o;
        return id == producto.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("────────── Producto ──────────\n");
        sb.append(String.format("• ID:               %s%n", id));
        sb.append(String.format("• Nombre:           %s%n", nombre));
        sb.append(String.format("• Precio unitario:  $%.2f%n", precioUnitario));
        sb.append(String.format("• Peso:             %.2f kg%n", peso));
        sb.append(String.format("• Stock disponible: %d unidades%n", stockDisponible));
        sb.append("────────────────────────────────\n");

        return sb.toString();
    }

}
