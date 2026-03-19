package Sistema.Vehiculos;

public interface Mantenimiento {

    void enviarAMantenimiento() throws IllegalStateException;

    void finalizarMantenimiento() throws IllegalStateException;

    boolean isNecesitaMantenimiento();

    boolean isDisponible();
}