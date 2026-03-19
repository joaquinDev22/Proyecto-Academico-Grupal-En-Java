package Sistema.Exceptions;
/// /// Joaquin: revisar Excepciones que extiendan siempre de exception y no de RuntimeException
public class ElementoDuplicadoEx extends Exception {
    public ElementoDuplicadoEx(String message) {
        super(message);
    }
}
