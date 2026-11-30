package rpg.enums;

/**
 * Estados da batalha e regras de transição.
 *
 * PREPARANDO -> TURNO_HEROI -> (TURNO_INIMIGO | VITORIA | FUGA)
 * TURNO_INIMIGO -> (TURNO_HEROI | DERROTA)
 * VITORIA, DERROTA e FUGA são estados finais.
 */
public enum EstadoBatalha {
    PREPARANDO, TURNO_HEROI, TURNO_INIMIGO, VITORIA, DERROTA, FUGA;

    public boolean isFinal() {
        return this == VITORIA || this == DERROTA || this == FUGA;
    }

    public boolean podeIrPara(EstadoBatalha novo) {
        switch (this) {
            case PREPARANDO:    return novo == TURNO_HEROI;
            case TURNO_HEROI:   return novo == TURNO_INIMIGO || novo == VITORIA || novo == FUGA;
            case TURNO_INIMIGO: return novo == TURNO_HEROI || novo == DERROTA;
            default:            return false;
        }
    }
}
