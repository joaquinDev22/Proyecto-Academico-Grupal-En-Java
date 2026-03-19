package Sistema.Personas;

import Sistema.Enums.RolUsuario;
import Sistema.JSONable;
import org.json.JSONObject;

import java.util.Objects;

public class Usuario implements JSONable {
    private String nombreUsuario;
    private String contrasena;
    private RolUsuario rol;
    private boolean activo;

    public Usuario(String nombreUsuario, String contrasena, RolUsuario rol) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.activo = true;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean validarContrasena(String contrasena) {
        return this.contrasena.equals(contrasena);
    }

    public void cambiarContrasena(String nuevaContrasena) {
        this.contrasena = nuevaContrasena;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(nombreUsuario, usuario.nombreUsuario);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(nombreUsuario);
    }

    public String obtenerInformacion() {
        return String.format("Usuario:"+ nombreUsuario + " | Rol:" + rol);
    }

    @Override
    public JSONObject toJSON() {
        JSONObject obj = new JSONObject();
        obj.put("nombreUsuario", nombreUsuario);
        obj.put("contrasena", contrasena);
        obj.put("rol", rol.toString());
        obj.put("activo", activo);
        return obj;
    }

}
