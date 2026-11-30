package rpg.model;

import rpg.exception.DadoInvalidoException;
import rpg.exception.RpgException;
import rpg.util.Validador;

public class Armadura extends Item {
    private final int defesa;
    private final boolean pesada;

    public Armadura(String nome, int preco, int peso, int nivelMinimo, int defesa, boolean pesada)
            throws DadoInvalidoException {
        super(nome, preco, peso, nivelMinimo);
        this.defesa = Validador.positivo(defesa, "Defesa da armadura");
        this.pesada = pesada;
    }

    @Override
    public String usar(Heroi heroi) throws RpgException {
        heroi.equiparArmadura(this);
        return heroi.getNome() + " vestiu " + getNome() + ".";
    }

    @Override
    public String getTipo() { return "Armadura"; }

    public int getDefesa() { return defesa; }
    public boolean isPesada() { return pesada; }

    @Override
    public String toString() {
        return super.toString() + " [defesa " + defesa + (pesada ? ", pesada" : ", leve") + "]";
    }
}
