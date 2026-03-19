package Sistema.Envios;

import Sistema.Personas.Persona;
import org.json.JSONObject;

public class Comercio {
    private static int contador = 0;
    private int id;
    private String nombre;
    private Persona duenio;
    private String direccion;
    private String zona;

    public Comercio(String nombre, Persona duenio, String direccion, String zona) {
        this.id = contador++;
        this.nombre = nombre;
        this.duenio = duenio;
        this.direccion = direccion;
        this.zona = zona;
    }

    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("nombre", nombre);
        json.put("duenio", duenio.toJSON());
        json.put("direccion", direccion);
        json.put("zona", zona);
        return json;
    }

    public static Comercio fromJSON(JSONObject json) {

        JSONObject duenioJSON = json.getJSONObject("duenio");

        Persona duenio = new Persona(
                duenioJSON.getString("nombre"),
                duenioJSON.getString("apellido"),
                duenioJSON.getString("dni"),
                duenioJSON.getString("telefono")
        );

        Comercio comercio = new Comercio(
                json.getString("nombre"),
                duenio,
                json.getString("direccion"),
                json.getString("zona")
        );

        if (json.has("id")) {
            comercio.id = json.getInt("id");
            // Actualizar el contador si es necesario
            if (json.getInt("id") >= contador) {
                contador = json.getInt("id") + 1;
            }
        }

        return comercio;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("\n");
        sb.append("┌─────────────────────────── COMERCIO ───────────────────────────┐\n");
        sb.append("│  ID:        ").append(id).append("\n");
        sb.append("│  Nombre:    ").append(nombre).append("\n");
        sb.append("│  Dirección: ").append(direccion).append("\n");
        sb.append("│  Zona:      ").append(zona).append("\n");
        if (duenio != null) {
            sb.append("Dueño: ").append(duenio.getNombre()).append("\n");
        } else {
            sb.append("Dueño: (sin asignar)\n");
        }
        sb.append("└─────────────────────────────────────────────────────────────────┘\n");

        return sb.toString();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Persona getDuenio() {
        return duenio;
    }

    public void setDuenio(Persona duenio) {
        this.duenio = duenio;
    }

    public void setNombreDuenio(String nombreDuenio) {
        this.duenio.setNombre(nombreDuenio);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public int getOpcion() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}

