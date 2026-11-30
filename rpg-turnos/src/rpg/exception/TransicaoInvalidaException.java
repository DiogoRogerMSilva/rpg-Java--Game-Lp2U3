package rpg.exception;

import rpg.enums.EstadoBatalha;

/** Transição de estado não permitida na máquina de estados da batalha. */
public class TransicaoInvalidaException extends RpgException {
    public TransicaoInvalidaException(String mensagem) { super(mensagem); }

    public TransicaoInvalidaException(EstadoBatalha de, EstadoBatalha para) {
        super("Transição inválida de " + de + " para " + para + ".");
    }
}
