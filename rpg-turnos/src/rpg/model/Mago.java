package rpg.model;

import java.util.EnumSet;
import java.util.Set;
import rpg.enums.TipoArma;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;

public class Mago extends ClasseRpg {
    private final double percentualMeditacao = 0.4;

    public Mago() { super("Mago", 70, 80, 3, 12, 6, 2); }

    @Override public int[] bonusPorNivel() { return new int[] {8, 10, 1, 3, 1, 1}; }
    @Override public double getMultiplicadorMagico() { return 1.5; }
    @Override public Set<TipoArma> getArmasPermitidas() { return EnumSet.of(TipoArma.CAJADO); }
    @Override public boolean aceitaArmaduraPesada() { return false; }
    @Override public String getNomeHabilidade() { return "Meditação"; }
    @Override public int getCustoHabilidade() { return 0; }
    @Override public String getMagiaInicial() { return "Bola de Fogo"; }

    @Override
    public String usarHabilidade(Heroi heroi, Personagem alvo) throws RpgException {
        if (heroi.getMana() >= heroi.getManaMax()) {
            throw new OperacaoInvalidaException("A mana já está cheia; habilidade não foi usada.");
        }
        int ganho = (int) (heroi.getManaMax() * percentualMeditacao);
        heroi.restaurarMana(ganho);
        return heroi.getNome() + " medita e recupera até " + ganho + " de mana.";
    }
}
