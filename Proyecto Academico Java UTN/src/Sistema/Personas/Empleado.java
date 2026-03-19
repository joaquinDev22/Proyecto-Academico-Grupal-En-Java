package Sistema.Personas;

import Sistema.Enums.Horario;
import Sistema.JSONable;
import org.json.JSONObject;

import javax.management.StringValueExp;

public class Empleado extends Persona implements JSONable {
    private Horario horario;
    private double salario;

    public Empleado(String nombre, String apellido, String dni, String telefono, Horario horario, double salario) {
        super(nombre, apellido, dni, telefono);
        this.horario = horario;
        this.salario = salario;
    }
    @Override
    public JSONObject toJSON() {
        JSONObject obj = super.toJSON();
        obj.put("horario", horario);
        obj.put("salario", salario);
        return obj;
    }
    public static Empleado fromJSON(JSONObject obj) {
        Empleado e = new Empleado(
                obj.getString("nombre"),
                obj.getString("apellido"),
                obj.getString("dni"),
                obj.getString("telefono"),
                obj.getEnum(Horario.class,"horario"),
                obj.getDouble("salario")
        );
        return e;
    }
    public Horario getHorario() {
        return horario;
    }
    public void setHorario(Horario horario) {
        this.horario = horario;
    }
    public double getSalario() {
        return salario;
    }
    public void setSalario(double salario) {
        this.salario = salario;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("────────── Empleado ──────────\n");
        sb.append(super.toString()).append("\n");
        sb.append("• Horario: ").append(horario).append("\n");
        sb.append("• Salario: ").append(salario).append("\n");
        sb.append("──────────────────────────────");

        return sb.toString();
    }
}
