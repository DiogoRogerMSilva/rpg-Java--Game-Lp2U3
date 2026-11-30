package rpg.model;

import java.util.EnumSet;
import java.util.Set;
import rpg.enums.TipoArma;
import rpg.exception.RpgException;

public class Arqueiro extends ClasseRpg {
    private final int numeroDeTiros = 2;
    private final double fatorTiro = 0.7;

    public Arqueiro() { super("Arqueiro", 85, 40, 8, 5, 12, 4); }

    @Override public int[] bonusPorNivel() { return new int[] {10, 4, 2, 1, 3, 1}; }
    @Override public double getMultiplicadorMagico() { return 0.7; }
    @Override public Set<TipoArma> getArmasPermitidas() { return EnumSet.of(TipoArma.ARCO); }
    @Override public boolean aceitaArmaduraPesada() { return false; }
    @Override public String getNomeHabilidade() { return "Tiro Duplo"; }
    @Override public int getCustoHabilidade() { return 8; }

    @Override
    public String usarHabilidade(Heroi heroi, Personagem alvo) throws RpgException {
        heroi.gastarMana(getCustoHabilidade());
        int total = 0;
        for (int i = 0; i < numeroDeTiros; i++) {
            total += alvo.receberDano((int) (heroi.calcularDanoAtaque() * fatorTiro), heroi.getElementoAtaque());
        }
        return heroi.getNome() + " dispara " + numeroDeTiros + " flechas e causa " + total + " de dano!";
    }
}
