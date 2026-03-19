package Sistema.Personas;

import Sistema.JSONable;
import Sistema.PrintPads;
import org.json.JSONObject;

public class Persona implements JSONable {
    private String nombre;
    private String apellido;
    private String dni;
    private String telefono;

    public Persona(String nombre, String apellido, String dni, String telefono) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.telefono = telefono;
    }
    public JSONObject toJSON() {
        JSONObject obj = new JSONObject();
        obj.put("nombre", nombre);
        obj.put("apellido", apellido);
        obj.put("dni", dni);
        obj.put("telefono", telefono);
        return obj;
    }
    public static Persona fromJSON(JSONObject json) {
        Persona p = new Persona(
                json.getString("nombre"),
                json.getString("apellido"),
                json.getString("dni"),
                json.getString("telefono")
        );
        return p;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("────────── Persona ──────────\n");
        sb.append(PrintPads.padRight("• Nombre:   " + nombre,   30)).append("\n");
        sb.append(PrintPads.padRight("• Apellido: " + apellido, 30)).append("\n");
        sb.append(PrintPads.padRight("• DNI:      " + dni,      30)).append("\n");
        sb.append(PrintPads.padRight("• Teléfono: " + telefono, 30)).append("\n");
        sb.append("─────────────────────────────");

        return sb.toString();
    }
}
