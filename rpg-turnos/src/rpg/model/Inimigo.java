package rpg.model;

import java.util.Random;
import rpg.enums.Elemento;
import rpg.exception.DadoInvalidoException;
import rpg.util.Validador;

/** Personagem controlado pela IA. Quando derrotado, concede XP e ouro ao herói. */
public class Inimigo extends Personagem {
    private int recompensaXp;
    private int recompensaOuro;
    private final Elemento elemento;
    private final int resistencia;

    public Inimigo(String nome, int nivel, int vidaMax, int forca, int defesa, int recompensaXp,
                   int recompensaOuro, Elemento elemento, int resistenciaMagica) throws DadoInvalidoException {
        super(nome, nivel, vidaMax, 0, forca, nivel, 5 + nivel, defesa);
        if (elemento == null) throw new DadoInvalidoException("Elemento do inimigo é obrigatório.");
        this.recompensaXp = Validador.naoNegativo(recompensaXp, "Recompensa de XP");
        this.recompensaOuro = Validador.naoNegativo(recompensaOuro, "Recompensa de ouro");
        this.elemento = elemento;
        this.resistencia = Validador.naoNegativo(resistenciaMagica, "Resistência mágica");
        if (this.resistencia > 100) {
            throw new DadoInvalidoException("Resistência mágica não pode ultrapassar 100%.");
        }
    }

    @Override
    public int calcularDanoAtaque() { return getForca() + getNivel() * 2; }

    @Override
    public int getResistenciaMagica() { return resistencia; }

    /** Regra: contra inimigos comuns é possível fugir; chefes sobrescrevem isso. */
    public boolean permiteFuga() { return true; }

    /** Turno da IA: 20% de chance de um golpe forte (+50% de dano). */
    public String executarTurno(Heroi alvo, Random rnd) {
        boolean forte = rnd.nextInt(100) < 20;
        int dano = calcularDanoAtaque();
        if (forte) dano = (int) (dano * 1.5);
        int causado = alvo.receberDano(dano, elemento);
        return getNome() + (forte ? " desfere um golpe forte" : " ataca") + " e causa " + causado
                + " de dano (" + elemento + ").";
    }

    public void alterarRecompensas(int xp, int ouro) throws DadoInvalidoException {
        this.recompensaXp = Validador.naoNegativo(xp, "Recompensa de XP");
        this.recompensaOuro = Validador.naoNegativo(ouro, "Recompensa de ouro");
    }

    public String getTipo() { return "Inimigo"; }

    public int getRecompensaXp() { return recompensaXp; }
    public int getRecompensaOuro() { return recompensaOuro; }
    public Elemento getElemento() { return elemento; }

    @Override
    public String toString() {
        return getTipo() + " " + getNome() + " (nível " + getNivel() + ", vida " + getVidaMax()
                + ", " + elemento + ", recompensa " + recompensaXp + " XP / " + recompensaOuro + " ouro)";
    }
}
