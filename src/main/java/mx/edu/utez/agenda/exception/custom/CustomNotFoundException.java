package mx.edu.utez.agenda.exception.custom;

// Se lanza cuando un registro no existe en la base de datos
public class CustomNotFoundException extends RuntimeException {
    public CustomNotFoundException(String message){
        super(message);
    }
}
