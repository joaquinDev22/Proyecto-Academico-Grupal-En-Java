package Sistema;

import Sistema.Exceptions.ElementoDuplicadoEx;
import Sistema.Exceptions.ElementoNoEncontradoEx;

import java.util.HashMap;;

public class Registro<T> {
    private final HashMap<String, T> elementos = new HashMap<>();

    public void agregar(String id, T elemento) throws ElementoDuplicadoEx {
        if (elementos.containsKey(id)) {
            throw new ElementoDuplicadoEx("El elemento con id " + id + " ya existe en el registro.");
        }else{
            elementos.put(id, elemento);
        }
    }
    public void eliminar(String id) throws ElementoNoEncontradoEx {
        if (elementos.containsKey(id)){
            elementos.remove(id);
        }else{
            throw new ElementoNoEncontradoEx("El elemento con id " + id + " no existe o ya fue eliminado del registro.");
        }
    }
    public T obtener(String id) {
        if (elementos.containsKey(id)) {
            return elementos.get(id);
       }
        return null;
    }
    public T getElemento(String id) throws ElementoNoEncontradoEx {
        if (elementos.containsKey(id)) {
            return elementos.get(id);
        }else{
            throw new ElementoNoEncontradoEx("El elemento con id " + id + " no existe.");
        }
    }
    public String obtenerInfo(String id) throws ElementoNoEncontradoEx {
        if (elementos.containsKey(id)){
            return elementos.get(id).toString();
        }else{
            throw new ElementoNoEncontradoEx("El elemento con id " + id + " no existe.");
        }
    }
    public HashMap<String, T> getElementos() {
        return elementos;
    }
    public String listarElementos(){
        StringBuilder sb = new StringBuilder();
        for (HashMap.Entry<String, T> entry : elementos.entrySet()) {
            sb.append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}
