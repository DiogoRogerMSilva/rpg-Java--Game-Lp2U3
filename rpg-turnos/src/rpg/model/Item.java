package rpg.model;

import rpg.exception.DadoInvalidoException;
import rpg.exception.RpgException;
import rpg.util.Validador;

/** Item genérico. Cada tipo define o que significa "usar" (polimorfismo). */
public abstract class Item {
    private final String nome;
    private int preco;
    private final int peso;
    private final int nivelMinimo;

    protected Item(String nome, int preco, int peso, int nivelMinimo) throws DadoInvalidoException {
        this.nome = Validador.nome(nome, "Nome do item");
        this.preco = Validador.naoNegativo(preco, "Preço");
        this.peso = Validador.positivo(peso, "Peso");
        this.nivelMinimo = Validador.positivo(nivelMinimo, "Nível mínimo");
    }

    /** Usa o item no herói: poção cura, arma e armadura são equipadas. */
    public abstract String usar(Heroi heroi) throws RpgException;

    public abstract String getTipo();

    /** Itens consumíveis são removidos do inventário depois de usados. */
    public boolean isConsumivel() { return false; }

    public String getNome() { return nome; }
    public int getPreco() { return preco; }
    public int getPeso() { return peso; }
    public int getNivelMinimo() { return nivelMinimo; }

    public void setPreco(int novoPreco) throws DadoInvalidoException {
        this.preco = Validador.naoNegativo(novoPreco, "Preço");
    }

    @Override
    public String toString() {
        return nome + " (" + getTipo() + ", preço " + preco + ", peso " + peso + ", nível " + nivelMinimo + ")";
    }
}
