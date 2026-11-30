package rpg.model;

import rpg.exception.DadoInvalidoException;
import rpg.util.Validador;

/** Raça jogável: concede bônus de atributos e resistência mágica ao herói. */
public class Raca {
    private final String nome;
    private final int bonusVida;
    private final int bonusMana;
    private final int bonusForca;
    private final int bonusInteligencia;
    private final int bonusAgilidade;
    private final int resistenciaMagica;

    public Raca(String nome, int bonusVida, int bonusMana, int bonusForca, int bonusInteligencia,
                int bonusAgilidade, int resistenciaMagica) throws DadoInvalidoException {
        this.nome = Validador.nome(nome, "Nome da raça");
        this.bonusVida = Validador.naoNegativo(bonusVida, "Bônus de vida");
        this.bonusMana = Validador.naoNegativo(bonusMana, "Bônus de mana");
        this.bonusForca = Validador.naoNegativo(bonusForca, "Bônus de força");
        this.bonusInteligencia = Validador.naoNegativo(bonusInteligencia, "Bônus de inteligência");
        this.bonusAgilidade = Validador.naoNegativo(bonusAgilidade, "Bônus de agilidade");
        this.resistenciaMagica = Validador.naoNegativo(resistenciaMagica, "Resistência mágica");
        if (this.resistenciaMagica > 100) {
            throw new DadoInvalidoException("Resistência mágica não pode ultrapassar 100%.");
        }
    }

    public String getNome() { return nome; }
    public int getBonusVida() { return bonusVida; }
    public int getBonusMana() { return bonusMana; }
    public int getBonusForca() { return bonusForca; }
    public int getBonusInteligencia() { return bonusInteligencia; }
    public int getBonusAgilidade() { return bonusAgilidade; }
    public int getResistenciaMagica() { return resistenciaMagica; }

    @Override
    public String toString() {
        return nome + " (vida+" + bonusVida + ", mana+" + bonusMana + ", força+" + bonusForca
                + ", int+" + bonusInteligencia + ", agi+" + bonusAgilidade
                + ", res. mágica " + resistenciaMagica + "%)";
    }
}
