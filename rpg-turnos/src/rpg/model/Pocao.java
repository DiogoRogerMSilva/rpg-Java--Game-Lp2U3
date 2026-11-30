package rpg.model;

import rpg.exception.DadoInvalidoException;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;
import rpg.util.Validador;

public class Pocao extends Item {
    private final int vidaCura;
    private final int manaCura;

    public Pocao(String nome, int preco, int peso, int nivelMinimo, int vidaCura, int manaCura)
            throws DadoInvalidoException {
        super(nome, preco, peso, nivelMinimo);
        this.vidaCura = Validador.naoNegativo(vidaCura, "Cura de vida");
        this.manaCura = Validador.naoNegativo(manaCura, "Cura de mana");
        if (vidaCura == 0 && manaCura == 0) {
            throw new DadoInvalidoException("A poção precisa curar vida ou mana.");
        }
    }

    /** Regra: poção sem efeito útil (vida e mana já cheias) não pode ser gasta. */
    @Override
    public String usar(Heroi heroi) throws RpgException {
        boolean util = (vidaCura > 0 && heroi.getVida() < heroi.getVidaMax())
                || (manaCura > 0 && heroi.getMana() < heroi.getManaMax());
        if (!util) {
            throw new OperacaoInvalidaException("A poção não teria efeito agora; ela não foi gasta.");
        }
        heroi.curar(vidaCura);
        heroi.restaurarMana(manaCura);
        return heroi.getNome() + " usou " + getNome() + " (+" + vidaCura + " vida, +" + manaCura + " mana).";
    }

    @Override
    public String getTipo() { return "Poção"; }

    @Override
    public boolean isConsumivel() { return true; }

    public int getVidaCura() { return vidaCura; }
    public int getManaCura() { return manaCura; }

    @Override
    public String toString() {
        return super.toString() + " [vida +" + vidaCura + ", mana +" + manaCura + "]";
    }
}
