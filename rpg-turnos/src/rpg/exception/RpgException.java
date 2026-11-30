package rpg.exception;

/** Raiz de todas as exceções de negócio da aplicação. */
public class RpgException extends Exception {
    public RpgException(String mensagem) { super(mensagem); }
    public RpgException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
