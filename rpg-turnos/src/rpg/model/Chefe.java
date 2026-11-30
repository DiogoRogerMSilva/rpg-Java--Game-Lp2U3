package rpg.model;

import java.util.Random;
import rpg.enums.Elemento;
import rpg.exception.DadoInvalidoException;
import rpg.util.Validador;

/** Inimigo especial: entra em fúria com pouca vida, usa habilidade especial e não permite fuga. */
public class Chefe extends Inimigo {
    private final int danoEspecial;
    private boolean furia;
    private int turnos;

    public Chefe(String nome, int nivel, int vidaMax, int forca, int defesa, int recompensaXp,
                 int recompensaOuro, Elemento elemento, int resistenciaMagica, int danoEspecial)
            throws DadoInvalidoException {
        super(nome, nivel, vidaMax, forca, defesa, recompensaXp, recompensaOuro, elemento, resistenciaMagica);
        this.danoEspecial = Validador.positivo(danoEspecial, "Dano especial");
    }

    /** Regra: com menos de 30% de vida o chefe entra em fúria (+50% de dano) uma única vez. */
    @Override
    public String executarTurno(Heroi alvo, Random rnd) {
        turnos++;
        StringBuilder sb = new StringBuilder();
        if (!furia && (long) getVida() * 100 < (long) getVidaMax() * 30) {
            furia = true;
            sb.append(getNome()).append(" entra em FÚRIA! ");
        }
        if (turnos % 3 == 0) {
            int dano = (int) ((calcularDanoAtaque() + danoEspecial) * 1.2);
            int causado = alvo.receberDano(dano, getElemento());
            return sb.append(getNome()).append(" libera seu ataque especial e causa ")
                    .append(causado).append(" de dano (").append(getElemento()).append(")!").toString();
        }
        return sb.append(super.executarTurno(alvo, rnd)).toString();
    }

    @Override
    public int calcularDanoAtaque() {
        int base = super.calcularDanoAtaque();
        return furia ? (int) (base * 1.5) : base;
    }

    @Override
    public boolean permiteFuga() { return false; }

    @Override
    public String getTipo() { return "Chefe"; }

    public int getDanoEspecial() { return danoEspecial; }
    public boolean isFuria() { return furia; }
}
