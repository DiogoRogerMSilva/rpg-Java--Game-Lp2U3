package rpg.exception;

/** Perfil sem permissão para a operação. */
public class AcessoNegadoException extends RpgException {
    public AcessoNegadoException(String mensagem) { super(mensagem); }
}
