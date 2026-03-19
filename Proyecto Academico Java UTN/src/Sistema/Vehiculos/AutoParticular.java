package Sistema.Vehiculos;

import Sistema.JSONable;
import Sistema.Personas.Empleado;
import Sistema.Personas.Persona;
import org.json.JSONObject;

public class AutoParticular extends Vehiculo implements JSONable {
    private int nroLicencia;
    private Persona chofer;

    public AutoParticular(String patente, int nroLicencia, Persona chofer, String marca, String modelo) {
        super(marca, modelo, patente,200);
        this.nroLicencia = nroLicencia;
    }

    @Override
    public JSONObject toJSON() {
        JSONObject obj = super.toJSON();
        obj.put("tipo", "AutoParticular");
        obj.put("nroLicencia", nroLicencia);
        return obj;
    }

    public int getNroLicencia() {
        return nroLicencia;
    }
    public void setNroLicencia(int nroLicencia) {
        this.nroLicencia = nroLicencia;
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

        sb.append("──────── Auto Particular ────────\n");
        sb.append(super.toString()).append("\n");
        sb.append("• Número de licencia: ").append(nroLicencia).append("\n");
        sb.append("──────────────────────────────────");

        return sb.toString();
    }

    public static AutoParticular fromJSON(JSONObject obj) {
        String patente = obj.getString("patente");
        String marca = obj.getString("marca");
        String modelo = obj.getString("modelo");
        int nroLicencia = obj.getInt("nroLicencia");

        AutoParticular autoParticular = new AutoParticular(patente, nroLicencia, null, marca, modelo);
        autoParticular.setCargamax(obj.getDouble("cargamax"));
        autoParticular.setDisponible(obj.getBoolean("disponible"));

        return autoParticular;
    }
}
