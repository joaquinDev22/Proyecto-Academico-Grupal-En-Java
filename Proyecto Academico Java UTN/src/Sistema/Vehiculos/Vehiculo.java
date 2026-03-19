package Sistema.Vehiculos;

import Sistema.JSONable;
import Sistema.Personas.Empleado;
import Sistema.Personas.Persona;
import org.json.JSONObject;

public abstract class Vehiculo implements JSONable {
    private String marca;
    private String modelo;
    private String patente;
    private double cargamax;
    private boolean disponible;

    public Vehiculo(String marca, String modelo, String patente, double cargamax) {
        this.marca = marca;
        this.modelo = modelo;
        this.patente = patente;
        this.cargamax = cargamax;
        this.disponible = true;

    }
    public JSONObject toJSON(){
        JSONObject obj = new JSONObject();

        obj.put("marca", marca);
        obj.put("modelo", modelo);
        obj.put("patente", patente);
        obj.put("cargamax", cargamax);
        obj.put("disponible", disponible);
        return obj;
    }

    public String getPatente() {
        return patente;
    }
    public void setPatente(String patente) {
        this.patente = patente;
    }
    public double getCargamax() {
        return cargamax;
    }
    public void setCargamax(double cargamax) {
        this.cargamax = cargamax;
    }
    public String getMarca() {
        return marca;
    }
    public void setMarca(String marca) {
        this.marca = marca;
    }
    public String getModelo() {
        return modelo;
    }
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    public boolean isDisponible(){
        return disponible;
    }
    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("────────── Vehículo ──────────\n");
        sb.append("• Marca: ").append(marca).append("\n");
        sb.append("• Modelo: ").append(modelo).append("\n");
        sb.append("• Patente: ").append(patente).append("\n");
        sb.append("• Carga Máxima: ").append(cargamax).append(" kg").append("\n");
        sb.append("──────────────────────────────");

        return sb.toString();
    }
}


