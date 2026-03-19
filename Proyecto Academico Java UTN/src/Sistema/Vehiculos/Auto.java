package Sistema.Vehiculos;

import Sistema.JSONable;
import Sistema.Personas.Empleado;
import org.json.JSONObject;

public class Auto extends Vehiculo implements Mantenimiento, JSONable {
    private boolean necesitaMantenimiento;

    public Auto(String patente, String marca, String modelo) {
        super(marca, modelo,patente, 200);
        this.necesitaMantenimiento = false;
    }

    @Override
    public JSONObject toJSON() {
        JSONObject obj = super.toJSON();
        obj.put("tipo", "Auto");
        obj.put("Mantenimiento", necesitaMantenimiento);
        return obj;
    }

    public String getMarcaAuto() {
        return super.getMarca();
    }
    public void setMarcaAuto(String marcaAuto) {
        super.setMarca(marcaAuto);
    }
    public String getModeloAuto() {
        return super.getModelo();
    }
    public void setModeloAuto(String modeloAuto) {
        super.setModelo(modeloAuto);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("────────── Auto ──────────\n");
        sb.append(super.toString()).append("\n");
        sb.append("• Necesita mantenimiento: ").append(necesitaMantenimiento).append("\n");
        sb.append("──────────────────────────");

        return sb.toString();
    }
    @Override
    public void enviarAMantenimiento() throws IllegalStateException{
        if (necesitaMantenimiento)
            throw new IllegalStateException("El vehículo ya está en mantenimiento.");

        if (!super.isDisponible())
            throw new IllegalStateException("El vehículo no está disponible para mantenimiento.");

        super.setDisponible(false);
        necesitaMantenimiento = true;
    }

    public void finalizarMantenimiento() throws IllegalStateException{
        if (!necesitaMantenimiento) {
            throw new IllegalStateException("El vehículo no está en mantenimiento.");
        }
        if (!super.isDisponible()) {
            throw new IllegalStateException("El vehículo no está disponible para mantenimiento.");
        }
        necesitaMantenimiento = false;
        super.setDisponible(true);
    }

    public static Auto fromJSON(JSONObject obj) {
        String patente = obj.getString("patente");
        String marca = obj.getString("marca");
        String modelo = obj.getString("modelo");

        Auto auto = new Auto(patente, marca, modelo);
        auto.setCargamax(obj.getDouble("cargamax"));
        auto.setDisponible(obj.getBoolean("disponible"));

        boolean mantenimiento = obj.getBoolean("Mantenimiento");
        if (mantenimiento) {
            auto.necesitaMantenimiento = true;
            auto.setDisponible(false);
        }

        return auto;
    }

    public boolean isNecesitaMantenimiento(){
        return necesitaMantenimiento;
    }

    public boolean isDisponible(){
        return super.isDisponible();
    }


}
