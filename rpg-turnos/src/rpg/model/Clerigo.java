package rpg.model;

import java.util.EnumSet;
import java.util.Set;
import rpg.enums.TipoArma;
import rpg.exception.OperacaoInvalidaException;
import rpg.exception.RpgException;

public class Clerigo extends ClasseRpg {
    private final double percentualPrece = 0.35;

    public Clerigo() { super("Clérigo", 95, 70, 6, 9, 5, 5); }

    @Override public int[] bonusPorNivel() { return new int[] {11, 8, 1, 2, 1, 2}; }
    @Override public double getMultiplicadorMagico() { return 1.0; }
    @Override public Set<TipoArma> getArmasPermitidas() { return EnumSet.of(TipoArma.MACA, TipoArma.CAJADO); }
    @Override public boolean aceitaArmaduraPesada() { return true; }
    @Override public String getNomeHabilidade() { return "Prece"; }
    @Override public int getCustoHabilidade() { return 12; }
    @Override public String getMagiaInicial() { return "Luz Sagrada"; }

    @Override
    public String usarHabilidade(Heroi heroi, Personagem alvo) throws RpgException {
        if (heroi.getVida() >= heroi.getVidaMax()) {
            throw new OperacaoInvalidaException("A vida já está cheia; habilidade não foi usada.");
        }
        heroi.gastarMana(getCustoHabilidade());
        int cura = (int) (heroi.getVidaMax() * percentualPrece);
        heroi.curar(cura);
        return heroi.getNome() + " reza e recupera até " + cura + " de vida.";
    }
}
