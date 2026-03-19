package Sistema.Vehiculos;

import Sistema.JSONable;
import Sistema.Personas.Persona;
import org.json.JSONObject;

public class CamionParticular extends Vehiculo implements JSONable {

    private int nroCedula;

    public CamionParticular(String patente, int nroCedula, String marca, String modelo) {
        super(marca, modelo, patente, 500);
        this.nroCedula = nroCedula;
    }
    @Override
    public JSONObject toJSON() {
        JSONObject obj = super.toJSON();
        obj.put("tipo", "CamionParticular");
        obj.put("nroLicencia", nroCedula);
        return obj;
    }
    public int getNroCedula() {
        return nroCedula;
    }
    public void setNroCedula(int nroCedula) {
        this.nroCedula = nroCedula;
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
        sb.append("──────── Camión Particular ────────\n");
        sb.append(super.toString()).append("\n");
        sb.append("• Nro Cédula: ").append(nroCedula).append("\n");
        sb.append("────────────────────────────────────");
        return sb.toString();
    }
    public static CamionParticular fromJSON(JSONObject obj) {
        String patente = obj.getString("patente");
        String marca = obj.getString("marca");
        String modelo = obj.getString("modelo");
        int nroCedula = obj.getInt("nroLicencia");

        CamionParticular camionParticular = new CamionParticular(patente, nroCedula, marca, modelo);
        camionParticular.setCargamax(obj.getDouble("cargamax"));
        camionParticular.setDisponible(obj.getBoolean("disponible"));

        return camionParticular;
    }
}
