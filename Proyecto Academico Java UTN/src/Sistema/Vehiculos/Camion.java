package Sistema.Vehiculos;

import Sistema.JSONable;
import Sistema.Personas.Empleado;
import Sistema.Personas.Persona;
import org.json.JSONObject;

public class Camion extends Vehiculo implements Mantenimiento, JSONable {
    private boolean necesitaMantenimiento;

    public Camion(String patente, String marca, String modelo) {
        super(marca,modelo,patente, 500);
        this.necesitaMantenimiento = false;
    }

    @Override
    public JSONObject toJSON() {
        JSONObject obj = super.toJSON();
        obj.put("tipo", "Camion");
        obj.put("Mantenimiento", necesitaMantenimiento);
        return obj;
    }

    public String getMarcaCamion() {
        return super.getMarca();
    }
    public void setMarcaCamion(String marcaCamion) {
        super.setMarca(marcaCamion);
    }
    public String getModeloCamion() {
        return super.getModelo();
    }
    public void setModeloCamion(String modeloCamion) {
        super.setModelo(modeloCamion);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("──────── Camión ────────\n");
        sb.append(super.toString()).append("\n");
        sb.append("Mantenimiento:").append(necesitaMantenimiento).append("\n");
        sb.append("─────────────────────────");

        return sb.toString();
    }

    public void enviarAMantenimiento() throws IllegalStateException{
        if (necesitaMantenimiento) {
            throw new IllegalStateException("El vehículo ya está en mantenimiento.");
        }
        if (!super.isDisponible()) {
            throw new IllegalStateException("El vehículo no está disponible para mantenimiento.");
        }
        super.setDisponible(false);
        necesitaMantenimiento = true;
    }

    public void finalizarMantenimiento() throws IllegalStateException{
        if (!necesitaMantenimiento) {
            throw new IllegalStateException("El vehículo no está en mantenimiento.");
        }
        super.setDisponible(true);
        necesitaMantenimiento = false;
    }

    public boolean isNecesitaMantenimiento(){
        return necesitaMantenimiento;
    }

    public boolean isDisponible(){
        return super.isDisponible();
    }

    public static Camion fromJSON(JSONObject obj) {
        String patente = obj.getString("patente");
        String marca = obj.getString("marca");
        String modelo = obj.getString("modelo");

        Camion camion = new Camion(patente, marca, modelo);
        camion.setCargamax(obj.getDouble("cargamax"));
        camion.setDisponible(obj.getBoolean("disponible"));

        boolean mantenimiento = obj.getBoolean("Mantenimiento");
        if (mantenimiento) {
            camion.necesitaMantenimiento = true;
            camion.setDisponible(false);
        }

        return camion;
    }
}
