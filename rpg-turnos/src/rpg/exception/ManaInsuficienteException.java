package rpg.exception;

/** Mana disponível menor que o custo da ação. */
public class ManaInsuficienteException extends RpgException {
    private final int necessaria;
    private final int disponivel;

    public ManaInsuficienteException(int necessaria, int disponivel) {
        super("Mana insuficiente: necessária " + necessaria + ", disponível " + disponivel + ".");
        this.necessaria = necessaria;
        this.disponivel = disponivel;
    }

    public int getNecessaria() { return necessaria; }
    public int getDisponivel() { return disponivel; }
}
