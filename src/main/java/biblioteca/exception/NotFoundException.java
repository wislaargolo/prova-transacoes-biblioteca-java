package biblioteca.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String what, int id) {
        super(what + " " + id + " não encontrado");
    }
}
