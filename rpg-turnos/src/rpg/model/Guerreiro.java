package rpg.model;

import java.util.EnumSet;
import java.util.Set;
import rpg.enums.TipoArma;
import rpg.exception.RpgException;

public class Guerreiro extends ClasseRpg {
    private final double fatorGolpe = 2.0;

    public Guerreiro() { super("Guerreiro", 120, 30, 12, 4, 6, 8); }

    @Override public int[] bonusPorNivel() { return new int[] {15, 3, 3, 1, 1, 2}; }
    @Override public double getMultiplicadorMagico() { return 0.5; }
    @Override public Set<TipoArma> getArmasPermitidas() { return EnumSet.of(TipoArma.ESPADA, TipoArma.MACHADO, TipoArma.MACA); }
    @Override public boolean aceitaArmaduraPesada() { return true; }
    @Override public String getNomeHabilidade() { return "Golpe Poderoso"; }
    @Override public int getCustoHabilidade() { return 10; }

    @Override
    public String usarHabilidade(Heroi heroi, Personagem alvo) throws RpgException {
        heroi.gastarMana(getCustoHabilidade());
        int dano = (int) (heroi.calcularDanoAtaque() * fatorGolpe);
        int causado = alvo.receberDano(dano, heroi.getElementoAtaque());
        return heroi.getNome() + " usa " + getNomeHabilidade() + " e causa " + causado + " de dano!";
    }
}
