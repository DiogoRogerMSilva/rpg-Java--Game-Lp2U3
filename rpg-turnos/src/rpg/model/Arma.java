package rpg.model;

import rpg.enums.Elemento;
import rpg.enums.TipoArma;
import rpg.exception.DadoInvalidoException;
import rpg.exception.RpgException;
import rpg.util.Validador;

public class Arma extends Item {
    private final int dano;
    private final TipoArma tipoArma;
    private final Elemento elemento;

    public Arma(String nome, int preco, int peso, int nivelMinimo, int dano, TipoArma tipoArma,
                Elemento elemento) throws DadoInvalidoException {
        super(nome, preco, peso, nivelMinimo);
        this.dano = Validador.positivo(dano, "Dano da arma");
        if (tipoArma == null || elemento == null) {
            throw new DadoInvalidoException("Tipo e elemento da arma são obrigatórios.");
        }
        this.tipoArma = tipoArma;
        this.elemento = elemento;
    }

    @Override
    public String usar(Heroi heroi) throws RpgException {
        heroi.equiparArma(this);
        return heroi.getNome() + " equipou " + getNome() + ".";
    }

    @Override
    public String getTipo() { return "Arma"; }

    public int getDano() { return dano; }
    public TipoArma getTipoArma() { return tipoArma; }
    public Elemento getElemento() { return elemento; }

    @Override
    public String toString() {
        return super.toString() + " [dano " + dano + ", " + tipoArma + ", " + elemento + "]";
    }
}
