package rpg.exception;

/** Nível do personagem insuficiente para a ação. */
public class NivelInsuficienteException extends RpgException {
    public NivelInsuficienteException(String mensagem) { super(mensagem); }
}
