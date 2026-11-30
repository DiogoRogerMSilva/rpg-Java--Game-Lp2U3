package rpg.exception;

/** Operação que viola uma regra de negócio. */
public class OperacaoInvalidaException extends RpgException {
    public OperacaoInvalidaException(String mensagem) { super(mensagem); }
}
