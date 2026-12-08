package mx.edu.utez.agenda.exception.custom;

// Se lanza cuando no se cumple una regla (materia repetida, empalme, etc.)
public class CustomBadRequestException extends RuntimeException {
    public CustomBadRequestException(String message){
        super(message);
    }
}
